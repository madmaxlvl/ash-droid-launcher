//
//  http-binding.cpp
//  mkxp-z
//
//  Created by ゾロアーク on 12/29/20.
//

#include <stdio.h>
#include <memory>

#include "util/json5pp.hpp"
#include "binding-util.h"

#if RAPI_MAJOR >= 2
#include <ruby/thread.h>
#endif

#include "net/net.h"

VALUE stringMap2hash(mkxp_net::StringMap &map) {
    VALUE ret = rb_hash_new();
    for (auto const &item : map) {
        VALUE key = rb_utf8_str_new_cstr(item.first.c_str());
        VALUE val = rb_utf8_str_new_cstr(item.second.c_str());
        rb_hash_aset(ret, key, val);
    }
    return ret;
}

mkxp_net::StringMap hash2StringMap(VALUE hash) {
    mkxp_net::StringMap ret;
    Check_Type(hash, T_HASH);
    
    VALUE keys = rb_funcall(hash, rb_intern("keys"), 0);
    for (int i = 0; i < RARRAY_LEN(keys); i++) {
        VALUE key = rb_ary_entry(keys, i);
        VALUE val = rb_hash_aref(hash, key);
        SafeStringValue(key);
        SafeStringValue(val);
        
        ret.emplace(RSTRING_PTR(key), RSTRING_PTR(val));
    }
    return ret;
}

bool strContainsStr(std::string &first, std::string second) {
    return first.find(second) != std::string::npos;
}

VALUE getResponseBody(mkxp_net::HTTPResponse &res) {
#if RAPI_FULL >= 190
    auto it = res.headers().find("Content-Type");
    if (it == res.headers().end())
        return rb_str_new(res.body().c_str(), res.body().length());
    
    std::string &ctype = it->second;
    
    if (strContainsStr(ctype, "text/plain")        || strContainsStr(ctype, "application/json") ||
        strContainsStr(ctype, "application/xml")   || strContainsStr(ctype, "text/html")        ||
        strContainsStr(ctype, "text/css")          || strContainsStr(ctype, "text/javascript")  ||
        strContainsStr(ctype, "application/x-sh")  || strContainsStr(ctype, "image/svg+xml")    ||
        strContainsStr(ctype, "application/x-httpd-php"))
        return rb_utf8_str_new(res.body().c_str(), res.body().length());
    
#endif
    return rb_str_new(res.body().c_str(), res.body().length());
}

VALUE formResponse(mkxp_net::HTTPResponse &res) {
    VALUE ret = rb_hash_new();
    
    rb_hash_aset(ret, ID2SYM(rb_intern("status")), INT2NUM(res.status()));
    rb_hash_aset(ret, ID2SYM(rb_intern("body")), getResponseBody(res));
    rb_hash_aset(ret, ID2SYM(rb_intern("headers")), stringMap2hash(res.headers()));
    return ret;
}

enum class HttpMethod { Get, Form, Body };

struct HttpCall {
    HttpMethod method;
    VALUE path, headers, form, body, contentType;
    bool redirects;
    std::unique_ptr<mkxp_net::HTTPRequest> request;
    mkxp_net::StringMap fields;
    std::string bytes, mime;
    std::unique_ptr<mkxp_net::HTTPResponse> response;
    char error[512] = {};
};

// All Ruby values are converted before releasing the GVL.
static void *performHttp(void *data) {
    auto &call = *static_cast<HttpCall *>(data);
    try {
        if (call.method == HttpMethod::Get)
            call.response.reset(new mkxp_net::HTTPResponse(call.request->get()));
        else if (call.method == HttpMethod::Form)
            call.response.reset(new mkxp_net::HTTPResponse(call.request->post(call.fields)));
        else
            call.response.reset(new mkxp_net::HTTPResponse(call.request->post(call.bytes, call.mime.c_str())));
    } catch (const Exception &e) {
        snprintf(call.error, sizeof(call.error), "%s", e.msg.c_str());
    } catch (const std::exception &e) {
        snprintf(call.error, sizeof(call.error), "%s", e.what());
    }
    return nullptr;
}

static VALUE executeHttp(VALUE data) {
    auto &call = *reinterpret_cast<HttpCall *>(data);
    call.request.reset(new mkxp_net::HTTPRequest(StringValueCStr(call.path), call.redirects));
    if (!NIL_P(call.headers)) call.request->headers() = hash2StringMap(call.headers);
    if (call.method == HttpMethod::Form) call.fields = hash2StringMap(call.form);
    if (call.method == HttpMethod::Body) {
        SafeStringValue(call.body);
        call.bytes.assign(RSTRING_PTR(call.body), RSTRING_LEN(call.body));
        call.mime = StringValueCStr(call.contentType);
    }
#if RAPI_MAJOR >= 2
    rb_thread_call_without_gvl(performHttp, &call, nullptr, nullptr);
#else
    performHttp(&call);
#endif
    if (!call.response) raiseRbExc(Exception(Exception::MKXPError, "%s", call.error));
    return formResponse(*call.response);
}

static VALUE finishHttp(VALUE data) {
    delete reinterpret_cast<HttpCall *>(data);
    return Qnil;
}

