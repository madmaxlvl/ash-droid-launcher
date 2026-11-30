# PokéFusionDS 0.2.8 — two usable menus and a stable companion display

The bottom display supplements the original game display. It does not erase top-screen menus or replace the game with a separate UI simulation. The game remains authoritative for choices, inventory, party, battle eligibility, naming and saves.

## Behavior changes

Walking previously alternated the bridge between `field` and `idle` as `moving?` changed. The bridge now retains one overworld context and grid. A valid tap waits for a stationary frame; dialogue/events, battles and changing restrictions cancel it. Physical controls still use the native game loop.

The pause, message/load-choice, Options and battle adapters no longer hide their original windows. Party/bag contextual commands create a native game command window as well as bottom choices. Naming injects one guarded handler into the existing entry loop, preserving its original top sprites, cursor, tab changes, editing and physical confirmation. Touch uses the same helper. The bottom keyboard defaults to **PAD: TOP**; switch to **PAD: TOUCH** to navigate the bottom keyboard with the controller.

During a game-frame stall, the bottom display retains its last snapshot and shows **GAME LOADING**. Queued commands are discarded and new scene actions are rejected until a fresh heartbeat returns. Android redraws are coalesced to the latest state; there is no clearing/fading of the entire menu on each snapshot.

Original navy/pearl/teal artwork, layered panels, edition cards, geometric console backgrounds and short touch/scene accents refresh the launcher and bottom controls. Animations run for bounded intervals after interaction or scene changes, not continuously in the background. Game icons/sprites still come from the selected installation when available.

## Loading work

A complete filename scan can be expensive on large Infinite Fusion installations. The native runtime can now reuse a versioned filename metadata index stored under the application's private cache. The key includes the game working directory and mounted source order; source/archive and directory timestamps are checked before reuse. Changed directory timestamps use a stable filename check, so atomic app-config replacement alone does not force a full rebuild. Invalid, changed, missing or corrupt snapshots fall back to a live rebuild. Explicit runtime cache reloads rebuild it. Files are written atomically and contain names/metadata, not executable scripts or save data.

Resource lookup now searches the sorted filename range and stops when a decoder accepts a file instead of walking the entire directory vector. Cached misses/stale entries fall back to live, case-insensitive enumeration, so resources downloaded after startup can still load.

This is resource indexing, not pre-running gameplay. The first launch after an APK/game/resource change may still scan the installation. There is no promise that every screen will load instantly: actual image decoding, game scripts and removable-media performance still affect loading. Thor before/after measurements remain outstanding. Diagnostics record `PFD028: path index restored/rebuilt in … ms` alongside the existing startup stages.

## Installation and data safety

Version `0.2.8`, code `10`, package `com.pokefusionds.player`. Published APKs retain the standard 0.2.4–0.2.7 recovery signing certificate. Install over that app; keep the existing extracted microSD folder selected. No game/save relocation or download is required. Original script backups retain their previous indices and exact bytes. Disabling DS menus and relaunching restores them. The filename cache lives outside the game and save folders and may be discarded by Android.

The original 0.2.3 APK has a different certificate; its migration limitations remain documented in the recovery notes. Do not uninstall it solely to install this release.

## Verification checklist

| Check | Status |
|---|---|
| Full ARM64 native/Android build, APK structure/signature/update certificate | See delivered build report; not evidence of gameplay |
| 300 alternating movement frames retain field mode/context | Verified in production bridge with authoritative-state fixtures |
| Deferred movement tap executes once; events/battle/restrictions cancel stale actions | Verified in bridge regression |
| Actual Kanto/Hoenn map + UnrealTime scripts, 300 frames each | Verified with bounded engine fixtures |
| Actual message/language/difficulty/Options/load loops | Verified with bounded engine fixtures; top windows retained |
| Actual original naming loops accept touch and physical input without hiding sprites | Verified with bounded engine fixtures |
| Actual battle command/move/target loops and eligibility | Verified with bounded engine fixtures; top windows retained |
| Android stale-scene taps, loading retention, redraw coalescing and queue invalidation | See delivered Android test report |
| Responsive layouts, one hover/selection highlight and bottom keyboard limits | See delivered interaction tests and rendered captures |
| Filename snapshot corruption/truncation/path bounds/Unicode and indexed decoder fallback | Verified in native host regression |
| Save-file preservation and reversible upgrade/restore | See delivered host/Android test report |
| APK installation/startup and selected microSD folder on Thor | Requires physical AYN Thor testing |
| Visible top and bottom menus during real gameplay; no walking flicker | Requires physical AYN Thor testing |
| Real language/difficulty pointer colors and correct controller selection | Requires physical AYN Thor testing |
| Cold/warm load time and new online sprite loading | Requires physical AYN Thor testing |
| Kanto/Hoenn title, new game, save/load, overworld/NPCs, battles, fusion and audio | Requires physical AYN Thor testing |
| Both displays, launch from either display, suspend/resume and controller coexistence | Requires physical AYN Thor testing |
| HTTPLite/TLS and online sprite requests | Implemented in previous runtime recovery; device network test outstanding |
| Custom summary/Pokédex/Pokégear/fusion pages | Not implemented; original game screens retained |
| Download pause/resume, full relocation/repair suite | Not implemented in full |

## Short Thor test

Install the published APK over the current standard app, keep the existing game folder and enable DS menus. Walk several steps, then tap Bag while moving. Open Options/language/difficulty and confirm the original top menu stays visible while bottom selections agree. Test a name with the controller and touch, enter a battle, save, close and launch again. Compare first and second load times; export current diagnostics if loading or selection problems persist.
