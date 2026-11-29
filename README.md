# PokéFusionDS

An Android ARM64 mkxp-z application for Pokémon Infinite Fusion Kanto and Hoenn, targeting the AYN Thor.

**0.2.4 is a runtime recovery candidate. A successful Thor game launch is still unverified.** The full Nintendo DS party, inventory, battle and fusion interfaces are not complete.

## Downloads and testing

Use the [recovery release](https://github.com/madmaxlvl/ash-droid-launcher/releases) and read the [recovery notes and verification checklist](docs/RECOVERY-0.2.4.md).

- `PokeFusionDS-0.2.4.apk` retains `com.pokefusionds.player`.
- `PokeFusionDS-0.2.4-Recovery-Test.apk` uses a separate diagnostic package and can coexist with 0.2.3.
- **Keep 0.2.3 installed.** Its signing key is unavailable and older save exports may omit Android-private saves. Use Recovery Test for the first hardware test.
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

CI uses a debug signer unless the private signing secrets documented in the recovery notes are configured. Published recovery downloads use the persistent recovery key. Never commit private signing material.

`ci/build-recovery-test.sh` produces the separate test package and restores the primary application ID afterward. Save-preservation checks run through `ci/test-save-files.sh`. These are developer scripts; Thor users do not need development tools.

## Credits and licensing

Based on [Ash Droid Launcher](https://github.com/afsenovilla/ash-droid-launcher), [mkxp-z](https://github.com/mkxp-z/mkxp-z), and its Android port. Existing GPL-2.0-or-later licensing and third-party dependency notices remain applicable. Upstream changelog history is retained below the PokéFusionDS entries.

Pokémon is a trademark of its respective owners. This project is not affiliated with Nintendo, Game Freak or The Pokémon Company.
