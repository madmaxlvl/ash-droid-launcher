# PokéFusionDS

Android ARM64 player for Pokémon Infinite Fusion Kanto and Hoenn, built around mkxp-z and the AYN Thor's two displays.

**0.3.15 source snapshot** · [Published downloads](https://github.com/madmaxlvl/ash-droid-launcher/releases) · [Release behavior](docs/DS-0.3.15.md). A source snapshot is not a claim that a matching public release has been published.

The game runs on one display; game-aware touch menus run on the other. On a single display the game uses its native interface. Games and ROMs are not bundled. This is a public testing release: automated verification does not establish physical Thor gameplay stability.

## What's in 0.3.15

- Richer circular buttons with saturated enamel shading, inset label bands, layered rims and a red/cream Poké Ball theme.
- Moving rim lights and an opening light sweep, soft selection glows, compressed press artwork and bounded touch ripples. Button positions and touch paths remain fixed.
- Distinct illustrated actions: a closed Poké Ball's two wobbles and rest, sword impact glints, two sneaker strides, a swaying bag, Pokédex glints, save bobs and Quest Log sparkles.
- Dynamic, Reduced and Still settings apply to the effects, alongside Android's animator setting. Animation stops when the menu is hidden or detached.
- Retain the header-free secondary pages, native text contrast fixes, synchronized keyboard, Quest Log and bottom-screen Pokédex controls.
- [0.3.15 behavior and Thor checks](docs/DS-0.3.15.md).

## Included interface features

- Circular overworld menu with eight curved surrounding options; Pokémon stays in the center. **Game Menu**, between **App Options** and **Game Options**, opens the game's own commands with original indices and pagination.
- Circular battle menu with **Fight** in the center, **Bag** left, **Pokémon** right, **INFO** above and **Run** below. Status conditions and stat buffs/debuffs appear **inside INFO only**. INFO shows both active sides, all seven stat stages, moves, abilities and a symbol key.
- Clipped animated button artwork, crossing swords, a sneaker, closed Poké Ball wobble, Pokémon-font labels, type symbols, type-colored move cards and effectiveness indicators.
- **App Options** has three clearly numbered pages: resume, return to launcher, speed, display, audio, feedback, animation, diagnostics and controller help. There are no Play/Runtime/Help tabs or duplicate app gameplay-rule overrides.
- Save & Exit waits for the native save screen's successful result. Cancelled or failed saves keep the game open. Save is available only when the game permits it.
- Per-edition **Check Game & Sprite Updates** from the launcher. Checks are read-only; unknown imported revisions, customized catalogs and offline results are identified rather than presented as confirmed updates.
- Per-edition uninstall preserves saves and backups. Linked external installations are detached without deleting their files. Running-game and reviewed-location guards prevent accidental removal of another slot.
- Loading stages and elapsed time, stable menu transitions, local Back controls for Trainer ID and battle INFO, and the established Unicode-path runtime correction.

See [controls, compatibility and hardware checks](docs/DS-0.3.9.md).

## Installation

Install the signed release APK over the standard-package 0.2.4–0.3.14 builds. Version 0.3.15 uses Android version code **28**, so it updates both public 0.3.9 (code 22) and the earlier 0.3.9 hotfix (code 21). Package: `com.pokefusionds.player`. The published certificate matches the recovery release signer; no game redownload or app uninstall is needed.

Launch the existing extracted game folder. Kanto and Hoenn have separate installation slots. For an existing microSD installation, choose the complete extracted folder containing `Game.ini`, `Data`, `Graphics` and `Audio`. Export saves before uninstalling the Android application itself; removing the Android app can erase its private data. For old 0.2.3 installs, read the [signing migration notes](docs/RECOVERY-0.2.4.md).

Native Game Options remain the source of gameplay rules, including any Nuzlocke toggle supplied by that game version. Native Pokédex browsing and Quest Log controls are integrated. Custom summary, fusion and storage replacements remain unfinished; their original game interfaces remain available. No link trades/battles, save editor, rewind or emulator cheat-code system is claimed.

## Source and builds

| Path | Purpose |
|---|---|
| `app/src/main/java/.../launcher` | Installation library, safe removal, update checks, diagnostics and guarded script hooks |
| `app/src/main/java/.../ui` | Animated artwork, type/status symbols, curved menu geometry and typography |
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
