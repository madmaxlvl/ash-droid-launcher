# PokéFusionDS

Android ARM64 player for Pokémon Infinite Fusion Kanto and Hoenn, built around mkxp-z and the AYN Thor's two displays.

**[Download PokéFusionDS 0.3.10](https://github.com/madmaxlvl/ash-droid-launcher/releases/tag/v0.3.10)** · **[Download the complete source](https://github.com/madmaxlvl/ash-droid-launcher/archive/refs/tags/v0.3.10.zip)**

The game runs on one display; game-aware touch menus run on the other. On a single display the game uses its native interface. Games and ROMs are not bundled. This is a public testing release: automated verification does not establish physical Thor gameplay stability.

## What's in 0.3.10

- The bottom naming keyboard now mirrors the game's exact four-tab character grid, active tab and cursor. Touch uses native key slots, stale-tab taps are rejected, controller input stays native, and the reversed keyboard highlight is corrected.
- Unused native name-slot underlines are hidden during DS naming, leaving one insertion caret. Original visibility returns when DS integration is unavailable.
- Actual pause menus immediately show their real command list on the bottom display. Duplicate App Options, battle INFO and Symbol Key shortcuts are removed.
- [0.3.10 changes and hardware checks](docs/DS-0.3.10.md). The new Infinite Fusion theme samples are drafts; this patch retains the current visual theme.

## Included interface features

- Circular overworld menu with Pokémon in the center and fixed curved surrounding buttons. **Game Menu**, between **App Options** and **Game Options**, opens the game's own commands with original indices and pagination.
- Battle ring with **Fight** in the center, **Bag** left, **Pokémon** right, **INFO** above and **Run** below. Status conditions and stat buffs/debuffs appear **inside INFO only**. INFO shows both active sides, all seven stat stages, moves, abilities and a symbol key.
- Large animated button artwork, crossing swords, a sneaker, closed Poké Ball wobble, Pokémon-font labels, type symbols, type-colored move cards and effectiveness indicators.
- **App Options** has three clearly numbered pages: resume, return to launcher, speed, display, audio, feedback, animation, diagnostics and controller help. There are no Play/Runtime/Help tabs or duplicate app gameplay-rule overrides.
- Save & Exit waits for the native save screen's successful result. Cancelled or failed saves keep the game open. Save is available only when the game permits it.
- Per-edition **Check Game & Sprite Updates** from the launcher. Checks are read-only; unknown imported revisions, customized catalogs and offline results are identified rather than presented as confirmed updates.
- Per-edition uninstall preserves saves and backups. Linked external installations are detached without deleting their files. Running-game and reviewed-location guards prevent accidental removal of another slot.
- Loading stages and elapsed time, stable menu transitions, local Back controls for Trainer ID and battle INFO, and the established Unicode-path runtime correction.

See [controls, compatibility and hardware checks](docs/DS-0.3.9.md).

## Installation

Install the signed release APK over the standard-package 0.2.4–0.3.9 builds. Version 0.3.10 uses Android version code **23**, so it updates both public 0.3.9 (code 22) and the earlier 0.3.9 hotfix (code 21). Package: `com.pokefusionds.player`. The published certificate matches the recovery release signer; no game redownload or app uninstall is needed.

Launch the existing extracted game folder. Kanto and Hoenn have separate installation slots. For an existing microSD installation, choose the complete extracted folder containing `Game.ini`, `Data`, `Graphics` and `Audio`. Export saves before uninstalling the Android application itself; removing the Android app can erase its private data. For old 0.2.3 installs, read the [signing migration notes](docs/RECOVERY-0.2.4.md).

Native Game Options remain the source of gameplay rules, including any Nuzlocke toggle supplied by that game version. Full custom Pokédex, summary, fusion, storage and quest replacements are unfinished; their original game interfaces remain available. No link trades/battles, save editor, rewind or emulator cheat-code system is claimed.

## Source and builds

| Path | Purpose |
|---|---|
| `app/src/main/java/.../launcher` | Installation library, safe removal, update checks, diagnostics and guarded script hooks |
| `app/src/main/java/.../ui` | Animated artwork, type/status symbols, circular geometry and typography |
| `app/src/main/java/org/libsdl/app` | Android SDL/input/display integration and bottom-screen menus |
| `app/src/main/assets` | Ruby bridge, adapters, fonts and app assets |
| `app/jni/mkxp-z` | Native RPG Maker runtime and Ruby/HTTP bindings |
| `app/jni/get_deps.sh`, `Makefile` | Native dependency/source build |
| `ci` | Tests, pinned game references, native-runtime lock and APK verification |
| `docs` | Controls, recovery history, compatibility and verification limits |

The [Android workflow](https://github.com/madmaxlvl/ash-droid-launcher/actions/workflows/pokefusionds-build.yml) compiles checked-in Java/Ruby/assets using Java 17 and Android SDK 33. Normal builds reuse the seven unchanged ARM64 libraries from the public 0.3.2 APK, validating the APK and every library against `ci/runtime-lock.json`. No Java, resources, fonts or Ruby scripts are copied from that APK.

For a complete native rebuild, run the same workflow manually with **full_native** enabled. This retains the NDK r25c dependency, Ruby Unicode startup and mkxp-z source build. The normal runtime-reuse path does not claim byte-for-byte native reproducibility from a different host toolchain. [Build details](docs/BUILDING.md).

The workflow needs only `contents: read`; it never commits, pushes or publishes source. It uploads test reports and release artifacts. Without private release secrets it uses a disposable artifact signer; only the published, persistent-key APK can update an existing release installation. Never commit signing keys.

## Credits and licensing

Based on [Ash Droid Launcher](https://github.com/afsenovilla/ash-droid-launcher), [mkxp-z](https://github.com/mkxp-z/mkxp-z) and its Android port. The repository's GPL-2.0-or-later license and existing dependency notices apply to the corresponding code. Fonts have separate provenance and notices in [the font directory](app/src/main/assets/fonts/README.md).

Pokémon is a trademark of its respective owners. This project is not affiliated with Nintendo, Game Freak or The Pokémon Company.
