#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
source_root=${PFD_RUBY_SOURCE:-$root/app/jni/ruby}
revision=a2d396ea42e1ec778bc516489afe7fde6f0cef5d
test "$(git -C "$source_root" rev-parse HEAD)" = "$revision"
work=$(mktemp -d)
cleanup() {
  code=$?
  if [[ -n "${GITHUB_WORKSPACE:-}" ]]; then
    mkdir -p "$GITHUB_WORKSPACE/ci-logs/ruby-utf8-build"
    cp "$work"/*.log "$GITHUB_WORKSPACE/ci-logs/ruby-utf8-build/" 2>/dev/null || true
  fi
  if [ "$code" -ne 0 ]; then tail -n 70 "$work"/*.log 2>/dev/null || true; fi
  rm -rf "$work"
  exit "$code"
}
trap cleanup EXIT
mkdir -p "$work/source" "$work/build"
# Use the exact unpatched source for the negative control. Android native sources
# stay untouched; their patch is already installed independently by get_deps.sh.
git -C "$source_root" archive "$revision" | tar -x -C "$work/source"
(cd "$work/source" && autoreconf -i) > "$work/configure.log" 2>&1
(cd "$work/build" && CPPFLAGS=-DNO_LOCALE_CHARMAP=1 "$work/source/configure" \
  --prefix="$work/install" --enable-shared --disable-install-doc --disable-rubygems \
  --with-static-linked-ext --with-ext=zlib --without-gmp) >> "$work/configure.log" 2>&1
# This pinned MRI make graph can enter libtrans through two recursive targets.
# Parallel host builds then rewrite enc/libtrans.a concurrently, leaving missing
# Init_trans_* symbols after an otherwise successful link. Serialize both host
# builds; the independent Android cross-build retains its normal parallelism.
# Generate transcoder tables first: the static-extension submake does not pass
# MINIRUBY to enc.mk, so a clean serial build cannot generate missing tables there.
make -C "$work/build" -j1 miniruby srcs-enc > "$work/control-build.log" 2>&1
# Pass MINIRUBY as a command-line variable so every recursive static-extension
# make inherits it, including when enc.mk switches to absolute source paths.
host_mini='./miniruby -I'"$work/source/lib"' -I. -I.ext/common'
make -C "$work/build" -j1 MINIRUBY="$host_mini" >> "$work/control-build.log" 2>&1
python3 "$root/ci/tests/ruby_utf8_startup.py" control "$work/build" "$root/ci/tests/ruby_utf8_startup.rb"
(cd "$work/source" && git apply "$root/ci/patches/ruby-android-utf8.patch")
rm -f "$work/build/localeinit.o"
# Select Android branches ONLY in the production locale implementation. The host
# VM keeps its native Linux threading/GC ABI; no Android library is executed here.
make -C "$work/build" localeinit.o CC='cc -D__ANDROID__' > "$work/patched-build.log" 2>&1
make -C "$work/build" -j1 MINIRUBY="$host_mini" >> "$work/patched-build.log" 2>&1
python3 "$root/ci/tests/ruby_utf8_startup.py" fixed "$work/build" "$root/ci/tests/ruby_utf8_startup.rb"
