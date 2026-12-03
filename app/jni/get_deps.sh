#!/bin/bash
set -euo pipefail

# This script downloads/git clones project dependencies
# such as libogg, SDL2, Ruby, etc.

GIT_ARGS="-q -c advice.detachedHead=false --single-branch --depth 1"

# Verified source archives, bounded network waits and atomic replacement. Keep
# TLS validation enabled and never extract an incomplete retry download.
fetch_archive() {
  local archive=$1 expected=$2 source
  shift 2
  for source in "$@"; do
    echo "Fetching $archive from $source"
    if timeout 70s wget -4 --https-only --timeout=30 --tries=1 --no-verbose -O "$archive.part" "$source"; then
      if printf '%s  %s\n' "$expected" "$archive.part" | sha256sum --check --status; then
        mv -f "$archive.part" "$archive"
        return 0
      fi
      echo "SHA-256 mismatch for $archive from $source" >&2
    fi
  done
  rm -f "$archive.part"
  echo "All verified sources failed for $archive" >&2
  return 1
}

# Xiph libogg
if [[ ! -d "libogg" ]]; then
  echo "Downloading libogg..."
  git clone $GIT_ARGS -b v1.3.5 https://github.com/xiph/ogg libogg
fi

# Xiph libvorbis
if [[ ! -d "libvorbis" ]]; then
  echo "Downloading libvorbis..."
  git clone $GIT_ARGS -b v1.3.7 https://github.com/xiph/vorbis libvorbis
fi

# Xiph libtheora
if [[ ! -d "libtheora" ]]; then
  echo "Downloading libtheora..."
  fetch_archive libtheora-1.1.1.tar.gz 40952956c47811928d1e7922cda3bc1f427eb75680c3c37249c91e949054916b \
    https://downloads.xiph.org/releases/theora/libtheora-1.1.1.tar.gz \
    https://ftp.osuosl.org/pub/xiph/releases/theora/libtheora-1.1.1.tar.gz
  tar -xzf libtheora-1.1.1.tar.gz
  mv libtheora-1.1.1 libtheora
  rm -f libtheora-1.1.1.tar.gz
fi

# GNU libiconv
if [[ ! -d "libiconv" ]]; then
  echo "Downloading libiconv..."
  fetch_archive libiconv-1.17.tar.gz 8f74213b56238c85a50a5329f77e06198771e70dd9a739779f4c02f65d971313 \
    https://ftp.gnu.org/gnu/libiconv/libiconv-1.17.tar.gz \
    https://mirrors.kernel.org/gnu/libiconv/libiconv-1.17.tar.gz
  tar -xzf libiconv-1.17.tar.gz
  mv libiconv-1.17 libiconv
  rm -f libiconv-1.17.tar.gz
fi

# Freedesktop uchardet
if [[ ! -f "uchardet/src/uchardet.cpp" ]]; then
  echo "Downloading uchardet..."
  rm -rf uchardet
  git clone $GIT_ARGS -b v0.0.8 https://gitlab.freedesktop.org/uchardet/uchardet.git uchardet
fi

# Freedesktop Pixman
# (the GitHub mirror is gone; use freedesktop's GitLab)
if [[ ! -f "pixman/pixman/pixman.c" ]]; then
  echo "Downloading Pixman..."
  rm -rf pixman
  git clone $GIT_ARGS -b pixman-0.42.2 https://gitlab.freedesktop.org/pixman/pixman.git pixman
fi

# PhysicsFS
if [[ ! -d "physfs" ]]; then
  echo "Downloading PhysicsFS..."
  git clone $GIT_ARGS -b release-3.2.0 https://github.com/icculus/physfs physfs
fi

# OpenAL Soft 1.23.0
if [[ ! -d "openal" ]]; then
  echo "Downloading OpenAL Soft..."
  git clone $GIT_ARGS -b 1.23.0 https://github.com/kcat/openal-soft openal
fi

# SDL2
if [[ ! -d "SDL2" ]]; then
  echo "Downloading SDL2..."
  git clone $GIT_ARGS -b release-2.26.3 https://github.com/libsdl-org/SDL SDL2
fi

# SDL2_image
if [[ ! -d "SDL2_image" ]]; then
  echo "Downloading SDL2_image..."
  git clone $GIT_ARGS --recurse-submodules -b release-2.6.3 https://github.com/libsdl-org/SDL_image SDL2_image
fi

# SDL2_ttf
if [[ ! -d "SDL2_ttf" ]]; then
  echo "Downloading SDL2_ttf..."
  git clone $GIT_ARGS --recurse-submodules -b release-2.20.2 https://github.com/libsdl-org/SDL_ttf SDL2_ttf
fi

# SDL2_sound
if [[ ! -d "SDL2_sound" ]]; then
  echo "Downloading SDL2_sound..."
  git clone $GIT_ARGS -b v2.0.1 https://github.com/icculus/SDL_sound SDL2_sound
fi

# OpenSSL 1.1.1t
if [[ ! -d "openssl" ]]; then
  echo "Downloading OpenSSL..."
  git clone $GIT_ARGS -b OpenSSL_1_1_1t https://github.com/openssl/openssl openssl
fi

# Ruby 3.1.0 (patched for mkxp-z)
if [[ ! -d "ruby" ]]; then
  echo "Downloading Ruby..."
  git clone $GIT_ARGS -b mkxp-z-3.1 https://github.com/mkxp-z/ruby ruby
fi

ruby_revision=a2d396ea42e1ec778bc516489afe7fde6f0cef5d
if [[ $(git -C ruby rev-parse HEAD) != "$ruby_revision" ]]; then
  git -C ruby fetch --depth 1 origin "$ruby_revision"
  git -C ruby checkout --detach "$ruby_revision"
fi
patch_root="$(cd ../../ci/patches && pwd)"
for patch_name in ruby-android-signals.patch ruby-android-utf8.patch; do
  ruby_patch="$patch_root/$patch_name"
  if ! git -C ruby apply --reverse --check "$ruby_patch" 2>/dev/null; then
    git -C ruby apply "$ruby_patch"
  fi
done
echo "Done!"
