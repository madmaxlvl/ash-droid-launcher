# PokéFusionDS 0.4.6 — Dialogue spacing and title arrows

Character dialogue uses the original game's padding and two-line window height again. A role marker is set by the actual message factory before positioning; instant text can change typing speed without changing spacing. Readable paper colors, transparent shadows and lighter original fonts remain. Status, help and command windows retain the measured menu margins introduced in 0.4.5. Dialogue is not resized to the length of a short sentence.

The native title screen uses graphical arrows instead of instructional text. Continue shows a down arrow when secondary commands exist. Options show an up arrow, plus a down arrow when choices remain below the viewport. Single-choice screens show no false overflow. Arrows use transparent, owned bitmaps disposed after native scene teardown. Original title artwork, trainer/party data and command indices remain game-owned.

The touch title page keeps circular Continue and places a separate down-arrow control below it. Opening options changes pages without activating a game command. Secondary title pagination uses arrow controls and page dots. Visible game option labels remain unchanged. The title's accessibility description names the arrow's action; launcher scroll footers remain available.

Verification covers both pinned Kanto/Hoenn message factories, original two-line dialogue geometry, typing-speed independence, retained menu margins, arrow pixels/direction/visibility and bitmap lifetime. Android checks cover touch bounds, page routing and original command indices.

Version 0.4.6 uses Android code 35 and package `com.pokefusionds.player`. Physical AYN Thor testing remains necessary for actual dialogue, localized text, both screens, title navigation, saves and suspend/resume. Renderer previews contain sample state and are not physical gameplay captures.
