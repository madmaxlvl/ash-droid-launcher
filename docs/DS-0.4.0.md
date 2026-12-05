# PokéFusionDS 0.4.0

## Adventure presentation

The launcher now opens as a Kanto/Hoenn adventure library. Its two covers feature the respective starter Pokémon, independent gentle motion, strong region colors, Pokémon display lettering, installation state and an explicit setup/open action. Installed active games have a Continue action. Each edition has its own play, setup, update-check, save and uninstall page. App Options is separate and has three numbered pages: Controls & touch menus, Display & presentation, Updates & recovery. L/R changes pages; touch and D-pad focus remain available.

The shared palette uses bright blue-white readable surfaces, navy frames, coral/cyan accents and gold focus. Header-free in-game pages, dialogs, setup panels and controller tools use the same colors. Circular menu geometry remains stable. Each segment now fits a larger, independently contained artwork square above its unchanged caption. Art, motion, glints and ripples remain clipped away from neighboring segments and labels.

## Installation flow

Every official download, ZIP installation and folder copy asks for a destination before transfer begins. Select the current destination, app storage, or shared storage / an SD card. The browser supports parent navigation, New folder, visible current paths and available space, and 32 folders per page. Folder names support Unicode. Traversal, control characters, existing-name collisions and escaping parent paths are rejected. A creation error stays in the name dialog.

The review lists the game folder, save folder and available space. No download or extraction begins until the install action is confirmed. The selected folder is used directly as the edition root, with `game` and edition `saves` children; the picker does not silently add another PokéFusionDS hierarchy. Canceling review keeps the current edition/destination unchanged. Explicitly created empty folders remain available after canceling.

The native runtime uses real filesystem paths. Android 11+ therefore requires all-files access for shared storage; app-private storage works without that permission. Earlier Android versions request the legacy storage permissions only when a shared-folder operation is chosen. After shared access is granted, the pending picker continues. Internal/shared and SD volumes are offered when Android exposes them. Actual SD access and device settings still require physical testing.

Use existing game folder keeps the original folder in place. Copy existing game asks for source and destination. Game identity, directory separation and existing destinations are checked. Installed editions cannot silently move, overlap another edition or switch away from retained save/backup trees. A player with retained data must use its current slot or export that progress before arranging a new location; automatic relocation is not implemented here.

ZIP import now holds the same runtime lease as other installation operations and validates Kanto/Hoenn identity before swapping game files. The established staged swap and save preservation remain. Reinstall/update from ZIP is available on managed edition pages. Official download continues to refuse replacing a nonempty installed game. Update checks report availability; this release does not add automatic game or sprite-pack replacement.

## Live progress and cancellation

Downloads, ZIP imports and folder copies share a themed progress panel with transfer, unpack, check and ready stages. Percentages, bytes, speed and ETA come from the actual worker where known; unknown totals remain indeterminate. The chosen destination remains visible.

Cancel marks the task as stopping and disables repeated cancellation. The operation stays guarded until the worker returns. Transfer/extraction/copy loops check interruption, and staging cleanup runs before the result is shown. A blocked network read may take until its existing timeout to return. Cancellation requested after a completed atomic activation leaves the valid installed game available. Pause/resume across process death is not implemented by this update.

## Retained integration

The package, signer, native runtime, Ruby game adapters, fonts, original illustrated icon atlas, save formats and battle command indices are retained. Header-free secondary pages, native text contrast/window ownership fixes, the synchronized naming keyboard, item-gated native Quest Log, Pokédex touch scrolling and Info-only status/stat stages remain available. Original game interfaces and custom assets are preserved. This is not a replacement campaign or a claim of all PokéDaisy features.

Version 0.4.0 uses Android version code 29 and `com.pokefusionds.player` for an in-place update with the persistent release key.

## Artwork

The six unmodified character PNGs come from the PokéAPI sprites official-artwork collection at the commit recorded in `assets/ui/companions/provenance.json`. The upstream notice is included. Character images retain their Pokémon owners' rights; the app's code license does not relicense them. Credits are visible in App Options. No game ROM or script archive is included.

## Verification and limits

Automated checks cover folder creation and path confinement, nonempty/overlapping destinations, reviewed-location commit/cancel behavior, runtime locking, wrong-edition rejection, valid ZIP replacement with save retention, interrupted copy cleanup, paginated options and existing native/menu regressions. Production Android Canvas previews use test data, not physical device recordings.

Physical AYN Thor checks remain necessary: internal and SD installation, permission grant/denial, folder creation with the Android keyboard, large/slow transfers, cancellation, valid/wrong-edition ZIPs, touch/controller navigation, both display layouts, in-game text contrast and hide/resume behavior. Automated tests do not establish flawless device gameplay or performance.
