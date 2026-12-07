# PokéFusion3DS compatibility work

Target: New Nintendo 3DS, New 3DS XL and New 2DS XL with a homebrew environment.
Status: development probe. Infinite Fusion startup, gameplay, saving and physical performance
are not yet verified. This is not a finished 3DS release. The Android 0.4.7 application is separate.

## Try the native self-check

Copy the archive's `3ds` and `rmxp3ds` folders to the root of a homebrew-ready New 3DS family's
SD card. Open **PokeFusion3DS** in Homebrew Launcher, then choose **PokeFusion3DS-SelfTest** if
the runtime shows a game picker. The test displays its real result and memory measurements.
Press B to close it. Its result is saved to `/rmxp3ds/test/pokefusion-native.txt`; startup/errors
also go to `/rmxp3ds/mkxp-stderr.txt`. Preserve those files when reporting a hardware result.
The included self-check is synthetic and contains no game data or saves.

Installing this check does not make Infinite Fusion playable. The runtime still needs a
separate, complete game installation prepared with the converter, followed by compatibility
work and validation. Keep existing games and saves backed up; do not merge test folders over
your game files.

The runtime and converter commits, Ruby version and SDK image are pinned in `runtime-lock.json`.
The mkxp-z-3ds runtime supplies RGSS1, CRuby and the PICA200 renderer. The converter supplies
validation and SD packaging. Our extension records actual model/heap measurements and adds an
Infinite Fusion profile for its loose Ruby script layout and 512 × 384 logical screen.

With the pinned toolchain installed, run
`bash ports/3ds/build.sh --runtime-dir /path/to/runtime --build-dir /path/to/build`.
The script produces `PokeFusion3DS.3dsx` and its Homebrew Launcher metadata.

`prepare-game.py --help` describes preparation of a separately installed game. It copies the
game to a separate SD layout through the pinned converter, without altering the original.
Game data, screenshots, sprites, music and saves must stay outside this repository and CI.

Validation order: runtime self-checks, actual Infinite Fusion startup, map movement, battles,
catching/fusion, saving/loading, then the game-aware touch interface. Emulator correctness
does not establish physical console performance. Original 3DS/2DS compatibility is not claimed.

## Sources and licenses

- Runtime: https://github.com/michvllni/mkxp-z-3ds, GPL-2.0-or-later.
- Converter/test harness: https://github.com/michvllni/rmxp3ds, GPL-3.0-or-later.
- SDK/graphics libraries: devkitPro, libctru and citro3d, with their upstream notices.
- The native extension and build files use GPL-2.0-or-later. `convert.rb` uses GPL-3.0-or-later
  because it imports the external GPL-3.0-or-later converter. Upstream converter source is not
  copied here. SPDX headers identify each file's license.

The pinned runtime currently has silent audio and unavailable HTTP requests. Those are known
compatibility gaps, not working Infinite Fusion features. No claim is made for a complete game.
