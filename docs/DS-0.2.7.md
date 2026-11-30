# PokéFusionDS 0.2.7 — UnrealTime recovery and real bottom-screen choices

The user reported repeated `SystemStackError` traces mentioning UnrealTime in 0.2.6, plus missing bottom-screen menu choices and unreliable/gray selection in difficulty and language prompts.

## Reproduced defect

0.2.6 prepended `PFDField026#update` to `Scene_Map` while its base script loaded. The game's later `UnrealTime.rb` aliases that method as `updateold`, then defines its own `update` which calls `updateold`. That alias captures the prepended wrapper. Its `super` resolves to UnrealTime's new method, which calls the captured wrapper again. This loops until Ruby exhausts the stack. The actual pinned game scripts reproduced the repeating trace before the correction.

The map adapter now adds a notification inside the original update method. It preserves that method's owner and the clock's alias chain. UnrealTime remains enabled and its clock rules remain authoritative. Tests execute the actual map and complete UnrealTime scripts together for both Kanto and Hoenn, including 300 consecutive frames, dialogue/battle clock ticks and paused time. This is source-loop verification, not physical gameplay verification.

The global native cursor prepend was removed. Speed uses captured concrete Ruby methods instead of a prepended `super` chain, so a later plugin can alias the frame update safely. Speed, cutscene locks and a later alias are regression checked. Native renderer, Ruby/HTTP/audio dependencies and viewport binaries are unchanged by this source correction.

## Bottom-screen menus

The generic message choice loops now publish their actual command strings and selected index. Language selection uses the game's existing `pbChooseLanguage` and original command helper. Difficulty/dialogue questions use that same helper where provided by the installed game. Touch sets the original window's index; original return values and cancel policies are preserved. Physical input remains in the original loop. The top command window is hidden only while publication succeeds; unavailable transport restores it.

The actual options window publishes names, current values, descriptions, allowable previous/next steps, and submenu buttons. Touch chooses the real row and routes a bounded left/right/open action into its existing update path. Original `prev`, `next`, `trigger` and setter callbacks perform changes, including restrictions chosen by the game. Nested menus get distinct contexts; returning to a parent retires stale commands. Values and menus are not a separate app database.

The load menu also reports its original commands and returns the selected native index. The fallback “Game Menu” button was removed; a waiting/intro screen retains Continue. Existing overworld, party, bag, naming and battle adapters remain. Full DS summary, Pokédex, Pokégear and fusion screens are still unfinished and can use their original game UI.

New small reversible patches target `011_Messages.rb`, `015_UI_Options.rb` and `013_UI_Load.rb`. Missing or changed anchors leave each optional script intact with its status recorded. Existing backups keep indexes 0–6; new indexes 7–9 are appended. 0.2.6 hooks are replaced from original backups, rather than patched again in place. Disabling DS integration restores the original scripts. Saves, game installation locations and controller/display preferences are retained.

## Validation and hardware status

Host checks cover viewport geometry, native-state validation, Ruby adapters, speed/late aliases, 20 pinned script transformations, battle scene loops, actual map/clock load order, and real message/language/options/load methods. Android checks cover menu hits, required/optional cancellation, option row indices and bounds, steady pending colors, the missing Game Menu shortcut, and upgrade/restoration from old patches. The delivery report records exact counts, APK provenance and signing results.

References remain Kanto `infinitefusion/infinitefusion-e18` at `1538db07819155fa5157543bf5ff5e5828456114` and Hoenn `infinitefusion/infinitefusion-hoenn-public` at `b2e2c3eee95e7b4f93638bed20a2fd3375a07527`. Game scripts fetched for tests and the supplied commercial/reference payloads are not packaged.

| Acceptance item | Status |
| --- | --- |
| 0.2.6 repeated UnrealTime stack errors | Failed in user report and reproduced in source test |
| Corrected map and clock integration | Automated source checks; see delivery report |
| Actual choice/settings loops and touch indices | Automated source/UI checks; see delivery report |
| 0.2.7 startup, gameplay and error-free map transitions | Requires physical AYN Thor testing |
| Difficulty/language selection and nested options on Thor | Implemented but unverified on hardware |
| Saving, audio, online features, both displays and suspend/resume | Requires physical AYN Thor testing |
| Full custom summary/dex/Pokégear/fusion pages | Not implemented |

Install the signed standard-package 0.2.7 APK over the delivered 0.2.4–0.2.6 app. Keep the current extracted microSD folder selected. Enable DS touch menus and launch again to refresh adapters; no redownload or uninstall is needed. Check language and difficulty choices, Options values/submenus, the overworld and a battle, then save and resume. If a scene fails, export current diagnostics. Disabling DS menus and relaunching restores the original scripts.
