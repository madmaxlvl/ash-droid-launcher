#include "binding-util.h"
#include "pfd-runtime.h"
#include <SDL.h>
#include <jni.h>
#include <atomic>
#include <string>

static std::atomic<int> speedPercent(100), fitMode(0);
static std::atomic<bool> gameSpeedMode(false);
static std::atomic<jclass> runtimeClass(nullptr);
static jmethodID sessionMethod, publishMethod, takeMethod;
int pfdSpeedPercent() { return gameSpeedMode.load() ? 100 : speedPercent.load(std::memory_order_relaxed); }
int pfdFitMode() { return fitMode.load(std::memory_order_relaxed); }

extern "C" JNIEXPORT void JNICALL
Java_org_libsdl_app_PfdRuntime_nativeConfigure(JNIEnv *env, jclass cls, jint speed, jint fit) {
    if (!runtimeClass.load(std::memory_order_acquire)) {
        jclass global = (jclass)env->NewGlobalRef(cls);
        sessionMethod = env->GetStaticMethodID(cls, "session", "()Ljava/lang/String;");
        publishMethod = env->GetStaticMethodID(cls, "publish", "(Ljava/lang/String;)Z");
        takeMethod = env->GetStaticMethodID(cls, "take", "(Ljava/lang/String;)Ljava/lang/String;");
        if (env->ExceptionCheck() || !global || !sessionMethod || !publishMethod || !takeMethod) {
            env->ExceptionClear();
            if (global) env->DeleteGlobalRef(global);
            return;
        }
        runtimeClass.store(global, std::memory_order_release);
    }
    speedPercent.store((speed == 150 || speed == 200 || speed == 300) ? speed : 100);
    fitMode.store(fit == 1 ? 1 : 0);
}

static VALUE javaText(JNIEnv *env, jstring value) {
    if (!value) return rb_utf8_str_new_cstr("");
    const char *text = env->GetStringUTFChars(value, nullptr);
    if (!text) { env->ExceptionClear(); env->DeleteLocalRef(value); return Qnil; }
    // Only ASCII session IDs and base64 wire messages cross this boundary.
    std::string copy(text);
    env->ReleaseStringUTFChars(value, text);
    env->DeleteLocalRef(value);
    return rb_utf8_str_new(copy.data(), copy.size());
}
RB_METHOD(pfdSession) {
    RB_UNUSED_PARAM;
    jclass cls = runtimeClass.load(std::memory_order_acquire);
    if (!cls) return rb_utf8_str_new_cstr("");
    JNIEnv *env = (JNIEnv*)SDL_AndroidGetJNIEnv();
    if (!env) return Qnil;
    jstring text = (jstring)env->CallStaticObjectMethod(cls, sessionMethod);
    if (env->ExceptionCheck()) { env->ExceptionClear(); return Qnil; }
    return javaText(env, text);
}
RB_METHOD(pfdPublish) {
    RB_UNUSED_PARAM;
    VALUE data;
    rb_scan_args(argc, argv, "1", &data);
    SafeStringValue(data);
    if (RSTRING_LEN(data) > 65536) return Qfalse;
    jclass cls = runtimeClass.load(std::memory_order_acquire);
    JNIEnv *env = (JNIEnv*)SDL_AndroidGetJNIEnv();
    if (!cls || !env) return Qfalse;
    jstring text = env->NewStringUTF(RSTRING_PTR(data));
    if (!text) { env->ExceptionClear(); return Qfalse; }
    jboolean result = env->CallStaticBooleanMethod(cls, publishMethod, text);
    env->DeleteLocalRef(text);
    if (env->ExceptionCheck()) { env->ExceptionClear(); return Qfalse; }
    return result ? Qtrue : Qfalse;
}
RB_METHOD(pfdTake) {
    RB_UNUSED_PARAM;
    VALUE ctx;
    rb_scan_args(argc, argv, "1", &ctx);
    SafeStringValue(ctx);
    if (RSTRING_LEN(ctx) > 128) return Qnil;
    jclass cls = runtimeClass.load(std::memory_order_acquire);
    JNIEnv *env = (JNIEnv*)SDL_AndroidGetJNIEnv();
    if (!cls || !env) return Qnil;
    jstring context = env->NewStringUTF(RSTRING_PTR(ctx));
    if (!context) { env->ExceptionClear(); return Qnil; }
    jstring result = (jstring)env->CallStaticObjectMethod(cls, takeMethod, context);
    env->DeleteLocalRef(context);
    if (env->ExceptionCheck()) { env->ExceptionClear(); return Qnil; }
    return javaText(env, result);
}
RB_METHOD(pfdRequestedSpeed) { RB_UNUSED_PARAM; return INT2NUM(speedPercent.load()); }
RB_METHOD(pfdGameSpeedMode) { RB_UNUSED_PARAM; gameSpeedMode.store(true); return Qtrue; }
void pfdBindingInit() {
    VALUE module = rb_define_module("PFDNative");
    _rb_define_module_function(module, "session", pfdSession);
    _rb_define_module_function(module, "requested_speed", pfdRequestedSpeed);
    _rb_define_module_function(module, "game_speed_mode", pfdGameSpeedMode);
    _rb_define_module_function(module, "publish", pfdPublish);
    _rb_define_module_function(module, "take", pfdTake);
}
