# PokéFusionDS 0.3.9

The bottom battle command page contains Fight, Bag, Pokémon, Run and INFO. Status and stat-stage badges are drawn only inside INFO. This does not alter the game's own top-screen HUD.

## Menus and controls

The overworld uses a fixed circular layout with Pokémon in the center. Bag, Pokédex, Trainer ID, Save, Game Options, Game Menu and App Options curve around it. Availability follows actual game progression. Game Menu opens the native pause commands, including edition-specific entries, without substituting app features. Lists retain original command indices and show page indicators.

App Options contains fourteen options on three numbered pages. Resume closes the panel. Return to Launcher offers Save & Exit, Exit Without Saving and Cancel. Save & Exit is enabled only at a compatible legal overworld save point; it waits for a nonce-matched native `saved` result. Cancellation, exceptions and missing acknowledgements do not silently exit. The native save UI continues to own prompts and saving.

The remaining options are Fast-forward, Fast-forward Speed, Screen Size, Menu Animation, Button Sounds, Touch Vibration, Volume Down/Up, Mute Audio, Keep Screen On, Copy Error Report and Controls. D-pad selects, A confirms, B/System Back closes the local panel, and L/R switch pages. Android volume keys remain available. Forced choices and active battle turns cannot be bypassed with Home.

Trainer ID and INFO have local Back controls. The native menu transition retains the prior bottom frame briefly to avoid flashing a blank screen; stale taps remain blocked. Loading reports stages and elapsed time rather than an invented completion percentage.

## Battle information

INFO shows the current active allies and opponents, with independent cycling for doubles. Stats contains HP, level, types, status, current battle attributes and stage changes for Attack, Defense, Special Attack, Special Defense, Speed, Accuracy and Evasion. Moves and Abilities read the current game battlers, including unused enemy moves; hidden reserves are not exported. Missing getters remain unknown. INFO never chooses a battle action.

Move cards retain native PP/use restrictions and use their type's color and symbol. Type effectiveness is an informational matchup preview, not a guaranteed damage calculation. Abilities, held items and changing battle effects can alter the final result; unsupported calculations show unknown.

| Preview | Symbol |
|---|---|
| 4× or stronger | Two green triangles |
| 2× | One yellow triangle |
| Regular | No indicator |
| Less than regular | Red downward triangle |
| No effect | Black X |

Buttons keep distinct colors underneath large artwork and overlaid Pokémon-font labels. Fight uses crossed swords; Run uses a sneaker; the closed Poké Ball wobbles as one object. Dynamic, Reduced and Still animation modes affect presentation separately from game speed.

## Managing games

Choose an edition on the launcher to check official game and sprite updates or uninstall its managed files. Update checks compare the official release branch/version and pinned-tree sprite catalog hashes. A matching announcement date does not prove a sprite pack is installed; cached/custom image files are not individually verified. Imported folders without revision markers and modified catalogs receive explicit qualified results. Network errors remain separate for game and sprite checks; only complete successful reports enter the edition-and-folder-specific cache. Checking never installs or changes game files.

Uninstall reviews the selected path, requires a managed-install marker and holds the installation lease. Primary saves, conflicting game-folder saves and backup trees are preserved. Conflicting copies remain under `.pfd-retained-saves` in the edition slot. A linked external folder is detached, not deleted. Removing the Android application itself follows Android's separate data-removal rules; export saves first.

Nuzlocke and other native game rules remain player choices in that game's own options where supported. Duplicate app-side challenge, storage, quest and gameplay override hooks are retired. Complete custom Dex, summary, fusion, storage and quest screens, link play and emulator save states remain outside this release.

## Build provenance and validation

The public release is compiled from the published repository sources and uses version name 0.3.9/code 22. It supersedes the earlier code-21 hotfix using the same release certificate. Current Java behavior and Ruby/assets were recovered from that delivered APK after an unpublished workspace checkpoint was lost; broken recovered control flow was restored to readable implementations and checked with the retained source tests.

Normal builds use the checksum-pinned, unchanged seven-library native runtime from public 0.3.2. Full native source and a manual CI rebuild option remain in the repository. No game files or private signing material are included. The release verification report records the exact source commit, APK hash, test totals and certificate.

Automated checks cover production-view rendering and interactions, INFO-only status changes, stale context handling, save retention, update-check failures, native rendering pixels, and pinned Kanto/Hoenn adapter transformations. They do not run a complete Infinite Fusion campaign on a physical Thor.

## Thor acceptance check

1. Install over the existing standard release; load the existing game and save.
2. Open/close the native menu repeatedly. Check the bottom display for flicker and fixed ring positions.
3. Use a Poké Ball in a wild battle and a healing item in battle. Confirm game restrictions and cancellation still work.
4. View both sides in INFO; apply status and stat changes. Verify badges appear in INFO while the command ring remains clear. Check Back from Trainer ID and opponent moves.
5. Navigate all App Options pages with touch and controller. Cancel Save & Exit once, then save successfully and confirm Return to Launcher.
6. Check each edition's update dialog online/offline. Back up saves before testing game removal/reinstall. Confirm a linked microSD installation is only detached.
