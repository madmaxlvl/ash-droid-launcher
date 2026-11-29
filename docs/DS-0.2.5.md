# PokéFusionDS 0.2.5 — DS touch menu candidate

This update builds on the user's confirmation that 0.2.4 reached gameplay using an existing Infinite Fusion installation. That confirmation does not verify every game system. The 0.2.5 Android changes and adapters have automated checks; they still require AYN Thor gameplay testing.

## Changes

- Original silver, blue and red DS-style touch surfaces, pixel typography, stable selection frames, game icons where present, and original fallback icons. No commercial Pokémon artwork is distributed.
- Launcher game cards, responsive library/settings layout and explicit display selection. The launcher can remain on whichever display opened it. Gameplay requests the largest usable display by default; the touch presentation uses the other display. No display ID or resolution is hardcoded.
- Persistent bottom-screen view. Hover/press/selection share one highlight; gestures execute on release, cancel on scene/data changes or dragging away, and ignore duplicate release events.
- Actual game pause commands and unlock flags, party slots/HP/status/held-item indicators, eligible bag contents and pocket changes, contextual choices, and game naming limits/characters.
- Controller input stays in the game for party, bag and pause menus. Naming input uses the touch keyboard's controller navigation. The secondary presentation stays non-focusable.
- Context/session validation, short command debounce and bounded bridge messages. File I/O and icon decoding run off the UI thread; content changes update the view and a heartbeat detects stale game state.
- Script adapters remain reversible and idempotent. Unsupported core anchors retain original scripts; unsupported optional party/bag revisions retain their native UI. No save/storage paths, installed game payloads or existing controller mappings are migrated by this update.

## Source organization

| Component | Location |
| --- | --- |
| Display selection and launch | `launcher/DisplayPolicy.java`, `launcher/DisplayRouter.java` |
| Android game snapshot validation | `org/libsdl/app/DsMenuState.java` |
| Touch surface and drawing | `org/libsdl/app/DsMenuView.java` |
| Asynchronous bridge and icon cache | `org/libsdl/app/FusionSceneSurface.java` |
| Adapter installation/backup | `launcher/FusionSceneBridge.java`, `launcher/GameScriptHooks.java` |
| Field/pause bridge | `app/src/main/assets/pfd_bridge.rb` |
| Naming, party and bag adapters | `app/src/main/assets/adapters/` |
| Original UI typography | `app/src/main/assets/fonts/`; Pixelify Sans under OFL 1.1 |
| Host tests | `ci/test-ds.sh`, `ci/tests/` |
| Android UI/adapter tests | `app/src/test/java/org/libsdl/app/` |

Java paths above are relative to `app/src/main/java/io/github/afsenovilla/ashdroid/` unless an `org/libsdl/app/` path is shown; those are relative to `app/src/main/java/`.

The bridge uses no screenshots, OCR, eval, fake inventory or fake party database. Touch commands return indices through the original scene's selection methods. The game's existing callers still validate item use, Pokémon actions and game progression. Fusion, battle, Pokédex and summary rules remain owned by the game.

## Compatibility references and verification

Every script anchor was applied successfully to the following publicly accessible reference revisions, followed by Ruby syntax checking of all ten resulting scripts:

- Kanto: `infinitefusion/infinitefusion-e18` at `1538db07819155fa5157543bf5ff5e5828456114`.
- Hoenn: `infinitefusion/infinitefusion-hoenn-public` at `b2e2c3eee95e7b4f93638bed20a2fd3375a07527`.

Reference game scripts are downloaded separately for checks and are not committed or redistributed. Matching anchors prove transformation compatibility, not successful gameplay. Other revisions can fall back to the original UI.

Automated checks: 27 bridge/display assertions, 21 Ruby behavior assertions, 10 pinned script transformations and syntax checks, 14 existing save-file assertions, and 10 Android/Robolectric tests. Android tests cover touch deduplication, locked actions, gesture cancellation, same-context pocket changes, index routing, keyboard constraints, both screen shapes, repeatable adapter installation, exact original-script restoration and unsupported-revision fallback. Rendered captures use explicit fixture labels; they are not live gameplay screenshots.

## Build and signing

Version name `0.2.5`, version code `7`, package `com.pokefusionds.player`. Updates must retain the published 0.2.4 recovery certificate SHA-256 `bc4681264cd35981409b997f359d9d7703872972535e32ba8f9b72739778be50`.

