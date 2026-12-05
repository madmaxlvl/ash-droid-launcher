# PokéFusionDS 0.3.12

This update brings the other app-owned menus into the approved Kanto infinity theme, replaces the main menu's Return to Title slot with the real Quest Log, and adds native Pokédex browsing from the bottom screen.

## Visuals and keyboard

The launcher, App Options, native Game Menu list, party, bag, trainer card, battle INFO, move cards, choices, settings and naming keyboard share warm opaque paper surfaces, dark readable body text, blue/red accents and the patterned Kanto background. The system dialog theme is light. Pokémon Solid/Hollow remain the label faces; character keys and paragraphs use a clear body font. The infinity loops retain their balanced four-per-side arrangement.

The menus use a detailed transparent illustrated atlas with the red electronic Pokédex, blue backpack, trainer card, Save disk, settings gear, menu grid, crossed tools, Quest Log book, closed Poké Ball, crossed swords, right-facing sneaker and INFO book. Motion remains configurable. Labels are a separate foreground pass.

Native keyboard table padding is no longer painted as dozens of blank buttons. A single labeled Space button submits a real space slot from the current native table. Letters, punctuation, accents, native tabs, cursor, name limits and controller behavior are preserved. Native cursor positions on equivalent space padding highlight the Space key. No independent character ordering or replacement alphabet is introduced.

## In-game text

The pinned game's Power Green, Power Clear, Power Green Small and Power Green Narrow fonts contain positive descent values in both `hhea` and `OS/2`, which can clip native text. Before the engine discovers fonts, `GameFontRepair` creates renamed copies with valid ascent/descent and line gap values, rebuilds the name table and checksums, and writes case-correct `fontSub` mappings. Original font files, outlines and glyph widths remain unchanged. Existing explicit custom font substitutions are respected. The same conditional repair covers other Power-family fonts if they contain the malformed metrics; already valid fonts are left alone.

This repairs a confirmed source-font fault; physical Thor rendering still requires confirmation. Native dialogue and window artwork remain owned by the game, and the Pokémon logo font is not applied to game dialogue.

## Quest Log

Quest Log replaces Return to Title on the main infinity loop. It is enabled only when the compatible native Quest Log exists and the player owns its Notebook or Devon Scope item. The shortcut opens the same `pbQuestlog` interface used by the real book; its bottom-screen pages show native categories, native filtered lists, completion status and game-provided descriptions/locations. Touch paging, swipes and entry selection update the original quest scene. Reading the book cannot complete or create quests. Physical controls remain in the game's loop. The shortcut selects the native list view; the original Hoenn map switch remains available through the original controls.

Return to Title and its existing save reminder remain in App Options. Return to Launcher stays a separate action.

## Pokédex

The native Pokédex list publishes its actual selected index, page rows, species names/numbers, seen/caught states and count. The bottom screen supports row selection, Previous/Next paging, vertical swipes and Back. Selecting a row opens the same native entry. Entry controls use the native previous/next, page and read-more/sprite-selection branches. Game seen/owned restrictions remain in force. Native search and sorting continue through their original game interfaces and controls.

These are guarded adapters for the pinned Kanto/Hoenn script layouts. Unsupported optional scripts keep their original game behavior and report the adapter limitation. Installation is reversible using the existing original-script backups. No new save format or parallel Pokédex/quest database is introduced.

## Validation and device checks

Version 0.3.12, Android code 25, package `com.pokefusionds.player`. The persistent release signer and checksum-pinned ARM64 native runtime are unchanged, allowing an in-place update.

Automated checks cover keyboard padding/Space routing, matching native tabs and cursor, opaque readable surfaces, shared menu layouts, live Pokédex/Quest packets, row indices, swipe scene cancellation, font metrics/family names/checksums/original preservation/custom substitutions, and the existing battle, keyboard, save and installation regressions. The actual pinned game loops are exercised for both Kanto and Hoenn: Pokédex scrolling/entry navigation and Quest Log filtering/scroll/detail actions, plus item ownership and queued-action revalidation.

On Thor, confirm both displays, native dialogue including descenders and accented letters, keyboard tabs and Space, all main-menu icons, bag/party/INFO/body-text contrast, Quest Log item gating and descriptions, Pokédex scrolling and entry changes. Confirm saves and game launching on both editions. Automated rendering is not a physical-device test.
