# PokéFusionDS

Android ARM64 player for Pokémon Infinite Fusion Kanto and Hoenn, built around mkxp-z and the AYN Thor's two displays.

**0.4.7 source snapshot** · [Published downloads](https://github.com/madmaxlvl/ash-droid-launcher/releases) · [Release behavior](docs/DS-0.4.7.md). A source snapshot is not a claim that a matching public release has been published.

The game runs on one display; game-aware touch menus run on the other. On a single display the game uses its native interface. Games and ROMs are not bundled. This is a public testing release: automated verification does not establish physical Thor gameplay stability.

## What's in 0.4.7

- Larger, high-contrast double-chevron title arrows on both screens, with a gentle repeating bounce and pulse.
- A wide gold-edged touch control retains a fixed target; Dynamic, Reduced and Still motion settings remain respected.
- [0.4.7 behavior and device checks](docs/DS-0.4.7.md).

## What's in 0.4.6

- Restore original character-dialogue spacing while retaining readable colors and lighter lettering. Menu margins remain independent.
- Replace title/Continue overflow instructions with graphical arrows. Keep circular Continue, original choices and command indices.
- [0.4.6 behavior and device checks](docs/DS-0.4.6.md).

## What's in 0.4.5

- Correct contrast for the native game's icon-bearing menu options and remove layered text shadows/engine outlines from reading windows.
- Add native text margins with matching sizing and clipping; preserve fixed-window row capacity and original game fonts/icons.
- Lighten the touch labels' extra outlines while retaining the Pokémon font and detailed artwork.
- Show explicit native title/options navigation cues and real option ranges; add launcher overflow footers and visible scrollbars.
- [0.4.5 behavior and device checks](docs/DS-0.4.5.md).

## What's in 0.4.4

- Detailed painted menu illustrations, matching utility artwork and distinct saturated colors for all main/battle options.
- Cleaner game-selection cards; original game-owned Continue graphics and ordered native choices with unchanged command indices.
- Separate first-setup and first-play notices, an optional red official Discord link, clear non-affiliation and guidance for the game's download-source question.
- Fixed circular controls, readable data panels, Info-only status/stages, per-edition saves and existing folder/install/update tools retained.
- [0.4.4 behavior and device checks](docs/DS-0.4.4.md).

## What's in 0.4.3

- A vivid cartoon presentation with inked outlines, sticker labels, cel shadows, comic halftone and decorative stars across launcher and touchscreen pages.
- Independently animated icon parts: clashing swords, a stepping left-facing sneaker, a hinged backpack flap, open Gen 1 Pokédex, wobbling closed Poké Ball, pages, gears and save accents.
- Brighter edition covers, independently bouncing credited starter artwork, matching native buttons/dialog actions and the shared passive loading style.
- Fixed touch geometry and label areas; opaque data panels, type-color move rails and existing motion controls. Native title cards use the same comic palette.
- [0.4.3 behavior and device checks](docs/DS-0.4.3.md).

## What's in 0.4.2

- A single circular Continue action; native secondary commands live on a separate Game Options page with original indices and synchronized controller selection.
- Passive loading with an animated Poké Ball, actual stage and elapsed time. No Files/Saves/Display/Menus sectors or inactive controls.
- Focused launcher Continue pages, separate Manage Games, shared backgrounds/action colors and matching blue-white native message windows.
- Genuine choice prompts retain styled curved selections and the game's cancel rules. Native libraries, game fonts, save formats and existing installation behavior are retained.
- [0.4.2 behavior and device checks](docs/DS-0.4.2.md).

## What's in 0.4.1

- Circular Continue, language and difficulty prompts with the main touch menu's curved colors, artwork, lettering and animation.
- One matching preparation/runtime loading panel, illustrated Continue/Play actions and themed dialog captions. Forced choices have no inactive navigation strip.
- Reversible native Continue-card/background styling while retaining game-owned trainer/party/save data, fonts and command handling.
- [0.4.1 behavior, verification and device checks](docs/DS-0.4.1.md).

## What's in 0.4.0

- A modern anime adventure library with distinct Kanto/Hoenn covers, credited starter Pokémon artwork, Pokémon display lettering and animated companions.
- Dedicated edition pages for setup, play, updates, saves and uninstall. App Options has three numbered pages with touch, D-pad and L/R navigation.
- A required location/review step before official downloads, ZIP installations and folder copies. Choose app storage or browse shared/internal/SD storage, create a named folder, and review game/save paths and available space.
- A folder browser with parent navigation, bounded folder pages and inline creation errors. Canceling a location review does not change the selected installation.
- Matching setup dialogs, real transfer percentages/speed/ETA, installation stages and cooperative cancellation. Wrong-edition ZIPs are rejected before replacing game files, and ZIP operations use the same runtime lease as other installation operations.
- Brighter shared menu surfaces, larger contained illustrations, and the circular main/battle menus with their fixed touch paths and motion controls. Native text, keyboard, Quest Log, Pokédex and Info behavior is retained.
- [0.4.0 behavior and Thor checks](docs/DS-0.4.0.md).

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

Install the signed release APK over the standard-package 0.2.4–0.3.15 builds. Version 0.4.0 uses Android version code **29**, so it updates both public 0.3.9 (code 22) and the earlier 0.3.9 hotfix (code 21). Package: `com.pokefusionds.player`. The published certificate matches the recovery release signer; no game redownload or app uninstall is needed.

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

The six starter illustrations used in edition cards are unmodified images from the pinned PokéAPI sprites official-artwork collection. Its notice, exact upstream commit, paths and checksums are included in [the artwork directory](app/src/main/assets/ui/companions/README.md) and in App Options → Artwork & credits. The code license does not relicense the character images.

Pokémon is a trademark of its respective owners. This project is not affiliated with Nintendo, Game Freak or The Pokémon Company.