The local candidate builds Android source with the exact seven ARM64 native libraries from the verified 0.2.4 APK using `PFD_PREBUILT_RUNTIME_DIR`. This is an optional build input; the normal GitHub Actions workflow still compiles all native dependencies and mkxp-z from source. The delivery report must state which build produced its APK. Native-library equality, APK structure, version, architecture and signature are checked separately from gameplay.

The original 0.2.3 certificate remains unavailable. Do not uninstall the working 0.2.4 application to install this update. A signing mismatch must be resolved before installation; uninstalling risks private data.

## Acceptance checklist

| Check | Status / evidence |
| --- | --- |
| Android source compiles; APK packages | Verified in local build; see delivery report |
| ARM64-only ELF libraries and APK signature | Verified by delivery checks |
| Same signing certificate as published 0.2.4 | Verified by delivery checks |
| User's existing-folder 0.2.4 game startup | Verified by user report: reached gameplay |
| 0.2.5 APK installation and game launch | Requires physical AYN Thor testing |
| Kanto title/new game/save loading/overworld/NPCs | Requires physical AYN Thor testing |
| Hoenn startup and gameplay | Requires physical AYN Thor testing |
| Existing installation paths and save files retained | Implemented but unverified on device; storage code retained; host save tests pass |
| Existing-folder, ZIP and microSD import | Implemented but unverified in 0.2.5 on device |
| Download progress, speed and ETA | Implemented but unverified in 0.2.5 on device |
| Launcher layout at compact and wide dimensions | Verified by rendered Android tests |
| Opening full launcher from either display | Implemented but unverified; requires Thor testing |
| Actual game on chosen display and touch menu on other display | Implemented but unverified; requires Thor testing |
| Single-screen fallback, orientation, display removal | Implemented but unverified on hardware |
| Touch hover/press and duplicate/cancel gesture rules | Verified in Android tests; physical feel requires Thor testing |
| Physical controller and touch coexistence/focus | Implemented but unverified; requires Thor testing |
| Game-backed field/pause/party/bag/context choices/naming | Implemented but unverified in running games; host/Android adapter tests pass |
| Exact script restore, no duplicate patches, unsupported fallback | Verified on Android fixture files |
| Game saving/loading and save backup/restore in runtime | Requires physical AYN Thor testing |
| Music, effects, HTTPLite and sprite downloads | Existing runtime retained; requires game testing |
| Suspend/resume and secondary-screen focus | Requires physical AYN Thor testing |
| Fully custom bottom-screen Pokémon summaries/Pokédex/Trainer Card | Not implemented; opens the game's original screens |
| Custom battle/move/target selection | Not implemented; game's original battle interface retained |
| Custom fusion/unfusion preview/commands | Not implemented; game's original fusion interface retained |
| Custom Pokégear modules/registered-item UI | Not implemented; original available game menu remains accessible |
| Every master-workscope phase complete | Not implemented |

## Minimal Thor test

1. Close the game and install the signed APK over 0.2.4. Keep the existing installation; no new game download is needed. Use the existing save export option before gameplay testing.
2. Open the app once from each Thor display. Confirm the full launcher is usable. In **Screen arrangement**, leave automatic selection or choose the intended game display.
3. Enable **DS touch menus**, launch the existing Kanto folder and enter the overworld. Tap **Pokémon**, **Bag**, **Trainer**, **Save** and **More** as available. Gray features should correspond to features still locked by the game.
4. Try a party selection, a bag pocket change and a naming prompt. Compare touch selection with the controller, save, suspend and resume. Repeat with Hoenn if installed.
5. If a scene misbehaves, close the game, disable DS touch menus and launch again. Original scripts are restored during launch preparation. Export diagnostics and describe the scene/action; do not reinstall the game or delete saves.

## Known limits

The bridge uses small state files on the installation filesystem (150 ms Android scan; 600 ms heartbeat), so removable storage latency may affect responsiveness. It is event-oriented on content changes, with bounded polling as transport; it is not a native JNI event bridge yet. Animated/multi-frame icons currently use their first frame. Party multiselect and native bag sorting retain original UI behavior. Custom battle/fusion/Pokédex/summary pages and full extended-character keyboard pages are later work. A native game's disabled item rules are never overridden to make a button look enabled.

GitHub source publication and a new full-native Actions run must be reported separately if authentication prevents them. A local signed candidate must not be described as a published or hardware-verified release.
