#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-2.0-or-later
# Build the pinned experimental New 3DS runtime. No game data is fetched or bundled.
set -euo pipefail
usage() { echo 'build.sh --runtime-dir DIR --build-dir DIR [--jobs N] [--skip-deps]'; }
PFD3DS_ROOT="$(cd "$(dirname "$0")" && pwd)"
PFD3DS_RUNTIME=""; PFD3DS_BUILD=""; PFD3DS_JOBS=2; PFD3DS_SKIP=0
while (($#)); do
  case "$1" in
    --runtime-dir) PFD3DS_RUNTIME=$(realpath "${2:?runtime directory required}");shift 2;;
    --build-dir) PFD3DS_BUILD=$(realpath -m "${2:?build directory required}");shift 2;;
    --jobs) PFD3DS_JOBS=${2:?job count required};shift 2;;
    --skip-deps) PFD3DS_SKIP=1;shift;;
    -h|--help) usage;exit 0;;
    *) usage >&2;exit 2;;
  esac
done
[[ -n "$PFD3DS_RUNTIME" && -n "$PFD3DS_BUILD" && "$PFD3DS_JOBS" =~ ^[1-9][0-9]*$ ]] || { usage >&2;exit 2; }
: "${DEVKITPRO:?DEVKITPRO must point at devkitPro}"
PFD3DS_EXPECTED=$(python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["runtime_commit"])' "$PFD3DS_ROOT/runtime-lock.json")
[[ $(git -C "$PFD3DS_RUNTIME" rev-parse HEAD) == "$PFD3DS_EXPECTED" ]] || { echo 'Runtime does not match runtime-lock.json' >&2;exit 1; }
if git -C "$PFD3DS_RUNTIME" apply --check "$PFD3DS_ROOT/patches/0001-diagnostics.patch"; then
  git -C "$PFD3DS_RUNTIME" apply "$PFD3DS_ROOT/patches/0001-diagnostics.patch"
elif ! git -C "$PFD3DS_RUNTIME" apply --reverse --check "$PFD3DS_ROOT/patches/0001-diagnostics.patch"; then
  echo 'Runtime has conflicting binding changes; use a separate pinned checkout' >&2;exit 1
fi
if (( ! PFD3DS_SKIP )); then
  (cd "$PFD3DS_RUNTIME";bash 3ds/ruby/build.sh --jobs "$PFD3DS_JOBS";bash 3ds/deps/build.sh --jobs "$PFD3DS_JOBS")
fi
cmake -S "$PFD3DS_ROOT" -B "$PFD3DS_BUILD" -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$DEVKITPRO/cmake/3DS.cmake" -DPFD3DS_RUNTIME_ROOT="$PFD3DS_RUNTIME"
cmake --build "$PFD3DS_BUILD" --parallel "$PFD3DS_JOBS"
smdhtool --create 'PokeFusion3DS' 'Infinite Fusion compatibility probe' 'PokeFusionDS / mkxp-z-3ds' \
  "$DEVKITPRO/libctru/default_icon.png" "$PFD3DS_BUILD/PokeFusion3DS.smdh"
3dsxtool "$PFD3DS_BUILD/engine/mkxp-z.elf" "$PFD3DS_BUILD/PokeFusion3DS.3dsx" \
  --smdh="$PFD3DS_BUILD/PokeFusion3DS.smdh"
echo "Compatibility probe: $PFD3DS_BUILD/PokeFusion3DS.3dsx"
