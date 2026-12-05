# PokéFusionDS 0.3.14

The main and battle menus are circular again. This is a layout update on top of 0.3.13; its native text contrast, window lifetime, keyboard, Quest Log, Pokédex and header-free secondary pages are retained.

## Circular menus

Pokémon is the main menu's center button, surrounded by eight curved segments: Pokédex, Bag, App Options, Game Menu, Trainer ID, Save, Game Options and Quest Log. The slots have fixed positions even when an action is unavailable. Game Menu sits between App Options and Game Options along the lower-left arc. Quest Log still opens the real book when owned, and Return to Title remains in App Options.

Battle has Fight in the center, Info above, Run below, Bag left and Pokémon right. Status conditions and stat stages remain inside Info.

The ring uses actual curved paths for drawing and hit testing. Each segment has an inscribed content area, with separate image and label rectangles. Animated artwork and labels are clipped to both their content area and the curved path. Pokémon lettering retains the actual-glyph fitting introduced in 0.3.13. Labels stay horizontal and can wrap within their segment. A red/cream rim and the existing Kanto palette preserve the Poké Ball theme without the infinity ribbon.

The layout adapts to the display's available size and keeps a round outer silhouette. The center button is separated from the ring so their touch regions cannot overlap. Physical direction navigation continues to use the same visible button centers as touch.

## Retained fixes

The old branded top banner stays removed on secondary touchscreen pages. Their shared footer navigation and native cancellation restrictions are unchanged. The bottom keyboard keeps one Space key and the native character grid/cursor. Native game text windows retain opaque cream bodies, contrast-safe colors, original borders/cursors/fonts and correct disposal of window-owned skins. No game script adapter, save format, original game asset or native runtime is changed by this release.

Version 0.3.14 uses Android version code 27 and package `com.pokefusionds.player`, with the existing persistent signer for an in-place update.

## Verification

Android checks cover curved-path containment, disjoint touch regions, animation clipping, the five battle command positions, native action indices, controller/touch behavior and the existing screen/adapter regressions. Actual Canvas renders are captured at Thor and fallback sizes. APK verification checks version, signer, alignment, source identity and unchanged native libraries/adapters.

Automated verification is not physical Thor testing. Confirm the circular menus with touch/controller, all fixed slots, Info/Back and the retained game text contrast on the device. Preview images use production Android Canvas rendering with test game state.
