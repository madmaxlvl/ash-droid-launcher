# PokéFusionDS 0.4.7 — Prominent animated title arrows

Native title arrows now use larger gold double chevrons on a dark badge with a white rim. The 160 × 56 cue bounces gently and pulses between high opacity levels in the original scene update. Arrow pixels remain cached. Only the cue moves; native panel positions, command indices, original art and trainer/party data remain game-owned. The cue stays inside the reserved footer throughout its cycle. Direction still reflects available navigation, and a single-choice title shows no false overflow.

The bottom Continue page uses a wide, gold-edged dark arrow control with white-edged double chevrons. Its arrows bounce and brighten while its touch target stays fixed. Dynamic uses the full decorative motion, Reduced uses 30%, and Still or disabled Android animations stop it. Space for the larger control is reserved below circular Continue. Title controls remain graphical; no instructional text is added.

Checks cover actual native arrow pixels, contrasting background, scene-driven animation, viewport bounds, cached bitmap stability, unchanged native selection and disposal. Android checks compare rendered animation frames, fixed touch bounds, Still mode and original page/command routing. Previews use the production Android renderer with sample state, not physical gameplay captures.

Version 0.4.7 uses Android code 36 and package `com.pokefusionds.player`. It retains 0.4.6 dialogue spacing and readability. Physical AYN Thor testing remains necessary for actual dialogue, long/localized text, title navigation, both displays, saves, controls and suspend/resume.
