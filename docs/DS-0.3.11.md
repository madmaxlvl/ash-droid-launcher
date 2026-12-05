# PokéFusionDS 0.3.11

The approved Kanto infinity design is now the functional overworld and battle command interface. Labels use the supplied Pokémon Solid and Hollow assets, with the established fallback for unsupported glyphs.

## Layout

The main menu has Pokémon at the crossover, four mirrored segments per loop and no screen heading or duplicate corner App Options. The left loop contains Pokédex, Bag, App Options and Game Menu. The right loop contains Trainer ID, Save, Game Options and Return to Title. The open red electronic Pokédex, crossed swords, closed wobbling Poké Ball and right-facing sneaker use animated vector artwork. A separate foreground pass keeps labels above neighboring art.

Battle has five actions: Fight at the crossover, Bag left, Pokémon right, INFO above and Run below. Existing game-provided command indices are retained. App Options and HOME remain accessible inside INFO. Status, volatile conditions and all seven stat stages remain exclusively in INFO. Native Game Menu, naming, inventory and detail pages retain their established interfaces and Back controls.

The curved button paths and visible label plaques receive touches; background loop holes do not. Geometry is cached for the active display dimensions and updates when the display changes. Reduced/off motion settings still apply.

## Return to Title

This action is offered only from an authoritative, safe overworld state when the compatible save adapter is installed. The dialog offers Save & Return, Return Without Saving and Keep Playing. Controller B cancels; controller focus initially selects Keep Playing. Save & Return is disabled when native game rules forbid saving.

Save & Return runs the original native save screen, including its confirmations and overwrite warnings. Only a true successful result permits the title transition. Cancellation and errors keep the runtime open. Return Without Saving requests the native Scene_Map `to_title` transition without touching save files. The game performs its own SaveData unload and `pbCallTitle` transition. The Android activity stays open. Commands are session/context checked, nonce matched and rejected in battle or during a stalled frame.

The reminder displays the latest successful native manual save observed in this running session. When no such timestamp is known it explicitly says it was not recorded this session; it does not claim the existing save file is absent. Automatic-save timestamps are not inferred. Return to Launcher in App Options remains a different action with its existing Save & Exit flow.

## Build and validation

Version 0.3.11, Android code 24, package `com.pokefusionds.player`. Install over the existing standard-package signed release. The native ARM64 runtime remains checksum-pinned to 0.3.2; this change updates Java UI and guarded Ruby integration.

Automated checks cover mirrored four-per-loop geometry at Thor landscape, wide landscape and portrait sizes; touch routing; no duplicate battle INFO; modal cancellation; disabled saves; native command indices; return without saving; save success/cancellation/errors; and stale/context/mismatched nonce rejection. PNG previews are rendered by the actual Android Canvas code at 1240×1080. Existing native naming-loop and Kanto/Hoenn source-reference checks remain included.

Physical Thor validation remains necessary: install over 0.3.10, open both Kanto and Hoenn, touch all nine main actions, check the five battle actions, open INFO, enter a nickname, cancel Return to Title, then test both return choices with a disposable save. Check that a cancelled native save stays in game and the title transition leaves both displays responsive.
