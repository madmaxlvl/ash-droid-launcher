# PokéFusionDS 0.3.15

The circular layout from 0.3.14 gains brighter enamel shading, cream label bands, inset edge highlights and a layered red/cream Poké Ball rim. Pokémon remains in the main menu center with eight fixed curved options. Battle keeps Fight centered, Info above, Run below, Bag left and Pokémon right. Quest Log remains in the main menu; statuses and stat stages remain in Info.

## Motion and interaction

Three colored lights travel around the outer rim, with counter-moving highlights in the gap around the center button. An opening light sweep plays for 600 ms. Selection highlights ease in and out over 180 ms, pressed artwork compresses, and a touch creates a 300 ms ripple clipped to that button's image area. None of these effects changes hit regions, game input timing or label positions.

The illustrated closed Poké Ball wobbles twice and rests. Crossing swords have a short impact accent, the sneaker takes two hops with speed strokes, and the bag sways without opening. Pokédex, save, trainer, book and settings illustrations have distinct glints, bobs or tilts. A staggered low-opacity shine passes through image areas. All animated artwork and glints remain clipped away from labels and neighboring curved segments.

App Options' Menu Animation setting retains Dynamic, Reduced and Still. Reduced scales motion and decorative opacity to 30 percent and keeps the existing lower refresh rate; Still removes timed decoration and transforms while retaining static focus/press feedback. The Android animator setting is respected. The existing scheduler only runs on an attached, shown view in a visible window. Geometry and face gradients are cached. No particle bitmap sequence, video or extra image atlas is needed at runtime.

## Retained behavior

No game adapter, font, image asset, native library, save format or command mapping changes in this release. The header-free secondary pages, native text contrast/lifetime repairs, synchronized native keyboard, real item-gated Quest Log and Pokédex touch scrolling are retained. The game's own options remain the source of gameplay rules.

Version 0.3.15 uses Android version code 28, package `com.pokefusionds.player` and the persistent release signer for an in-place update.

## Verification

Android tests verify bounded transforms, proportional reduced motion, quiet animation rests, ripple clipping, stationary label pixels, stable touch targets through motion/hover/press/cancel and existing command/navigation regressions. Animated previews use production Android Canvas code with test game state at a 1240 × 1080 Thor layout size. They are not physical device recordings.

Automated checks do not establish physical Thor performance. On the device, check motion smoothness, touch/controller feedback, Dynamic/Reduced/Still, hiding/resuming the app, Info/Back and text contrast on both displays.
