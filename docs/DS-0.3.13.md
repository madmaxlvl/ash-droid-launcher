# PokéFusionDS 0.3.13

The infinity ribbon has been replaced by a fixed three-by-three main menu. Pokémon stays in the center. The battle menu uses five isolated cards: Fight in the center, Info above, Run below, Bag left and Pokémon right. The background uses subtle Poké Ball motifs without an infinity pattern.

## Layout and navigation

Every illustrated card has separate artwork and label rectangles. Animated artwork is clipped to its image area, labels are clipped to their own area, and neighboring buttons have disjoint touch regions. Pokémon display lettering is fitted using actual glyph bounds, outline and line spacing. Paragraphs, names, keyboard characters and game data use readable body type.

The former branded top banner, edition caption and top Back/Home controls have been removed from all touchscreen pages. Party, Bag, Trainer ID, Game Options, naming, Pokédex, Quest Log, battle INFO, choices and App Options reclaim that space. Content labels such as a bag pocket or name prompt remain. Touch targets and controller focus use the same vertical offset as the rendered content.

One footer provides Back, Home (or battle Info), and App Options where appropriate. Old page-level Back duplicates have been removed. Keyboard and save/exit confirmation screens keep their own native confirmation/cancel controls. Forced game prompts keep cancellation unavailable. App Options cards place smaller illustrations beside their words instead of under them. The launcher and other app surfaces retain the same paper, blue/red and dark-ink palette.

## Native game text windows

The earlier font-metric repair did not fix background contrast. This update gives standard native text, command and number windows an opaque cream body using a per-window copy of their selected windowskin. The original cached skin is never edited. Its dimensions, border, cursor and pause graphics remain intact. XP, VX, Essentials 80/96-by-48, 80-by-80 and centered-body layouts are supported. The VX patterned body overlay is cleared on the copy, while its trim and color palette remain available.

Native default text colors, formatted color tags and explicit text-window base-color setters are checked against the visible body. Low-contrast colors are adjusted toward a readable dark or light value while keeping their hue where possible. Normal default and formatted text target a contrast ratio of at least 4.5:1. The previous font metric repair remains in place; game text continues to use the game's body fonts.

The native window constructors, input loops and update method owners are preserved. Small uniquely matched source insertions call the helpers; no Window/SpriteWindow update wrapper or global Bitmap drawing override is installed. Window-owned copies are released when the skin changes or the window is disposed. Explicitly frameless windows and non-text artwork are left to the game. Unsupported script anchors retain the original behavior and report the limitation.

The installer uses its existing original-script backups and stable backup indices. Disabling DS integration restores the original scripts byte for byte. Game saves and font originals are not rewritten by the contrast adapter.

## Retained behavior

Quest Log still opens the real Notebook/Devon Scope book when owned; Return to Title and its save reminder remain in App Options. Native Pokédex scrolling, entry controls and restrictions remain integrated. Keyboard character tables, tabs, native cursor and one Space key remain synchronized. Status and stat stages stay inside battle INFO. Move cards retain their type colors and symbols.

Version 0.3.13 uses Android code 26 and package `com.pokefusionds.player`. The persistent release signer and seven checksum-pinned ARM64 libraries are unchanged. Install over the existing signed app.

## Verification limits

Automated checks exercise the actual pinned Kanto and Hoenn color/window methods against separately downloaded original skin pixels, including ordinary and formatted colors, speech-bubble flags, explicit setters, repeated skin changes, native method ownership, disposal and untouched originals. Android rendering checks cover disjoint cards, clipping during animation, native action routing, keyboard and footer navigation, reversible installation and existing gameplay adapters.

The screenshots are production Android Canvas renders with test game-state fixtures. They are not Thor hardware captures. Confirm the update on Thor with both displays, ordinary dialogue, colored dialogue, choices, battle messages, keyboard entry, Bag/Party/INFO and save cancellation/success. Custom sprite-drawn game screens and intentional frameless text remain game-owned.
