# PokéFusionDS 0.3.0 — dynamic touch controls

This release implements the supplied battle-control design as native interactive UI: large red Fight, green Pokémon, gold Bag and cyan Run panels with curved sides, layered borders, original vector crests, stable hit targets and animated selection traces. The field grid, party, bag, choices, options, keyboard, launcher and settings use the same code-drawn visual system. No generated character, environment or button images are packaged. Original game scenes and menus remain visible on the game display.

## Motion

Launcher settings → Menu motion offers Dynamic, Reduced and Still. These preferences change only Android presentation; existing 1×/1.5×/2×/3× game-speed controls remain separate. Dynamic background accents and active outlines update at up to 30 frames per second; Reduced uses gentler movement at a lower rate. Short press and transition effects remain bounded. Animation stops when its surface is hidden or detached and honors Android’s animation setting. The layout and hit targets do not drift with the artwork.

## Opponent information

Battle → INFO → Enable details, or launcher settings → Opponent details. It defaults off and is stored separately for Kanto and Hoenn. Toggle it off at any time. The panel supports switching among up to three active, non-fainted opponents in the current battle.

The Ruby adapter reads actual battlers on the existing VM thread using `opposes?`, `hp`, `totalhp`, `level`, `status`, `attack`, `defense`, `spatk`, `spdef`, `speed`, `pbTypes` and `abilityName`. These APIs were inspected in the pinned official Kanto (`1538db07819155fa5157543bf5ff5e5828456114`) and Hoenn (`b2e2c3eee95e7b4f93638bed20a2fd3375a07527`) source snapshots. Only active opponents are exported; hidden party, future opponents, IVs and EVs are not read. Unavailable attributes display as unknown. Displayed stats are the battler’s attributes before the engine’s stage/move/damage calculations; the app does not predict damage or invent values.

The toggle is an informational bridge command. It cannot select a move, spend a turn, bypass an item restriction or mutate a battler. When disabled, the adapter exports no opponent-stat rows. Information currently appears during command, move and target selection; unsupported versions retain normal gameplay. The panel is not a replacement battle simulation.

## Back and Home

The header arrow returns one level. Home follows the game’s own cancel actions through nested menus to the overworld grid or battle commands. It sends at most one cancellation per current game context, stops on forced prompts, times out if scenes do not advance, and stops if physical input resumes. It cannot interrupt an active turn or bypass a mandatory selection. Home closes a local information panel as well. These controls do not return to the game title or discard the running save.

## Update safety

Version 0.3.0, code 12, package `com.pokefusionds.player`. Published APKs use the same persistent recovery certificate as standard 0.2.4–0.2.9. Install over the existing app, keep the linked microSD folder and launch it directly. No game redownload, uninstall or save migration is needed. Original script backup indices are unchanged; the installer restores originals before applying the current hooks, so updates do not stack aliases. Disabling DS touch menus restores those originals. Native renderer fixes, startup pixel checks and path caching from 0.2.9 remain included.

## Acceptance scope

| Check | Status |
|---|---|
| Battle button touch coordinates preserve all four native command indices | Verified in Android interaction tests |
| Header information, next-opponent and toggle actions do not choose a turn | Verified in Android/Ruby adapter tests |
| Opponent details default off, stay separate per game and reflect changed battler values | Verified in bounded Android/Ruby fixtures |
| Information metadata cannot become a battle command | Verified in protocol checks |
| Back/Home respect forced prompts; Home unwinds once per context and stops at the root | Verified in Android bridge tests |
| Motion changes pixels without changing hit targets or sending game commands | Verified in Android drawing tests |
| Still mode and hidden/detached views stop ambient updates | Verified in Android lifecycle tests |
| Reversible upgrade from 0.2.7 and 0.2.8/0.2.9 preserves original bytes and fixture saves | Verified in installer tests |
| Original Kanto/Hoenn battle, naming, options, message, map and UnrealTime loops | Verified with pinned source and bounded fixtures; not full gameplay |
| ARM64 compilation, APK signature, update certificate and packaged payload | See delivered build report |
| Actual device animation smoothness, input focus and both displays | Requires physical AYN Thor testing |
| Actual opponent stats, move/target menus, battle bag and switching on Thor | Requires physical AYN Thor testing |
| Previous top-screen language/difficulty/party visual defects | 0.2.9 recovery included; requires physical AYN Thor testing |
| Real game install, title, saves, full battles/fusion, audio, HTTP, downloads, suspend/resume | Requires physical AYN Thor testing |
| Complete custom summary, Fusion Dex, fusion/unfusion and Pokégear pages | Not implemented; original game interfaces retained |

Layout captures and the short motion preview are rendered by the actual Android UI with labeled fixture data; they are not captures of gameplay on Thor. Native 0.2.9 pixel regressions also run in CI. Passing these tests does not certify 100% compatibility.

## Minimal Thor check

1. Install the signed 0.3.0 APK over the existing app. Keep your selected extracted game folder and save.
2. At normal 1× speed, test Pokémon, Bag and Options on the bottom screen; use Back, then Home from a nested menu. Confirm the original top menus remain visible.
3. Enter a battle. Tap each available command and return; open INFO, enable opponent details, switch opponents if applicable and turn details off. Check that opening INFO never chooses a turn.
4. Compare Dynamic, Reduced and Still motion; suspend and resume once. If a game or display issue persists, export the current diagnostic report and capture the affected screen.
