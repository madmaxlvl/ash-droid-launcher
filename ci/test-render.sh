#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${PFD_RENDER_PREFIX:?Set PFD_RENDER_PREFIX to installed SDL2, SDL2_image, SDL2_ttf, pixman libraries}"
work=${PFD_RENDER_WORK:-$(mktemp -d)}
mkdir -p "$work"
root=app/jni/mkxp-z
# Generate the same xxd include format without requiring a system xxd binary.
python3 - "$root" <<'PYGEN'
import pathlib, re, sys
root = pathlib.Path(sys.argv[1])
for folder in ('shader', 'assets'):
    dest = root / 'xxd' / folder
    dest.mkdir(parents=True, exist_ok=True)
    for source in (root / folder).iterdir():
        if not source.is_file(): continue
        data = source.read_bytes()
        name = re.sub('[^a-zA-Z0-9_]', '_', folder + '/' + source.name)
        (dest / (source.name + '.xxd')).write_text('unsigned char ' + name + '[] = {' + ','.join(str(b) for b in data) + '};\nunsigned int ' + name + '_len = ' + str(len(data)) + ';\n')
PYGEN
includes=(-I "$PFD_RENDER_PREFIX/include" -I "$PFD_RENDER_PREFIX/include/SDL2" -I "$PFD_RENDER_PREFIX/include/pixman-1" -I "$root/src" -I "$root/xxd/shader")
while IFS= read -r dir; do includes+=(-I "$dir"); done < <(find "$root/src" -type d)
for source in libnsgif lzw; do
  cc -O0 -g -ffunction-sections -fdata-sections -I "$root/src/display/libnsgif" -c "$root/src/display/libnsgif/$source.c" -o "$work/$source.o"
done
c++ -std=c++14 -O0 -g -DGLES2_HEADER -D_TTF_Font=TTF_Font -ffunction-sections -fdata-sections "${includes[@]}" \
  ci/tests/render/bitmap_pixels.cpp "$root/src/display/bitmap.cpp" \
  "$root/src/display/gl/vertex.cpp" "$root/src/display/gl/gl-fun.cpp" \
  "$root/src/display/gl/gl-meta.cpp" "$root/src/display/gl/glstate.cpp" \
  "$root/src/display/gl/texpool.cpp" "$root/src/display/gl/shader.cpp" "$root/src/etc/etc.cpp" \
  "$work/libnsgif.o" "$work/lzw.o" \
  -L "$PFD_RENDER_PREFIX/lib" -Wl,-rpath,"$PFD_RENDER_PREFIX/lib" -Wl,--gc-sections \
  -lSDL2 -lSDL2_image -lSDL2_ttf -lpixman-1 -l:libEGL.so.1 -o "$work/bitmap-pixels"
"$work/bitmap-pixels" "$PWD/app/src/main/assets/fonts/PixelifySans.ttf"
