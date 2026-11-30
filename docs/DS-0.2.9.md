# PokéFusionDS 0.2.9 — native menu rendering recovery

The user reported stale selection arrows, grey/overlapping labels, text backgrounds and missing party graphics in 0.2.8 on Thor. The bottom display was working better. This release prioritizes the actual game renderer; it does not label these device reports resolved merely because a build succeeds.

## Confirmed native defects

Real production Bitmap, texture-pool, shader and GL code was compiled against SDL and a headless GLES 3.2 context. The pre-fix renderer failed two pixel checks: a full clear inherited the scene's scissor box, retaining old pixels outside it, and a transparent partial fill computed **clear region minus tainted region**, losing the record of untouched pixels. Later alpha blits incorrectly selected the direct-copy path. The corrected code isolates bitmap operations from scene clipping and restores clipping afterward, subtracts in the correct order, normalizes rectangles and updates clear_rect tracking consistently.

A separate packed-RGBA constructor accessed `p->format` before allocating `p`. It now validates dimensions/pointer, creates the format independently and copies rows using the actual surface pitch. Animation reset state is initialized. These are confirmed code defects; their presence does not establish that every pictured artifact has one cause.

## Thor renderer path

Adreno selects shader texture copies instead of driver framebuffer blits, plus a text-only intermediate upload path. The huge software-tileset path remains unchanged. This is a compatibility measure requiring Thor verification, not proof of an Adreno driver diagnosis. Other GPUs retain their previous path and explicit game-config choices. Timing, game resolution, selected language/difficulty and saved game state are not changed.

A small real-GPU bitmap check runs once before game scripts. It checks clearing under clipping, alpha blending and text redraw. Failure retries with shader copies and text compatibility. Diagnostics include `PFD029 renderer:` and `PFD029 bitmap rendering check passed`, `passed with fallback`, `FAILED` or `inconclusive`. A failed probe is logged; it does not fabricate a passing result or delete game data.

The large white diagonal shape in the Oak scene matches the official game's `Graphics/Pictures/Arrow1.png` used by its SpeechBubbles script. It is not, by itself, evidence of a broken GPU triangle. This release does not remove the game's speech-bubble feature or redistribute its artwork. Correct placement and appearance still require comparison on Thor.

## Verification and limits

| Check | Status |
|---|---|
| Two pre-fix clear/blend failures reproduced with pixel readback | Verified on Mesa software GLES 3.2 |
| Corrected clear, transparent partial fills, negative rectangles, alpha blending | Verified on Mesa, both native-blit and shader-copy paths |
| Clone, packed RGBA initialization and invalid-buffer handling | Verified on Mesa, both paths |
| Repeated menu redraws match clean reference pixels, both text-upload paths | Verified on Mesa; original generated test content |
| Device startup pixel probe | Implemented; host-tested with both backends; Thor result pending |
| Adreno/Mali/unknown GPU policy selection | Verified in Java policy checks |
| Native ARM64 build, APK signature, update key and save-safety checks | See delivered build report |
| Existing game script/Android interaction regressions | See delivered build report; bounded fixtures, not full gameplay |
| Actual language/difficulty/Options pointers on Thor | Requires physical AYN Thor testing |
| Party icon loading, dialogue/text, map transitions on Thor | Requires physical AYN Thor testing |
| Kanto/Hoenn full campaign, battles/fusion, audio/network and suspend/resume | Requires physical AYN Thor testing; not certified 100% |
| Full custom fusion/Pokédex/summary/Pokégear pages | Not implemented; original game interfaces retained |

Host services for font selection, engine lifetime and disposable registration are fixtures; actual bitmap/shader/texture/GL operations and pixel readbacks are real. These are renderer regressions, not screenshots of the complete game. Source references and shader compilation do not replace hardware gameplay testing.

## Update and brief Thor check

Version 0.2.9, code 11, package `com.pokefusionds.player`. The published APK uses the same persistent certificate as standard 0.2.4–0.2.8. Install over the existing app; do not uninstall or re-download the extracted game. Keep the current microSD folder. No saves, controller mappings, game installation files or original script backup indices are migrated/deleted by this renderer change.

Open the same save at normal 1× speed. Move the pointer repeatedly through language/difficulty, System & Audio Options, pause menu and party; confirm only the current selection is shown and old labels clear. Check the dialogue scene. Keep both original top menus and bottom interaction enabled. If artifacts persist, export the current diagnostic report and capture the affected screen; the new startup probe records the actual device rendering path. Previous full acceptance lists remain in the 0.2.8 and recovery notes; no incomplete phase is marked complete here.
