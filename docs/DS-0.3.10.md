# PokéFusionDS 0.3.10 — Synchronized naming and simpler menus

Version 0.3.10 / Android version code 23 updates the standard release in place. Install over 0.3.9; do not uninstall the Android application or remove game/save folders.

## One game-owned keyboard

The game uses a four-tab alphabetical character grid. Earlier bottom-screen naming built a separate five-tab QWERTY layout and maintained its own selected tab. It could disagree with the visible game keyboard. A reversed selection check also highlighted unselected naming controls.

The Ruby bridge now publishes the native character tables, their exact order and spacing, localized tab labels, active tab, native cursor and name insertion position. Android draws that snapshot. Touch keys carry the source tab and native slot index; Ruby rejects a queued key from a tab that has already changed. Touch selection moves the original native cursor and edits the same game helper. Tabs call the game's original tab-change routine. Physical input continues through the original game loop, with its cursor mirrored below. The independent PAD: TOP/TOUCH switch is removed.

Full-name replacement, min/max length, accents, symbols, deletion and confirmation follow the native helper and limits. One touch frame does not also accept a simultaneous physical confirm. Missing or malformed keyboard metadata leaves a read-only waiting state while native controls remain available; Android does not invent a replacement alphabet.

Native naming creates an underline sprite for every possible name character. While DS naming is connected, only its insertion caret remains visible; unused-slot dashes are hidden. Original placeholder visibility returns when DS integration is unavailable. This addresses a concrete source of the reported dashes; device-specific rendering artifacts still require a Thor check.

## Matching menus and removing duplicates

Opening the actual pause menu with the controller now shows its real command list directly on the bottom display, including game-specific/custom entries. Labels, ordering, selected index and pagination come from the native menu. The overworld ring remains the field shortcut screen; its Game Menu button opens those native commands.

- Field: App Options appears once, in the ring. Other screens retain one footer entry where needed. The open App Options panel has no duplicate entry pointing back to itself.
- Battle commands: INFO appears once, in its ring sector. Move and target screens retain one INFO shortcut.
- INFO: Symbol Key appears once, as a tab. Its duplicate footer shortcut and redundant header INFO shortcut are removed. Status effects and all seven stat stages remain inside INFO.

## Visual theme drafts

Three visual directions were drafted for a future design pass: Fusion Classic (cream/green/coral, closest to the native pixel adventure), Fusion Eclipse (indigo/cyan/violet energy) and Fusion Lab (pearl/aqua/amber laboratory). Shared infinity/fusion motifs retain the circular controls. These are design samples, not implemented themes in this patch. Existing Pokémon labels and game data remain in the application.

## Validation and Thor check

Automated verification covers the production Android keyboard/menu views, exact native-slot mapping, selected-tab acknowledgement, one keyboard highlight, duplicate control counts, malformed snapshots, and both pinned Kanto/Hoenn naming loops. Each edition's native naming tests cover physical cursor input, tab animation, stale-tab rejection, simultaneous-input suppression, full-length replacement, optional cancellation and underline restoration. The release report lists actual totals and build/signing details.

On Thor, name a caught Pokémon with touch and controller; switch UPPER/lower/accents/other on either screen and compare the active tab and highlighted character. Confirm that one key produces one character, limits work and unused name slots no longer show a row of dashes. Open Start/Game Menu and compare the actual commands. Check single App Options, INFO and Symbol Key entries. Physical hardware behavior is not established by host tests.

The ARM64 runtime and published release signer are unchanged. Full native game/theme replacements remain outside this patch; see the [0.3.9 compatibility notes](DS-0.3.9.md) and [build instructions](BUILDING.md).
