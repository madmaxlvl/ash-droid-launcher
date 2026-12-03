# PokéFusionDS 0.3.3 — Game Menu and enemy details

The owner reported that 0.3.2 worked on the Thor after the Unicode-path startup correction. This release keeps that runtime correction and adds bottom-screen functionality and presentation. New 0.3.3 hardware behavior still requires Thor testing.

## Game Menu

The former **More** tile opens **Game Menu** on the bottom screen. A persistent footer button also opens it during battles, naming and other scenes. It is a local control panel; opening it does not select a turn or open the native pause menu. The **Original Menu** action remains available separately in the overworld, with the native menus on both displays.

- **Play:** Original Menu, Pokémon, Bag, Pokédex, Trainer Card, Save Game, Game Options and Pokégear. Entries obey the actual game's unlock and scene restrictions. Actions unavailable outside the overworld stay disabled.
- **Runtime, page 1:** Speed Toggle, Boost Speed, Fill Screen, Enemy Details, Menu Motion and Tap Sound.
- **Runtime, page 2:** Touch Feedback, Volume Down, Volume Up, Mute Game Audio, Keep Game Awake and Copy Diagnostics.
- **Help:** Resume, Controller Guide, Battle INFO, Back One Menu, Home and Return to Launcher. Exiting requires an explicit bottom-screen confirmation; it does not save the game automatically.

Speed Toggle switches between normal speed and the remembered boost. Boost Speed cycles 1.5×, 2× and 3×. Existing per-game speed preferences are retained, and the original game's cutscene locks and anti-stacking speed adapter still apply. Fill Screen uses the existing stretched mode; turning it off preserves the game's aspect ratio. Speed and Fill controls are consolidated here instead of remaining separate footer shortcuts.

Volume/mute operate Android's music stream, which is also used by other media. Tap sound and haptic feedback are optional presentation preferences. Menu Motion offers Dynamic, Reduced and Still. Keep Game Awake controls the game activity's keep-screen-on flag. Copy Diagnostics reads the current report off the UI thread.

Mapped physical controls work in these local panels: D-pad moves focus, Confirm selects, Cancel closes, and L/R switch tabs. Touch selects the visible page without leaving an unrelated controller highlight on the first tab. Existing native input and key-release ownership remain in place when the panel closes.

## Enemy battle details

Opponent details remain opt-in and saved separately for Kanto and Hoenn. **INFO** now provides three pages:

- **Stats:** current HP, level, status, five battle attributes and current types.
- **Moves:** the active enemy's actual move slots, current/max PP, reported move type, base power, accuracy, category, priority and game-provided description. Tap a move for its details; Back to Moves returns to the list.
- **Ability:** actual ability name and description, held item, and an indication when the game's ability-active check returns false.

Enabling details intentionally reveals the active enemy's available moves, including unused moves. Hidden party members and future opponents are not exported. Attribute values come from the battler; move power and accuracy are reported fields, not predicted damage or final hit chances. Unavailable values remain unknown. Long text is bounded and ellipsized to fit the display.

Ruby reads these values on its existing VM thread. No Android thread enters Ruby. Extra rows remain bounded to three opponents and four moves each, and do not enter the native command list. The game continues to validate every battle action and own all gameplay data.

The Kanto and Hoenn pinned references now include the actual battle move class and the Ability/Move data classes. Their getters and descriptions are checked alongside the existing battler APIs. The old 13-field opponent row remains readable; malformed, duplicate, oversized and orphan extension rows are rejected.

## Cartoon interface

The shared launcher, button, keyboard and bottom-screen surfaces use rounded comic-style frames, thicker dark outlines, pale inner borders, bright tinted faces, press depth, gloss and restrained animated glints. Battle commands keep their distinct red, green, gold and cyan shapes. All new artwork is code-drawn; no character pictures, ROM artwork or PokéDaisy binaries are bundled.

## PokéDaisy reference and compatibility

The supplied PokéDaisy 1.6.2.2 APK was inspected for option labels and feature organization. This is not a claim that every PokéDaisy system has been implemented in the RPG Maker runtime.

| Reference feature | PokéFusionDS status |
|---|---|
| Speed toggle / speed value / Fill Screen | Implemented in Game Menu; speed follows native game locks |
| Opponent stats, moves and abilities | Implemented through actual Infinite Fusion battlers; opt-in |
| Audio, mute, click sound, vibration and motion | Implemented in Game Menu |
| Persistent navigation and controller focus | Implemented; physical Thor testing pending for 0.3.3 |
| Game menus, party, bag, save and options | Existing adapters retained and linked from Game Menu |
| Save backups / restore / diagnostics | Existing snapshots and launcher restore retained; copy report added in-game |
| Full custom boxes, Dex, summary, map, quests and fusion pages | Not implemented in full; original game interfaces remain available |
| Auto-run, instant text, EXP Share, shiny odds, encounters, level caps, reusable TMs and Nuzlocke overrides | No new app overrides in this release; native Game Options can still be opened |
| Save editor, IV/EV editing, healing/item/move injection | Not implemented |
| Rewind, instant emulator save states and Action Replay/GameShark codes | Not supported by this native RPG Maker runtime; ROM codes are not applicable |
| PokéDaisy link trades/battles and achievement integration | Not implemented |
| Display selection | Existing launcher routing retained; live screen swap not added |

## Verification and minimal Thor check

The release report records actual CI, signing, architecture, source-identity, adapter, UI and rendering results. UI captures are automated production-view renders with test data, not physical-device battle evidence.

1. Install the signed 0.3.3 APK over 0.3.2. Keep the existing folder and saves.
2. Open the renamed Game Menu tile and its Runtime tab. Check Speed Toggle, Boost Speed, Fill Screen and the second page. Confirm that Resume returns without opening a native menu.
3. Enter a battle, enable INFO and inspect Stats, Moves and Ability. Check one move's PP against the game. Confirm that viewing details does not choose an action.
4. Test mapped D-pad, Confirm, Cancel and shoulder buttons in Game Menu. Save normally before checking Return to Launcher.

Full physical-device validation, all game versions, all battles and complete PokéDaisy parity are not certified by compilation or automated fixtures.
