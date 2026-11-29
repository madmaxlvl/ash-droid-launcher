//
//  net.cpp
//  mkxp-z
//
//  Created by ゾロアーク on 12/29/20.
//

#include <stdio.h>
#include <cstdlib>
#include <memory>

#if defined(MKXPZ_SSL)
#define CPPHTTPLIB_OPENSSL_SUPPORT
#endif
#include "httplib.h"

#include "util/exception.h"

#include "LUrlParser.h"
#include "net.h"

const char* httpErrorNames[] = {
    "Success",
    "Unknown",
    "Connection",
    "Bind IP Address",
    "Read",
    "Write",
    "Exceed Redirect Count",
    "Canceled",
    "SSLConnection",
    "SSL Loading Certs",
    "SSL Server Verification",
    "Unsupported Multipart Boundary Chars"
};

const char *urlErrorNames[] = {
    "OK",
    "Uninitialized",
    "No URL Character",
    "Invalid Scheme Name",
    "No Double Slash",
    "No At Sign",
    "Unexpected End-Of-Line",
    "No Slash"
};

LUrlParser::ParseURL readURL(const char *url) {
    LUrlParser::ParseURL p = LUrlParser::ParseURL::parseURL(std::string(url));
    if (!p.isValid() || p.errorCode_){
        throw Exception(Exception::MKXPError, "Invalid URL: %s", urlErrorNames[p.errorCode_]);
    }
    return p;
}

std::string getHost(LUrlParser::ParseURL url) {
    std::string host;
    host += url.scheme_;
    host += "://";
    host += url.host_;
    
    int port;
    if (!url.port_.empty() && url.getPort(&port)) {
        host += ":";
        host += std::to_string(port);
    }
    return host;
}

std::string getPath(LUrlParser::ParseURL url) {
    std::string path = "/";
    path += url.path_;
    
    if (!url.query_.empty()) {
        path += "?";
        path += url.query_;
    }
    
    return path;
}


using namespace mkxp_net;

HTTPResponse::HTTPResponse() :
    _headers(StringMap()),
    _status(0),
    _body(std::string())
{}

HTTPResponse::~HTTPResponse() {}

std::string &HTTPResponse::body() {
    return _body;
}

StringMap &HTTPResponse::headers() {
    return _headers;
}

int HTTPResponse::status() {
    return _status;
}

HTTPRequest::HTTPRequest(const char *dest, bool follow_redirects) :
    destination(std::string(dest)),
    _headers(StringMap()),
    follow_location(follow_redirects)
{}

HTTPRequest::~HTTPRequest() {}

StringMap &HTTPRequest::headers() {
    return _headers;
}

static std::unique_ptr<httplib::Client> makeClient(const LUrlParser::ParseURL &target, bool follow) {
    if (target.scheme_ != "http" && target.scheme_ != "https")
        throw Exception(Exception::MKXPError, "Unsupported URL scheme");
    std::unique_ptr<httplib::Client> client(new httplib::Client(getHost(target).c_str()));
    client->set_connection_timeout(10, 0);
    client->set_read_timeout(20, 0);
    client->set_write_timeout(20, 0);
#ifdef MKXPZ_SSL
    const char *ca = std::getenv("PFD_CA_BUNDLE");
    if (ca && *ca) client->set_ca_cert_path(ca);
    client->enable_server_certificate_verification(true);
#endif
    client->set_follow_location(follow);
    return client;
}

HTTPResponse HTTPRequest::send(const StringMap *form, const std::string *body, const char *type) {
    auto target = readURL(destination.c_str());
    auto client = makeClient(target, follow_location);
    httplib::Headers headers(_headers.begin(), _headers.end());
    const auto path = getPath(target);
    httplib::Result result = [&]() {
        if (form) return client->Post(path.c_str(), headers, httplib::Params(form->begin(), form->end()));
        if (body) return client->Post(path.c_str(), headers, *body, type);
        return client->Get(path.c_str(), headers);
    }();
    if (!result) {
        auto code = static_cast<unsigned>(result.error());
        const char *message = code < sizeof(httpErrorNames) / sizeof(*httpErrorNames)
                            ? httpErrorNames[code] : "Network error";
        throw Exception(Exception::MKXPError, "HTTP request to %s failed (%u: %s)", target.host_.c_str(), code, message);
    }
    HTTPResponse response;
    response._status = result->status;
    response._body = std::move(result->body);
    response._headers.insert(result->headers.begin(), result->headers.end());
    return response;
}

HTTPResponse HTTPRequest::get() { return send(nullptr, nullptr, nullptr); }
HTTPResponse HTTPRequest::post(StringMap &form) { return send(&form, nullptr, nullptr); }
HTTPResponse HTTPRequest::post(const std::string &body, const char *type) { return send(nullptr, &body, type); }
