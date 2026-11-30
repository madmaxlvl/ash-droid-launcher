# PokéFusionDS 0.2.6 — viewport, native scene bridge and battle input

0.2.5 reached the user's Thor but showed a miniature top-screen image, no usable game-backed bottom menu, and unreliable selection feedback. Those hardware observations are recorded as failed for 0.2.5. This release addresses the identified source defects and adds battle integration; it must still be checked on the Thor.

## Rendering and existing installations

Infinite Fusion calls desktop `Graphics.scale`, `resize_window` and fullscreen controls from its screen-size setting. Android keeps ownership of the actual Surface. These desktop requests no longer resize Android's logical window; `Graphics.resize_screen` still changes the game's internal resolution. The renderer reads the current EGL draw-surface dimensions, calculates a centered aspect-fit rectangle, and offers a live stretch option. SDL's Surface now uses the activity's display context. Window-size and game-resolution changes are logged separately.

The package stays `com.pokefusionds.player`; version code is 8. No game, save or installation paths are migrated. The existing extracted microSD folder is used directly. Scripts are small reversible changes, with original UTF-8 bytes (including BOM/CRLF) backed up. Optional keyboard, party, bag, battle and speed adapter failures no longer disable the whole overworld interface. Missing/unsupported script details appear in diagnostics and the waiting screen. The shipped game archive, ROMs, artwork, music and saves are not bundled or replaced.

## Native state transport

Ruby publishes structured, bounded, base64 messages through JNI on the Ruby VM thread. Android stores a bounded command queue. Only the game thread polls it; Android does not enter Ruby or its GVL. Session and scene contexts reject delayed commands. State updates are posted to Android's main looper and coalesced to the newest state. Live bridge traffic no longer writes heartbeat/state/command files to the microSD card. A small file fallback exists only for isolated host adapter checks.

The Java class reference is registered from Java and retained globally, avoiding class-loader lookup from an attached game thread. JNI errors return an unavailable result so native game UI can remain usable. The original runtime, RGSS, HTTP, audio and save behavior are retained; mkxp-z is extended rather than replaced. The existing GPL runtime licensing applies and full changed source remains in this repository.

## Menus and keyboard

Overworld shortcuts report actual unlock conditions and open the game's own pause actions. Party/bag selections continue through their original game methods. Pending actions no longer gray every button, and the active native cursor stays solid while the DS bridge is live. Pointer, hover and controller selection continue to share one active highlight.

The naming keyboard has a Black/White-inspired text bar, QWERTY keys, uppercase/lowercase, numbers, symbols and extra character pages. Characters and length limits come from the game's naming scene. Delete, space, OK and cancellation (when a zero-length result is allowed by the game) return to its actual entry helper. Controller navigation remains available. The layout is original Canvas artwork; commercial DS assets are not redistributed.

## Battle and speed controls

The bottom screen follows the original command, fight and target input loops. Commands, move PP/type, eligible moves and target names come from the live battle scene. The game's existing callbacks still register moves, items, switches and targets, including rejections and turn restrictions. Concurrent physical/touch commands resolve to one choice. Mega/shift controls appear only when the scene permits them. Battle party/bag use the existing party/bag adapters. Other battle scenes keep their native interface if their anchors do not match.

The persistent bottom toolbar offers 1x, 1.5x, 2x and 3x, plus fit/stretch. Speed uses Infinite Fusion's existing render-skip entry point, respects `$CanToggle` cutscene locks and avoids multiplying its original fast-forward wrapper. OpenAL pitch/sample rate are untouched. Available throughput is device dependent. Speed controls stay unavailable when their game adapter is unsupported or DS integration is disabled. Display settings remain available independently in the launcher.

## Verification and references

Host checks cover native viewport geometry, message validation, exact adapter restore, game speed ratios and locks, and patched Kanto/Hoenn battle input loops. Android/Robolectric checks cover touch routing, queued command freshness, limits and layout captures. CI downloads the seven required scripts from each pinned official game revision for transformations, syntax checks and execution of their actual battle input loops with bounded engine/rendering fixtures. These are not gameplay tests or screenshots.

Game references: `infinitefusion/infinitefusion-e18` at `1538db07819155fa5157543bf5ff5e5828456114` (Kanto 6.6.0); `infinitefusion/infinitefusion-hoenn-public` at `b2e2c3eee95e7b4f93638bed20a2fd3375a07527`.

The user-provided PokéDaisy 1.6.2.2 APK was inspected for persistent navigation and speed/display settings. The supplied White archive was inspected as an NDS reference (header POKEMON W / IRAO); neither its game payload nor PokéDaisy code or binaries is included. The keyboard is inspired by the DS layout, not an emulation of the supplied ROM.

## Thor acceptance checklist

| Check | Status |
| --- | --- |
| 0.2.5 fills the top display / live bottom menu / clear selection | Failed in user report |
| 0.2.6 APK architecture, signing and build | See release verification report |
| Native viewport geometry and script transforms | Automated checks; see CI/report |
| Game command/move/target routing and invalid choices | Automated source-loop checks; see CI/report |
| MicroSD direct use and save paths retained | Implementation retained; physical verification required |
| 0.2.6 full intro and gameplay viewport on Thor | Requires physical AYN Thor testing |
| Live overworld, party, bag, keyboard and battle menus | Implemented; requires physical AYN Thor testing |
| Both Kanto and Hoenn startup, saving, audio, online sprites | Requires physical AYN Thor testing |
| Physical controls, touch/focus, display opening and suspend/resume | Requires physical AYN Thor testing |
| Custom fusion/unfusion, summary, Pokédex and Pokégear pages | Not implemented; native game screens remain |

Install the signed 0.2.6 update over the delivered 0.2.4/0.2.5 APK, keep the existing folder, enable DS touch menus, and start the game again so adapters are refreshed. Check intro scaling, the overworld Bag/Options buttons, a naming prompt and a wild battle. Test speed and fit, then save, suspend and resume. If the bridge is unavailable, export the current diagnostics: it records adapter outcomes, EGL/game/output dimensions and scene-link transitions. Disable DS touch menus and relaunch to restore original scripts; do not delete or redownload the installation.