static VALUE httpRequest(HttpMethod method, VALUE path, VALUE headers, VALUE form, VALUE body,
                         VALUE contentType, VALUE redirect) {
    bool follow = true;
    if (!NIL_P(redirect)) rb_bool_arg(redirect, &follow);
    auto *call = new HttpCall{method, path, headers, form, body, contentType, follow};
    VALUE data = reinterpret_cast<VALUE>(call);
    return rb_ensure(executeHttp, data, finishHttp, data);
}

RB_METHOD(httpGet) {
    RB_UNUSED_PARAM;
    VALUE path, headers, redirect;
    rb_scan_args(argc, argv, "12", &path, &headers, &redirect);
    return httpRequest(HttpMethod::Get, path, headers, Qnil, Qnil, Qnil, redirect);
}

RB_METHOD(httpPost) {
    RB_UNUSED_PARAM;
    VALUE path, form, headers, redirect;
    rb_scan_args(argc, argv, "22", &path, &form, &headers, &redirect);
    return httpRequest(HttpMethod::Form, path, headers, form, Qnil, Qnil, redirect);
}

RB_METHOD(httpPostBody) {
    RB_UNUSED_PARAM;
    VALUE path, body, contentType, headers;
    rb_scan_args(argc, argv, "31", &path, &body, &contentType, &headers);
    return httpRequest(HttpMethod::Body, path, headers, Qnil, body, contentType, Qnil);
}

VALUE json2rb(json5pp::value const &v) {
    if (v.is_null())
        return Qnil;
    
    if (v.is_number())
        return rb_float_new(v.as_number());
    
    if (v.is_string())
        return rb_utf8_str_new_cstr(v.as_string().c_str());
    
    if (v.is_boolean())
        return rb_bool_new(v.as_boolean());
    
    if (v.is_integer())
        return LL2NUM(v.as_integer());
    
    if (v.is_array()) {
        auto &a = v.as_array();
        VALUE ret = rb_ary_new();
        for (auto item : a) {
            rb_ary_push(ret, json2rb(item));
        }
        return ret;
    }
    
    if (v.is_object()) {
        auto &o = v.as_object();
        VALUE ret = rb_hash_new();
        for (auto const &pair : o) {
            rb_hash_aset(ret, rb_utf8_str_new_cstr(pair.first.c_str()), json2rb(pair.second));
        }
        return ret;
    }
    
    // This should be unreachable
    return Qnil;
}

json5pp::value rb2json(VALUE v) {
    if (v == Qnil)
        return json5pp::value(nullptr);
    
    if (RB_TYPE_P(v, RUBY_T_FLOAT))
        return json5pp::value(RFLOAT_VALUE(v));
    
    if (RB_TYPE_P(v, RUBY_T_STRING))
        return json5pp::value(RSTRING_PTR(v));
    
    if (v == Qtrue || v == Qfalse)
        return json5pp::value(RTEST(v));
    
    if (RB_TYPE_P(v, RUBY_T_FIXNUM))
        return json5pp::value(NUM2DBL(v));
    
    if (RB_TYPE_P(v, RUBY_T_ARRAY)) {
        json5pp::value ret_value = json5pp::array({});
        auto &ret = ret_value.as_array();
        for (int i = 0; i < RARRAY_LEN(v); i++) {
            ret.push_back(rb2json(rb_ary_entry(v, i)));
        }
        return ret_value;
    }
    
    if (RTEST(rb_funcall(v, rb_intern("is_a?"), 1, rb_cHash))) {
        json5pp::value ret_value = json5pp::object({});
        auto &ret = ret_value.as_object();
        
        
        VALUE keys = rb_funcall(v, rb_intern("keys"), 0);
        
        for (int i = 0; i < RARRAY_LEN(keys); i++) {
            VALUE key = rb_ary_entry(keys, i); SafeStringValue(key);
            VALUE val = rb_hash_aref(v, key);
            ret.emplace(RSTRING_PTR(key), rb2json(val));
        }
        
        return ret_value;
    }
    
    raiseRbExc(Exception(Exception::MKXPError, "Invalid value for JSON: %s", RSTRING_PTR(rb_inspect(v))));
    
    // This should be unreachable
    return json5pp::value(0);
}

RB_METHOD(httpJsonParse) {
    RB_UNUSED_PARAM;
    
    VALUE jsonv;
    rb_scan_args(argc, argv, "1", &jsonv);
    SafeStringValue(jsonv);
    
    json5pp::value v;
    try {
        v = json5pp::parse5(RSTRING_PTR(jsonv));
    }
    catch (const std::exception &e) {
        raiseRbExc(Exception(Exception::MKXPError, "Failed to parse JSON: %s", e.what()));
    }
    
    return json2rb(v);
}

RB_METHOD(httpJsonStringify) {
    RB_UNUSED_PARAM;
    
    VALUE obj;
    rb_scan_args(argc, argv, "1", &obj);
    
    json5pp::value v = rb2json(obj);
    return rb_utf8_str_new_cstr(v.stringify5(json5pp::rule::space_indent<>()).c_str());
}

void httpBindingInit() {
    VALUE mNet = rb_define_module("HTTPLite");
    _rb_define_module_function(mNet, "get", httpGet);
    _rb_define_module_function(mNet, "post", httpPost);
    _rb_define_module_function(mNet, "post_body", httpPostBody);
    
    VALUE mNetJSON = rb_define_module_under(mNet, "JSON");
    _rb_define_module_function(mNetJSON, "stringify", httpJsonStringify);
    _rb_define_module_function(mNetJSON, "parse", httpJsonParse);
}
