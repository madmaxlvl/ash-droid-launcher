> **0.2.6 Thor test update:** viewport recovery, native game-state transport, real battle/move/target input, a Black/White-inspired keyboard, and speed/fit controls. [Details and hardware checklist](docs/DS-0.2.6.md). Physical testing is required; a successful build does not verify gameplay.

# PokéFusionDS

An Android ARM64 mkxp-z application for Pokémon Infinite Fusion Kanto and Hoenn, targeting the AYN Thor.

**0.2.4 reached gameplay on an AYN Thor using an existing game folder, as reported by the owner.** Version 0.2.5 adds game-backed DS touch menus and display routing; its new game integration still requires Thor testing. Custom battle, fusion, Pokédex and Pokémon summary pages remain unfinished.

## Downloads and testing

Use the [GitHub releases](https://github.com/madmaxlvl/ash-droid-launcher/releases) and read the [0.2.5 changes and verification checklist](docs/DS-0.2.5.md). Historical runtime and signing findings are in the [0.2.4 recovery notes](docs/RECOVERY-0.2.4.md).

- `PokeFusionDS-0.2.5.apk` retains `com.pokefusionds.player` and the published 0.2.4 recovery signing certificate. Install it over that 0.2.4 build; keep the existing game folder and saves.
- Enable **DS touch menus** for the game-backed field, pause, party, bag, contextual-choice and naming interfaces. Use **Screen arrangement** for manual display selection.
- If still using 0.2.3, keep it installed: its old signing key is unavailable. Read the recovery notes before migration; the separate 0.2.4 Recovery Test package can coexist with it.
- Games and proprietary game assets are not bundled. Existing extracted installations can be linked without downloading them again.

## Source layout

| Path | Purpose |
|---|---|
| `app/src/main/java/.../launcher` | Game library, storage, settings, diagnostics and guarded game adapters |
| `app/src/main/java/org/libsdl/app` | SDL Android activity/input/display integration and existing bottom-screen surfaces |
| `app/src/main/assets` | Ruby scene bridge, device metadata and application assets |
| `app/src/main/res` | Branding, icons, Android resources and layouts |
| `app/jni/mkxp-z` | Native RPG Maker runtime and Ruby/HTTP bindings |
| `app/jni/get_deps.sh`, `Makefile` | Pinned Android native dependency build |
| `ci` | Build logging, Android Ruby patch, package verification and save-preservation checks |
| `docs` | Recovery decisions, known issues, testing and migration limits |

## Builds

[PokéFusionDS Android](https://github.com/madmaxlvl/ash-droid-launcher/actions/workflows/pokefusionds-build.yml) is the supported Android workflow. It builds checked-in sources using Java 17, Android SDK 33 and NDK r25c; verifies ARM64 ELF files, package identity and signatures; and uploads APKs, checksums and logs. No application source or icon is generated from embedded YAML.

CI produces release APKs. Without private release secrets it uses a disposable artifact signer; published downloads are re-signed and verified with the persistent 0.2.4 recovery key. Raw CI artifacts cannot replace an installed signed release. Never commit private signing material.

`ci/build-recovery-test.sh` produces the separate test package and restores the primary application ID afterward. DS adapter/display tests run through `ci/test-ds.sh`; Android interaction/layout and reversible-adapter tests run through `testDebugUnitTest`. Save-preservation checks run through `ci/test-save-files.sh`. These are developer scripts; Thor users do not need development tools.

## Credits and licensing

Based on [Ash Droid Launcher](https://github.com/afsenovilla/ash-droid-launcher), [mkxp-z](https://github.com/mkxp-z/mkxp-z), and its Android port. Existing GPL-2.0-or-later licensing and third-party dependency notices remain applicable. Upstream changelog history is retained below the PokéFusionDS entries.

Pokémon is a trademark of its respective owners. This project is not affiliated with Nintendo, Game Freak or The Pokémon Company.
