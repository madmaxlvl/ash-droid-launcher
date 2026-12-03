# PokéFusionDS

An Android ARM64 mkxp-z player for Pokémon Infinite Fusion Kanto and Hoenn on the AYN Thor.

**0.3.3 adds a cartoon-styled Game Menu and expanded enemy details.** The owner confirmed that 0.3.2 worked after the Unicode-path runtime correction. This release retains that correction, adds game-backed Moves and Ability pages, and consolidates speed, Fill Screen and other runtime controls on the bottom screen. [Controls, feature matrix and test steps](docs/DS-0.3.3.md).

## Downloads and testing

[Download PokeFusionDS-0.3.3.apk](https://github.com/madmaxlvl/ash-droid-launcher/releases/download/v0.3.3/PokeFusionDS-0.3.3.apk) · [Releases and verification reports](https://github.com/madmaxlvl/ash-droid-launcher/releases)

- Install the published APK over the standard-package 0.2.4–0.3.2 release. Package `com.pokefusionds.player`, existing settings, extracted game folders and save paths are retained. No game redownload, folder rename or uninstall is needed.
- Press Play with the existing folder. If Play closes again, send the new current runtime report. The startup log now records all four Ruby encodings before loading bindings. Safe launch once is available in diagnostics.
- Linked microSD saves persist beside the installation. Existing private saves are copied only when there is no conflict. Automatic snapshots and restoration are under **Runtime diagnostics & DS mode**. Uninstalling can still remove app-private data; export before uninstalling.
- Enable **DS touch menus** for game-backed overworld, pause, party, bag, choice, Options, battle and naming controls. Original game menus remain visible on the top display. Screen arrangement supports manual display selection and either launcher display.
- **Game Menu** replaces More and opens a local bottom-screen panel. Speed Toggle, remembered Boost Speed, Fill Screen, audio, feedback and motion controls are under Runtime. Play follows native game unlocks; Help provides Resume, Back/Home and a confirmed Return to Launcher.
- In battle, **INFO** opens optional Stats, Moves and Ability pages; they default off and are saved per game. **Back** returns one menu; **Home** returns through cancellable game menus to the overworld grid or battle commands. Forced choices and active turns remain controlled by the game.
- **Menu motion** in launcher settings offers Dynamic, Reduced and Still modes; presentation animation is separate from game speed.
- The first launch after an app/game/resource change may still need a full filename scan. Later launches can reuse an app-private index. Game scenes are not run or saves advanced before Play.
- The owner reported gameplay on Thor, followed by flicker, slow loading and selection problems in earlier releases. The owner reports native menu/visual corruption in 0.2.8. Pixel tests reproduce two runtime defects corrected in 0.2.9; the affected Thor screens still require verification. Passing CI does not prove gameplay stability.
- Custom fusion, complete Pokédex/summary and Pokégear screens remain unfinished. These functions retain their original game interfaces.
- Games, ROMs and proprietary game assets are not bundled. Existing extracted microSD installations can be used directly.
- If still on 0.2.3, read the [signing and migration notes](docs/RECOVERY-0.2.4.md) first: its old key differs. Do not uninstall it without a verified backup.

## Source layout

| Path | Purpose |
|---|---|
| `app/src/main/java/.../launcher` | Game library, storage, settings, diagnostics and guarded game adapters |
| `app/src/main/java/.../ui` | Code-drawn shared button surfaces, crests, launcher header and presentation preferences |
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

`ci/build-recovery-test.sh` produces the separate test package and restores the primary application ID afterward. DS adapter/display tests run through `ci/test-ds.sh`; Android interaction/layout and reversible-adapter tests run through `testDebugUnitTest`. Save-preservation checks run through `ci/test-save-files.sh`. `ci/test-ruby-utf8.sh` reproduces the Unicode-path failure with the pinned Ruby source and exercises the corrected Android locale implementation in a host VM. These are developer scripts; Thor users do not need development tools.

## Credits and licensing

Based on [Ash Droid Launcher](https://github.com/afsenovilla/ash-droid-launcher), [mkxp-z](https://github.com/mkxp-z/mkxp-z), and its Android port. Existing GPL-2.0-or-later licensing and third-party dependency notices remain applicable. Upstream changelog history is retained below the PokéFusionDS entries.

Pokémon is a trademark of its respective owners. This project is not affiliated with Nintendo, Game Freak or The Pokémon Company.
