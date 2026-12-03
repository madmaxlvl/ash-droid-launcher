# PokéFusionDS 0.3.2: Unicode-path startup recovery

This release addresses a reproduced native Ruby startup defect. Full Infinite Fusion gameplay on AYN Thor remains unverified until a device test confirms it. The broader companion feature expansion remains unfinished.

## Evidence and root cause

The owner's 0.3.1 report names build `5927064657853de72a0a32ec327eb375f65aa282`. Startup reaches `configuration bindings ready; Zlib begin`, before game scripts and DS adapters execute. Android reports SIGSEGV, a stack pointer outside writable memory and repeated library-loader/transcoder frames despite the explicit 8 MiB RGSS thread stack.

The retained 0.3.1 `libruby.so` symbols match the packaged library's executable bytes. Symbolication maps the repeated frames to `get_loaded_features_index`, `rb_feature_p`, `search_required`, `require_internal`, `load_transcoder_entry`, `str_cat_conv_enc_opts`, `file_path_convert` and `rb_construct_expanded_load_path`.

The pinned Android dependency build targets API 24 and configures `ac_cv_header_langinfo_h=no`. Ruby's `NO_LOCALE_CHARMAP` fallback selects US-ASCII for both locale and filesystem encodings. Changing the default external/internal encoding to UTF-8 does not replace that fallback. A UTF-8 load path containing `PokéFusionDS` then needs conversion while Ruby expands `$LOAD_PATH`. Loading that converter re-enters `require` and expands the same path recursively. The stack overflows before Zlib can load.

This mechanism was reproduced using the exact pinned Ruby revision, `a2d396ea42e1ec778bc516489afe7fde6f0cef5d`, compiled with the same no-locale-charmap condition. An ASCII working folder loads the actual statically linked Zlib extension and passes binary compression checks; `PokéFusionDS` produces `SystemStackError` in the loader. The host VM reports the Ruby exception; the owner's Android build instead terminates with the recorded native stack overflow. The tests reproduce the recursion mechanism, not the complete Android signal handler.

## Correction

- Apply a small Android-only patch to the existing pinned Ruby dependency. Locale and filesystem encodings are UTF-8 even when `langinfo.h` is unavailable. Other platforms retain their existing behavior; the runtime and licenses are unchanged.
- Supply `-EUTF-8:UTF-8` during VM bootstrap and label configured Ruby load paths as UTF-8.
- Emit `PFD032 Ruby encodings locale=UTF-8 filesystem=UTF-8 external=UTF-8 internal=UTF-8` before native bindings. Reject an incompatible filesystem encoding before it can enter the recursive loader.
- Require real Zlib inside the existing protected startup call. Surface a real initialization failure instead of hiding it and continuing into game scripts.

No game-folder renaming, moving, duplication or game download is needed. This change does not alter save storage, delete files, disable certificate validation or fabricate network responses. Existing 0.3.1 persistent saves and snapshots remain included, alongside the animated controls, Back/Home navigation and optional opponent information from 0.3.0.

## Regression and build verification

`ci/test-ruby-utf8.sh` archives the exact pinned unpatched source, compiles a host Ruby VM with static Zlib and reproduces the failure. It then compiles the production `localeinit.c` Android branch into that VM and repeats the tests. Only that translation unit selects Android code; the host VM keeps Linux's native threading and GC ABI. This is a real Ruby runtime regression, not an Android emulator or a mocked encoding API.

The two controls cover ASCII success and accented-path failure. Six patched scenarios cover ASCII, accented, Japanese, the reported Kanto path shape, Hoenn and a second accented folder under C and C.UTF-8 locales. Every patched scenario checks the four encodings, 100 binary Zlib round trips, a real Windows-1252-to-UTF-8 conversion, a Unicode-named required library, a binary Marshal save round trip and directory listing.

The workflow runs this regression before compiling the ARM64 Android dependencies. Existing adapter, save-preservation, native GLES pixel, Android interaction, APK signature and architecture checks remain required. The release verification report records actual build results; source notes do not substitute for a successful build.

## Minimal Thor test

1. Install `PokeFusionDS-0.3.2.apk` over the standard-package 0.3.1 release. Keep the existing app, extracted microSD folder and saves.
2. Press Play once using the existing linked folder. Wait for the first filename scan if required.
3. If it closes, copy the new **Runtime diagnostics & DS mode → current report**. The four encoding values and the last startup stage will identify whether this failure was passed.
4. If the title screen opens, load a save and check the previously affected Options, party and pause menus. Then test one battle and save/load before relying on the build for extended play.

## Acceptance status

| Item | Status / evidence |
|---|---|
| Ruby Unicode-path failure | Verified: reproduced with exact pinned Ruby source and no-locale condition |
| Corrected Android locale implementation | Verified in real host Ruby runtime: two controls and six patched scenarios |
| Actual Zlib, text conversion and binary save round trips | Verified in the six patched host scenarios |
| Android ARM64 APK, signature and source identity | Recorded in the release verification report after build |
| Existing folder/save configuration | Retained; no storage implementation changes in 0.3.2 |
| Thor game boot, title screen and save loading | Requires physical AYN Thor testing |
| Earlier menu corruption and missing sprites | Native fixes retained; affected Thor scenes require physical testing |
| Battle, audio, sprite downloads and dual-display input | Implemented features remain unverified on physical Thor for this release |
| Full custom Dex, summary, fusion and Pokégear pages | Not implemented in full |

The root cause above is supported by the matching backtrace and reproduction. It does not establish that every later game scene, device-specific renderer issue or game version is correct.
