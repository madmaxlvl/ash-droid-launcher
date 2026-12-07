// SPDX-License-Identifier: GPL-2.0-or-later
// Resource measurements from the actual 3DS process, available to game probes.
#include <3ds.h>
#include <malloc.h>
#include <ruby.h>

extern "C" {
extern u32 __ctru_heap_size;
extern u32 __ctru_linear_heap_size;
}

namespace {
VALUE status(VALUE) {
    bool newer = false;
    Result modelResult = APT_CheckNew3DS(&newer);
    struct mallinfo memory = mallinfo();
    VALUE result = rb_hash_new();
    auto integer = [&](const char* key, unsigned long value) {
        rb_hash_aset(result, rb_str_new_cstr(key), ULONG2NUM(value));
    };
    rb_hash_aset(result, rb_str_new_cstr("new_3ds"), R_FAILED(modelResult) ? Qnil : newer ? Qtrue : Qfalse);
    integer("heap_bytes", __ctru_heap_size);
    integer("linear_heap_bytes", __ctru_linear_heap_size);
    integer("malloc_used_bytes", memory.uordblks);
    integer("linear_free_bytes", linearSpaceFree());
    return result;
}
}

void pfd3dsBindingInit() {
    VALUE module = rb_define_module("PFD3DS");
    rb_define_singleton_method(module, "status", RUBY_METHOD_FUNC(status), 0);
    rb_define_const(module, "PORT_VERSION", rb_str_new_cstr("0.1.0-probe"));
    rb_define_const(module, "SOURCE_COMMIT", rb_str_new_cstr(PFD3DS_SOURCE_COMMIT));
}
