## 0.4.7 — Prominent animated title arrows

- Replace small title cues with large gold double chevrons on a dark, white-edged native badge. Animate the cue in the original scene update without repainting bitmaps or moving game panels.
- Widen the touch title arrow, add a gold border, bouncing chevrons and a gold pulse. Keep hit targets fixed and respect touch motion settings.
- Preserve circular Continue, arrow-only navigation, original command indices and the 0.4.6 dialogue spacing fix. Android code 36.

## 0.4.6 — Dialogue spacing and title arrows

- Keep the original game padding and two-line height in character dialogue; retain readable colors and lighter text. Status and command windows retain their measured menu margins.
- Replace native title/options overflow instructions with graphical up/down arrows. Use a downward touch arrow below circular Continue and arrow/dot pagination for secondary title choices.
- Preserve native command order, cancellation, original title art and source ownership. Android code 35.

## 0.4.5 — Readable native menus and discoverable options

- Fix native formatted menu commands bypassing contrast colors and preserve transparent shadow alpha in advanced text.
- Remove stacked native font outlines/shadows on reading surfaces, add measured text margins and keep fixed native rectangles' row capacity.
- Remove the touch lettering's extra outer stroke/halo while retaining the Pokémon font and original letter details.
- Add title/options overflow ranges and DOWN / UP / BACK guidance. Add reserved, actionable launcher scroll cues and non-fading scrollbars.
- Verify native colors, font flags, geometry, fixed/auto sizing, title hints and launcher navigation. Android code 34.

## 0.4.4 — Detailed illustrations and native menu continuity

- Restore detailed primary artwork and add matching illustrated utility controls; retain closed-ball wobble and the left-facing sneaker with bounded animation.
- Give all main and battle options distinct saturated colors; retain fixed captions and touch paths.
- Simplify game selection and restore original native Continue background/panels. Show game choices in their original order and preserve native labels, indices and cancellation.
- Add per-edition setup/first-play guidance, an optional red official Discord link, non-affiliation notice and warning about the game's download-source question.
- Keep installation destination/folder creation, save guards, native text repairs and existing game integration. Android code 33.

## 0.4.3 — Animated cartoon presentation

- Add code-native cel-shaded icon rigs with clashing swords, a left-facing stepping sneaker, a hinged bag flap, open Gen 1 Pokédex, closed-ball wobble and independent page/gear/save actions.
- Restyle shared backgrounds, curved segments, buttons, keyboard keys, detail panels, native dialog actions and launcher covers with bold ink, hard shadows, halftone and sticker labels.
- Give the credited launcher Pokémon separate hop/tilt/stretch actions and white sticker rims; retain original source artwork and attribution.
- Keep touch paths, label positions, game command indices and loading behavior fixed. Dynamic, Reduced, Still and Android animator settings remain respected.
- Match native Continue card/background colors and cel edges while preserving native data, fonts, page selection and reversible backups. Android code 32.

## 0.4.2 — Focused Continue, passive loading and one shared aesthetic

- Replace the Continue wheel with one circular action and move real native secondary commands to a separate Game Options page.
- Synchronize native page/highlight changes without activating commands; retain original command indices, save/party data and game fonts.
- Remove menu sectors and controls from loading/waiting; keep actual stages and elapsed time.
- Separate launcher Continue from Manage Games; unify backgrounds, animated action cards and readable native window paper colors.
- Verify circle-shaped touch bounds, cancellation, management access, load protocol and native page transitions. Android code 31.

## 0.4.1 — Matching Continue and loading screens

- Match Continue, language, difficulty and other prompts to the circular touchscreen UI, retaining native command indices and cancel rules.
- Replace the preparation spinner and runtime/wait loading presentation with one illustrated circular renderer; style Continue/Play actions and dialog captions consistently.
- Add a reversible native Continue-card/background theme while keeping game-owned trainer/party/save data, fonts, layout and command logic.
- Verify curved touch regions, pagination, shared loading rendering and both Kanto/Hoenn native load panels. Android code 30.

## 0.4.0 — Adventure library and guided installation

- Rebuild the launcher around illustrated Kanto/Hoenn adventure covers, actual starter artwork, edition management pages and three numbered App Options pages.
- Require destination selection and path/free-space review before official downloads, ZIP installs and folder copies. Add folder creation, parent navigation and paginated browsing.
- Keep selection unchanged until confirmation. Guard nonempty destinations, edition overlap, linked game paths, running games and retained save locations.
- Use matching dialogs and live installation progress, including cooperative cancel handling. Keep a single worker guard until cleanup finishes.
- Validate the selected edition before a ZIP swap and hold the shared runtime lease for ZIP extraction/activation.
- Apply the brighter shared palette and larger clipped illustrations across the circular and secondary menus. Keep native text repairs, naming, Quest Log, Pokédex and Info-only status/stage behavior.
- Include pinned artwork provenance and upstream notices; game payloads are still separate.

See [0.4.0 behavior and Thor checks](docs/DS-0.4.0.md).

## 0.3.15 — Circular menus with motion and depth

- Give circular menu buttons richer color shading, a metallic Poké Ball rim and cream label bands.
- Animate rim lights, an opening sweep, selection glow, press compression and clipped touch ripples without moving the touch regions or text.
- Give the detailed illustrations distinct actions: closed-ball double wobble and rest, sword impact, sneaker strides, bag sway, Pokédex glint, save bob and book sparkle.
- Honor Dynamic, Reduced, Still and Android's animator setting; retain the existing visible-window animation scheduler.
- Preserve all game scripts, assets, native libraries, text repairs, keyboard behavior, secondary pages and command mappings from 0.3.14.

See [0.3.15 behavior and Thor checks](docs/DS-0.3.15.md).

## 0.3.12 — Matching Kanto menus, readable text and native books

- Apply the Kanto palette, opaque light surfaces and readable body text across app menus and dialogs. Replace simplified main icons with detailed illustrated artwork and configurable motion.
- Remove blank naming-key padding and add one labeled native Space key, preserving native character tables, tabs, cursor and controller input.
- Repair malformed native Power-font vertical metrics in renamed copies before engine startup, with case-correct substitutions, valid checksums and preserved original/custom fonts.
- Replace the main Return to Title slot with the actual item-gated Quest Log. Show native categories, lists, completion state and paginated descriptions on the bottom screen; keep Return to Title in App Options.
- Add native Pokédex list scrolling, swipes, row selection, paging and entry controls, preserving native indices and seen/owned restrictions.
- Add real Kanto/Hoenn scene-loop tests, item-ownership checks, native packet routing and font/readability regressions.

See [0.3.12 behavior and Thor checks](docs/DS-0.3.12.md).

## 0.3.14 — Circular menus restored

- Restore Pokémon-centered overworld menus with eight fixed curved segments, including Quest Log.
- Restore Fight-centered circular battle commands with Info above, Run below, Bag left and Pokémon right.
- Use curved paths for drawing and touch, with inscribed artwork/label areas and clipping to prevent neighboring images or labels intersecting.
- Keep header-free secondary screens, native text contrast/window lifetime fixes, synchronized naming and native Quest Log/Pokédex integration from 0.3.13.

See [0.3.14 behavior and Thor checks](docs/DS-0.3.14.md).

## 0.3.13 — Clear cards and native text contrast

- Replace the infinity ribbon with nine fixed menu cards and a five-card battle cross. Keep artwork and labels in separate clipped areas and fit the actual display-font glyph bounds.
- Remove the branded header and duplicate top/page Back controls from all secondary touchscreen pages. Reclaim the space and route touches/controller focus through the same page offset.
- Align App Options illustrations beside their labels. Keep the paper/blue/red theme throughout the app and remove infinity background motifs.
- Give standard native text/command/number windows opaque cream bodies using disposable copies of the game's selected skin. Preserve original files, borders, cursors and game fonts.
- Correct low-contrast native default colors, formatted color tags and explicit base-color setters. Preserve native input/update method ownership and reversible script backups.
- Verify actual Kanto/Hoenn window/color methods with pinned original skin pixels, native-loop regressions, animated-card clipping, action routing and installation restoration.

See [0.3.13 behavior and Thor checks](docs/DS-0.3.13.md).

## 0.3.11 — Kanto infinity menus

- Apply the approved Kanto figure-eight UI with equal four-button loops, a central Pokémon action, a subtle red/blue patterned background and Pokémon-font labels. Use matching battle loops with Fight centered, INFO above, Run below, Bag left and Pokémon right.
- Add Return to Title and its three-action save reminder. Use the game's native title transition; save cancellation/failure never returns to title. Keep launcher exit separate.
- Record successful native manual saves for the reminder; identify an unknown timestamp instead of inventing one. Preserve game restrictions on saving and authoritative battle command indices.
- Add mirrored geometry, shaped touch, dialog cancellation and native save/title outcome regressions. Retain the synchronized native keyboard and INFO-only status/stages.

See [0.3.11 behavior and Thor checks](docs/DS-0.3.11.md).

## 0.3.10 — Native keyboard synchronization and menu cleanup

- Draw the bottom naming keyboard from the game's real character tables, active tab, cursor and limits. Touch selects native slots and rejects stale-tab input; physical controls retain the native loop. Correct inverted naming-key highlights and retire the independent PAD mode.
- Hide unused name-slot underlines during DS naming, retaining one caret and restoring native visibility when disconnected.
- Show actual native pause commands immediately. Remove duplicate field App Options, battle INFO and INFO Symbol Key shortcuts.
- Add native-loop, layout validation and duplicate-control regressions. Draft three Infinite Fusion theme directions separately from the functional patch.

See [0.3.10 behavior and Thor checks](docs/DS-0.3.10.md).

## 0.3.9 — Circular menus and INFO-only battle status

- Keep status conditions and all seven stat stages inside battle INFO; show both active sides with moves, abilities, type/status symbols and local Back controls.
- Publish the current circular overworld/battle UI, stable curved menu positions, native Game Menu, paginated App Options, large animated artwork and type-colored moves. Retire duplicate app gameplay hooks.
- Include loading stages, native acknowledged Save & Exit, save-preserving per-edition removal and read-only official game/sprite update checks. Reject malformed revision responses without crashing the dialog.
- Compile the public APK from repository sources as 0.3.9/code 22 with the persistent release signer; retain the seven checksum-pinned native libraries and optional full source build.
- Verify Android interactions, INFO isolation, update failures, removal/save recovery, native renderer pixels and pinned Kanto/Hoenn script hooks. Hardware/gameplay checks remain pending.

See [controls, limitations and Thor checks](docs/DS-0.3.9.md) and [build instructions](docs/BUILDING.md).

## 0.3.3 — Cartoon Game Menu and expanded enemy details

- Rename More to Game Menu and add a persistent bottom-screen entry with Play, Runtime and Help tabs. Consolidate Fill Screen and Speed Toggle there; add remembered boost, audio, feedback, motion, keep-awake and copy-report controls.
- Add enemy Moves and Ability pages with actual PP, type, base power, accuracy, category, priority, descriptions, held item and ability-active state. Keep the opt-in setting, current-battler scope and native battle validators.
- Restyle shared application surfaces with rounded cartoon frames, bold outlines, bright tinted faces, gloss, press depth and bounded motion. Add mapped controller navigation and explicit exit confirmation.
- Preserve the 0.3.2 UTF-8 runtime correction, original top-screen menus, game/save paths, signing identity and reversible script backups. The owner confirmed 0.3.2 worked; new 0.3.3 features still require Thor confirmation.
- Expand pinned Kanto/Hoenn API checks, opponent-data regressions, packet validation and Android interaction/render checks. Full PokéDaisy parity remains incomplete; see the feature matrix.

See [0.3.3 controls, compatibility and Thor checks](docs/DS-0.3.3.md).

## 0.3.2 — Ruby Unicode-path startup recovery

- Map the owner's 0.3.1 native backtrace to recursive `require`, path expansion and transcoder loading. Reproduce the failure with the exact pinned Ruby source: ASCII paths pass while `PokéFusionDS` overflows the stack.
- Select UTF-8 for Android's locale and filesystem encodings, including API 24 builds without `langinfo.h`. Set external/internal defaults during Ruby bootstrap and label configured load paths as UTF-8. Existing folder names and locations remain valid.
- Log the four encodings before native bindings and stop with an actionable error if an incompatible Ruby library is packaged. Report required Zlib initialization failures through the existing protected startup handler.
- Add a real-Ruby CI regression with negative controls, six patched path/locale scenarios, actual binary Zlib round trips, transcoding, Unicode library loading and binary save read/write checks.
- Preserve the existing package, release certificate, external saves, automatic snapshots, settings, original game interfaces and animated bottom-screen controls. Physical Thor boot and full Infinite Fusion gameplay still require confirmation.

See [root cause, reproduction and Thor test steps](docs/RECOVERY-0.3.2.md). Install over 0.3.1; do not uninstall or rename the game folder.

## 0.3.1 — Native startup investigation and persistent saves

- Narrow the reported 0.3.0 native crash to binding bootstrap after HTTP registration and before game scripts. Add stage markers and a bounded Android native tombstone decoder with faulting PCs, function names and build IDs. The device crash is not yet verified fixed.
- Give Ruby's RGSS thread an explicit 8 MiB native stack and log its actual capacity. Remove the optional GPU/font self-test from normal startup; make its GL framebuffer restoration exception-safe.
- Record preparation and Java errors, avoid a secondary null-layout crash after a native-library load error, and offer one-attempt safe launch without changing the saved DS preference.
- Keep linked-folder save data beside the external installation. Copy existing private saves when there is no conflict, retain originals and leave conflicting slots untouched.
- Snapshot changed saves before Play, retain ten different snapshots, validate checksums before restore, and back up matching current slots before replacement. Export includes automatic snapshots; restoration is blocked while the game runs.
- Retain native debug symbols for crash analysis. The animated 0.3.0 UI and existing game adapters remain included; the larger companion feature update remains pending runtime recovery.

See [recovery evidence, limits and Thor test steps](docs/RECOVERY-0.3.1.md). Install over the existing standard-package release; do not uninstall.

## 0.3.0 — Animated controls and battle information

- Replace flat touch controls with layered borders, animated focus tracing, press ripples, orbital background motion and code-drawn menu crests. The launcher, settings, keyboard and game menus share the same interface language; no character or background images are bundled.
- Arrange battle commands like the supplied reference: large red Fight panel, green Pokémon, gold Bag and cyan Run. Native command indices and game validators remain authoritative.
- Add per-game, opt-in opponent details: active opponents’ game-provided HP, level, status, Attack, Defense, Special Attack, Special Defense, Speed, types and ability. Unknown data stays unavailable; these are battler attributes, not predicted damage or final move calculations.
- Add header Back/Home navigation. Home follows native cancellation through nested menus with current-context checks; forced choices and active turns cannot be skipped.
- Add Dynamic, Reduced and Still motion settings. Ambient animation stops when its view is hidden or detached and honors Android’s animation setting.
- Upgrade reversible script hooks from original backups, preserving the standard package, release signer, saves, installation paths and mappings. Retain the complete 0.2.9 native renderer recovery.

See [0.3.0 changes and verification scope](docs/DS-0.3.0.md). Physical Thor gameplay remains unverified for this build; incomplete custom menus remain incomplete.

## 0.2.9 — Native menu rendering recovery

- Fix bitmap clears inheriting scene clipping, which can retain old arrows and labels; restore clipping after bitmap operations.
- Correct partial-clear alpha-region subtraction and negative-rectangle tracking so transparent blits preserve untouched pixels.
- Fix use of an uninitialized bitmap format in packed-RGBA construction; initialize animation reset state.
- Use shader copies and a text-only upload workaround on Adreno, preserving the huge-tileset path. This compatibility measure still requires Thor confirmation.
- Add an actual GPU pixel check at game startup with diagnostic results and a fallback retry.
- Add native GLES pixel regressions to CI alongside game-script, save and Android interaction checks. Keep original game menus and bottom controls.

See [0.2.9 evidence and acceptance checklist](docs/DS-0.2.9.md). Full game compatibility and the user's affected Thor screens remain unverified.

## 0.2.8 — Companion menus, stable movement and console styling

- Keep the overworld touch-menu context stable across walking steps. Defer a tapped action until a legal stationary frame; cancel it when dialogue, events, battle or game restrictions intervene.
- Keep original top-screen prompts, Options, pause/battle windows and naming sprites visible alongside bottom-screen controls. Touch choices update the game's own selection. Party/bag contextual choices also create the original native command window.
- Retain the game's original naming loop and physical cursor. Bottom touch keys use its helper; an optional PAD toggle lets physical controls navigate the bottom keyboard instead.
- Retain the last bottom-screen snapshot during long game frames, show a loading status, discard pending commands and reject stale taps until the heartbeat resumes. Coalesce queued Android redraws.
- Add a native, versioned app-private filename index validated against mounted sources and directory timestamps; fall back to live scans on changes, corruption or cache failure. Use indexed filename-prefix searches and stop when a resource decoder accepts. Live misses can read newly downloaded resources.
- Add original navy/pearl/teal launcher and touch styling, layered panels, edition cards, geometric console artwork and bounded touch/scene feedback. No proprietary DS artwork is bundled.
- Preserve package, signing identity, original script backups, selected game directories, settings and saves. Add movement, real naming-loop coexistence, retained-loading, redraw and cache-validation regressions.

See [0.2.8 notes and acceptance checklist](docs/DS-0.2.8.md). Hardware flicker, loading gains and visual behavior remain pending Thor testing.

## 0.2.7 — UnrealTime recovery and bottom-screen game choices

- Replace the early prepended overworld update with a small inline notification. Reproduced 0.2.6's repeating `UnrealTime.rb` / `PFDField026#update` stack overflow before this change; test the actual clock and map scripts together afterward.
- Remove the global native cursor update wrapper and make speed wrapping safe for later game aliases.
- Show actual dialogue/difficulty/language choices and the load menu on the bottom display, keeping the original window's index and cancellation rules.
- Add real options rows, current values, bounded left/right changes and native submenu triggers; original game setters apply every change.
- Remove the fallback Game Menu shortcut. Unsupported adapters retain native gameplay with diagnostics.
- Upgrade reversible script patches from 0.2.6 originals without changing saves or installation paths; keep the existing package and release signer.
- Add Kanto/Hoenn map/UnrealTime and choice/options integration regressions, plus Android touch and patch-upgrade checks. Physical Thor results remain pending for this release.

See [0.2.7 recovery notes](docs/DS-0.2.7.md).

## 0.2.6 — Thor display and live battle candidate

- Use actual EGL surface dimensions; keep desktop window scaling separate from Android fullscreen and game resolution.
- Replace removable-storage UI traffic with a bounded, session/context-checked JNI state and command bridge.
- Support CRLF/BOM script installations, independent optional adapters, exact restore and visible compatibility diagnostics.
- Add real battle commands, move PP/type/eligibility, target selection and validated special actions through original game loops.
- Add a Black/White-inspired, game-constrained keyboard and persistent speed/fit controls; respect cutscene speed locks.
- Keep pending/active selection feedback stable. Preserve existing installation and save paths.
- Build, signing and hardware status are recorded in the release report. Full custom fusion/Pokédex/summary/Pokégear pages remain unfinished.

# PokéFusionDS changelog

## [0.2.5] - 2026-11-29

- Added original DS-style silver/blue/red touch surfaces and OFL-licensed pixel typography.
- Added actual game-backed field/pause actions, party selection, eligible bag contents/pockets, contextual choices and naming keyboard.
- Invalidated delayed bag commands when pockets change or native sorting starts, with regression checks.
- Kept touch views alive across state updates and unified hover, press and game selection; added duplicate-release, drag and scene/pocket-change cancellation checks.
- Added automatic display routing using actual display dimensions, manual game-display selection and responsive launcher layouts for either Thor screen.
- Kept the runtime and existing installation/save paths; game scripts remain authoritative. Adapters restore exact original files, avoid duplicate patches and fall back for unsupported revisions.
- Added 27 bridge/display checks, 26 Ruby adapter assertions, 10 Android interaction/restoration tests and pinned Kanto/Hoenn script transformation checks. Existing 14 save-file checks remain.
- Updated Actions to build release APKs and upload verification logs/layout captures. Public release downloads retain the 0.2.4 recovery signing certificate.
- Owner confirmed 0.2.4 reaches gameplay from the existing Infinite Fusion folder. New 0.2.5 gameplay/display behavior still requires physical Thor testing.
- Custom battle, fusion, complete Pokédex/summary and Pokégear pages remain unfinished; original game interfaces stay available.

See [0.2.5 notes and acceptance checklist](docs/DS-0.2.5.md). This is a Thor test candidate, not completion of the master workscope.

## [0.2.4-recovery] - 2026-11-29

- Recovered checked-in application source and a maintainable Android ARM64 workflow from the successful 0.2.3 baseline.
- Corrected Ruby bootstrap argument ownership, protected initialization, exception reporting and script archive validation.
- Added detailed startup/session diagnostics and an Android-specific Ruby native-signal reporting patch.
- Reworked native HTTPLite threading, timeouts, certificate and hostname validation while retaining real game network requests.
- Added direct use of validated existing game folders and separate Infinite Fusion save directories.
- Expanded save export to cover old private saves; preserved named slots and backed up restore collisions. Fourteen host save checks pass.
- Added a separate recovery-test package so Thor testing can proceed while 0.2.3 stays installed.
- Verified the GitHub ARM64 build and isolated ARM64 Ruby bootstrap. Gameplay, displays, audio and online downloads still require hardware verification.
- Known blocker: the old signing key is unavailable. The primary APK cannot update 0.2.3 in place; do not uninstall it based only on an old export ZIP.

See [recovery notes](docs/RECOVERY-0.2.4.md) for the complete checklist and safe test steps. Phase 1 remains in progress.

---

# Upstream Ash Droid history

# Changelog

All notable changes to Ash Droid Launcher are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/) (0.x = early versions, anything may still change).

## [Unreleased]

## [0.7.1] - 2026-11-08

### Fixed
- **Save import**: "Import saves" now accepts a loose save file (e.g. `Game2.rxdata` copied from a PC
  install, even if renamed by a messenger like `644337b8-Game2.rxdata`) and zips made by hand or on PC,
  with the saves at any depth (`Pokemon Fire Ash/Save Files/Game2.rxdata`). Saves always land in
  `Save Files/`, where the game reads them. Before, only the launcher's own export zip was accepted.

## [0.7.0] - 2026-11-07

### Added
- **Italian**: new "Italiano" language in the game's options (it isn't one of the game's own languages), with
  every text translated and the images with English lettering redrawn in Italian. It loads the game's
  English files and replaces every text with the Italian pack, on Android and PC.

### Fixed
- Spanish: a stray opening exclamation mark in one of Jessie's lines.

## [0.6.1] - 2026-11-07

### Fixed
- Battle command menu (Fight, Bag, Run…) now in French and German too; it stayed in English in 0.6.0.
- The "new signing key" notice is no longer decided from version numbers: it appears only if the downloaded
  update really is signed with another key. An unreadable signature is reported as a failed update instead.

## [0.6.0] - 2026-11-07

### Added
- Images with English lettering redrawn in **French and German** too, besides Spanish: battle menus and
  cursors, statuses and types, Pokédex, summary, party, bag, naming screen, trainer card, minigames and
  Dynamax raids. Each language's images are used while the game is in that language (PC too).
- Spanish (Spain) lettering redone for every image, with official Pokémon terms and thicker, consistent
  pixel fonts.
- Dynamax raid screens (database, lair map, rewards, "hard mode" badge) drawn with the game's own fonts.

## [0.5.3] - 2026-11-07

### Fixed
- 0.5.x no longer shows the "new signing key" notice when an update is available: it only applies when
  updating from 0.4.x. **On 0.5.1 or 0.5.2, install this version once by hand** (download the APK and
  install it over the current one, no uninstall needed); later updates work from the launcher again.

## [0.5.2] - 2026-11-07

### Security
- The game zip is checked against the SHA-256 of official Fire Ash releases (3.7.1 for now). A known zip
  installs as before and the launcher shows "✓ Pokémon Fire Ash 3.7.1 (verified)"; any other zip asks for
  confirmation first, since a modified game can run code inside the app.

## [0.5.1] - 2026-11-07

### Security
- The game's Ruby runtime no longer offers HTTPLite (HTTPS without certificate checks). Fire Ash doesn't use it.
- The updater downloads only the APK named for the release and installs it only if it is this app, a
  newer version and signed with the same key.
- Build pipeline: write access limited to the release job, workflow input no longer interpolated into
  shell code; each build reports the APK signer and SHA-256.

### Fixed
- Importing a zip with duplicate or conflicting paths, or an implausibly large one, fails with a clear
  error instead of silently overwriting files; a failed import never leaves temporary files behind.
- mkxp.json and patch files are written atomically, so an interrupted write can't leave a broken config.
- Controllers whose D-pad reports as a "hat" no longer lose direction presses.
- Native libraries are built for 16 KB memory pages (newer Android devices); CI checks every library.

## [0.5.0] - 2026-11-07

### Changed
- **New private signing key.** The old public key is retired. This version does not install over 0.4.x:
  export your saves, uninstall, install this version, import the game zip, then import your saves.
- Debug builds are signed with the Android debug key and can no longer replace a release install.

### Fixed
- Android 7–10: the game no longer fails to start asking for a storage permission it does not need.

## [0.4.18] - 2026-11-07

### Added
- **Touch buttons** (Settings): choose what each on-screen button does, hide the ones you don't use, and
  **move** any button or the D-pad by dragging it. "Reset to default" restores both.
- The next version (0.5.0) changes the signing key. Instead of a failing update, the launcher now explains
  the steps and offers "Export saves" and the release page.

## [0.4.17] - 2026-11-06

### Fixed
- Re-importing the game zip or using "Delete game" no longer deletes your saves. Saves are moved aside
  before the game files are touched and put back afterwards.
- An interrupted import (app closed, low storage) no longer leaves the game broken: the previous
  installation is restored on next launch.
- Play, re-import and Delete game can no longer run at the same time.

### Added
- "Export saves" and "Import saves" in the Game section: save all your saves to a .zip and restore them
  on this or another device. Use it before moving to the next version, which changes the signing key.

## [0.4.16] - 2026-10-28

### Fixed
- Android, Mali GPUs (e.g. Samsung Galaxy A53): maps drawn black with vertical stripes. The launcher now
  turns off the game's "subImageFix" (a workaround for Windows drivers, already off on the H700) and, on
  Mali, keeps textures at 4096 px or less so the game splits its very tall tilesets into columns.
  The Diagnostics log now shows the GPU's maximum texture size.

### Changed
- The launcher now targets Android 16 (API 36), so Google Play Protect keeps accepting it on newer phones.

## [0.4.15] - 2026-10-28

### Fixed
- Android 15/16 phones: Google Play Protect no longer warns "Unsafe app blocked: built for an older version of
  Android" when installing the launcher (it now targets Android 15, API 35).

## [0.4.14] - 2026-10-27

### Fixed
- H700 consoles: menus and the map were very slow. "Fire Ash" now runs the CPU at full speed while playing
  (and puts the previous setting back afterwards), and the installer turns off the game's "subImageFix"
  (a workaround for Windows drivers that made the Mali re-upload whole images for every small change).

## [0.4.13] - 2026-10-27

### Fixed
- Steam Deck: the update check never asked. When its window couldn't be shown (it happens in Game Mode)
  the version counted as declined ("Ahora no"), so it wasn't offered again. Now only a real "Ahora no"
  is remembered, and every check writes what it did to ashdroid_update.log in the game folder.
- Accented capitals sat lower than their neighbours wherever the fix didn't know them (Ã and Õ on the
  naming keyboard): every non-ASCII capital is now measured on its own, in any language, and a line is
  raised by the largest shift among the capitals it holds.
- Options: the longer option names ran into their values ("Animaciones de combateSí"). They're shortened
  to fit with room to spare in Spanish ("Volumen música", "Velocidad texto", "Animaciones", "Desplazamiento"…),
  French and German; the intro option is now "Intro en español" / "Intro en français" / "Intro (Deutsch)".

## [0.4.12] - 2026-10-26

### Fixed
- Naming screen: the Pokémon's ♂/♀ sat on the last of the 12 letter slots; it now follows the question
  ("¿Mote para Doduo? ♀").

### Changed
- PC, Steam Deck and H700 consoles: the images with Spanish lettering or console buttons are redrawn
  only once; the result is kept in ashdroid_artcache/ and reused, also in later sessions. Menus opened
  slowly on the H700 consoles, where each redraw took a while.

## [0.4.11] - 2026-10-26

### Fixed
- H700 consoles: the game now starts. mkxp-z asks SDL for KMSDRM when no video driver is named, and
  Knulli on the H700 only has its Mali driver: "Fire Ash" now names it (mali, then the others).
- H700 consoles: A/B and X/Y were swapped (Knulli maps the pad by position). "Fire Ash" swaps them back so
  the button labelled A confirms; "buttons=position" in FireAsh/ashdroid_handheld.txt keeps Knulli's mapping.
- H700 consoles: the first start used a plain font: the corrected copies of the game's fonts are written
  at that start, after the engine has already listed the fonts. The engine now restarts once right away.

## [0.4.10] - 2026-10-26

### Fixed
- H700 consoles: the game didn't start ("Error creating window: kmsdrm not available"). Knulli on these
  consoles has no DRM/KMS, only the Mali driver on the framebuffer, which its own SDL2 handles. The ARM64
  engine now uses the console's SDL2 and OpenGL ES instead of carrying its own.

## [0.4.9] - 2026-10-26

### Fixed
- H700 consoles: the installer stopped at "No he podido instalar el motor". The ports folder is on the card's
  exFAT/FAT partition, which can't keep file owners, and tar gave up trying to restore them; it no longer
  tries. tar's own messages now go to the install log.

### Changed
- H700 consoles: the installer draws its own screen instead of leaving it black: a title, each step
  with [ OK ] / [FALLO], a progress bar while it unzips the game, and at the end either what to do next
  or the error in red with what to try and the last lines the tools wrote (it stays on screen for 30
  seconds). "Fire Ash" shows "Cargando Fire Ash..." while the engine starts.

## [0.4.8] - 2026-10-26

### Added
- Anbernic H700 consoles (RG34XX, RG35XX…, running Knulli): a fourth package in every release,
  `FireAsh-Patch-Handheld-H700-X.Y.Z.zip`, with a native ARM64 build of mkxp-z and the same patch.
  "Fire Ash - Instalar" (run from the Ports menu, no Python or PC needed) unpacks the game, installs the
  patch and engine and adds a "Fire Ash" entry. L2 / R2 do what L3 / R3 do on the Steam Deck (these
  consoles have no stick clicks) and the texts and images show the console's buttons.

### Fixed
- Nicknames are limited to 12 characters, as in the official games (the game allowed 16, more slots
  than its naming box has room for). The 12 slots keep the game's own size and fit in the box.
- Android: the naming screen tabs read "ABC" and "O RO" instead of "abc" and "Otros" (the app drew
  the lettering in capitals only, and the tab font has no capital T or S). Lowercase is now kept,
  as on PC and Steam Deck; this also affects Voltorb Flip's memo button.

## [0.4.7] - 2026-10-26

### Fixed
- Naming screen: the 16 letter slots of a nickname ran off the box and the screen; they're narrowed
  to fit.

## [0.4.6] - 2026-10-26

### Fixed
- Steam Deck: text sat low and the bottom of p, g, y… was cut off. The cause is in the game's fonts (their
  descent is stored as a positive number, which the Linux engine takes literally, so a line was only
  ~40% of the font size tall). The installer and updates now add corrected copies of the fonts and
  use them; the game's own files aren't touched. The 4-pixel shift is only kept for installs that
  don't have them yet.
- Accented capitals (Éter, Último…) no longer sit lower than the rest of the word: the offset is now
  measured from the rendered letters (the earlier fix measured text heights, which don't change).
- Messages the game writes in English in every language (weather ending in battle, Box and Purify
  Chamber notices, Voltorb Flip's quit question…) are translated in Spanish, French and German.
- Spanish (Spain): prize menus showed "No" and "gracias" as two options (the comma split them); now
  "No gracias".
- Spanish (Spain): Copycat is "la Copiona", her official name (was "Imitadora").

## [0.4.5] - 2026-10-26

### Fixed
- Steam Deck: in-game text no longer sits too low or gets cut off at the bottom.
- Spanish: the “You haven't found any Coins! Are you sure you want to quit?” confirmation is now translated.

## [0.4.4] - 2026-10-23

### Changed
- PC and Steam Deck packages renamed "FireAsh-Patch-*" (they're no longer Spanish only), with installers and
  LEEME describing all the languages; the 0.4.x releases get the new names too.

## [0.4.3] - 2026-10-23

### Fixed
- Start-up splash: the patch credit line uses the game's pixel font.

## [0.4.2] - 2026-10-23

### Added
- Start-up splash: a credit line for the patch ("Parche Ash Droid: Alberto (afsenovilla)"), in the game's
  language.

## [0.4.1] - 2026-10-23

### Fixed
- Load screen: a long location name ("Centro Pokémon de Ciudad Carmín") no longer runs over "Continuar":
  when two texts on the same line would overlap, the label on the left is left out.
- Steam Deck: the game had no cover in the Steam library (game mode uses a vertical cover). The installer
  now adds a Fire Ash cover, plus a wide capsule and a banner made from the game's title screen; updates
  add them too.

## [0.4.0] - 2026-10-23

### Added
- Full French and German retranslations, like the Spanish one: all dialogue, menus and battle texts
  rewritten in natural language, official names restored (the game's German data had many names shifted
  onto the wrong Pokémon, moves, items and trainers), and every description fits its box.
- Steam Deck / Linux: the patch updates itself. When the game is opened from Steam it checks for a new
  version and offers to install it (from this version on; 0.3.x needs one last manual install).

### Fixed
- Steam Deck / Linux: menu texts were cut in half ("Nueva partida" showed as "Nuaua nartida").
- Spanish (Spain): 44 map texts that were still in English (Professor Oak's Pokédex rating, tournament
  results…) and the trainer names shown in battle (Teniente Surge, Vito y Leti, Recluta…).
- Accented capitals (Ú, É, Á…) no longer sit lower than the rest of the text.
- Item, move, ability and Pokédex descriptions that didn't fit their boxes, in Spanish and in the game's
  own English (new English fixes pack, used only while the game is in English).
- Shop: the "In Bag" box no longer overlaps the number in Spanish.

### Changed
- The Spain Spanish retranslation now replaces the game's Spanish: the language "Spanish" is renamed
  "Spanish (Spain)" instead of adding a separate "Español (España)". Saves that used "Español (España)"
  switch to it automatically.
- The intro now plays in the game's language (Spanish, French or German), on by default; it can be
  switched off from inside the game (Options → "Música en castellano" / "Musique en français" / "Musik auf
  Deutsch", only shown in that language). The launcher no longer has a music section.

## [0.3.1] - 2026-10-23

### Changed
- Battle: after switching Pokémon (or sending one out after a faint), the command menu opens on FIGHT
  instead of staying on the POKéMON button.

## [0.3.0] - 2026-10-22

### Added
- Each release now has three downloads: the Android APK, the Windows patch and the Steam Deck / Linux patch.
- Steam Deck (LCD and OLED): the patch detects the Deck (DMI model, or Steam's `SteamDeck=1`; override with
  `ASHDROID_DEVICE=pc|deck|lcd|oled`) and, as on Android, names the Deck's buttons instead of keyboard
  keys, redraws images with them (including the controls screen) and the ☰ button opens the menu like B.
- Steam Deck / Linux package: native Linux build of mkxp-z (no Proton needed) and "Instalar en Steam
  Deck.sh", which finds the game (also on the microSD) — extracted or still in the .zip as downloaded,
  which it extracts itself — installs the patch and adds the game to Steam with its artwork.

### Changed
- Controls screen: new D-pad in the style of the game's key caps — outline, raised edges, thickness,
  engraved arrows and a concave centre (Android too).
- PC patches: the Spanish lettering is redrawn by the patch itself from the player's copy of the game
  while it runs, so the downloads contain no game files.
- Only versioned releases are published (no more rolling "dev" build or build-tool prereleases).

### Fixed
- Windows patch: the Spanish images were not found (their index listed bare file names).

## [0.2.2] - 2026-10-22

### Added
- In-app updates: the launcher checks GitHub for a newer release and offers "Actualizar a vX"; it downloads
  and installs it over the current version (saves and settings are kept).

## [0.2.1] - 2026-10-22

### Added
- "Música en castellano" includes the Spanish intro theme out of the box; every track (bundled or added) can
  be switched on or off from the launcher.
- Español (España): the whole game retranslated and reviewed (maps, system/battle texts, trainers, places,
  phone, ribbons), with names unified against the official Spain games.
- Español (España) now also replaces game data texts: item, move and ability names and descriptions,
  trainer classes and Pokédex entries.

### Fixed
- Item, move and ability descriptions no longer get cut off in the shop, the Bag or the Summary.
- Wrong official names in the game's data (e.g. Caramelo Raro, Rapid Ball, Viraje, Fuerza Bruta).

## [0.2.0] - 2026-10-22

### Added
- "Música en castellano" in the launcher: add songs from the device (e.g. a Spanish Title.ogg); they play
  instead of the game's track with the same name while the game is in Spanish. TeamRocket1 always plays as
  TeamRocket.
- New game language "Español (España)" (added to Fire Ash's language list): a from-scratch Spain Spanish
  retranslation from the English text, with Spain terminology and the Spain anime dub (Team Rocket motto).
  Pilot so far: intro, Pallet Town, Oak's lab, Route 1, Viridian City and the core battle messages; the rest
  falls back to the game's Spanish. Trainer names follow Spanish order and verbs agree in plural ("Jessie y
  James del Team Rocket han sacado a Ekans").
- Title screen "PULSA A" and Spanish ability splash order ("Presión / de Ho-Oh").
- Spanish translation pack for Pokémon Fire Ash: ~2,270 lines the game's own Spanish translation leaves in
  English (NPC dialogue, menus, battle and bag messages), applied at runtime only when the game is set to Spanish.
- Spanish battle command buttons (LUCHAR / MOCHILA / HUIR…), redrawn on the device from the game's own art and
  font. Original files are untouched; the English images are used when the game is in English.
- Spanish lettering in the rest of Fire Ash's images with English text, redrawn on the device with pixel fonts
  taken from the game's own art: type labels (Emerald abbreviations: VOLAD., FANT., ELÉCT., PSÍQ., SINIE.),
  status icons (DOR, ENV, QUE, CON, DEB), "Lv." → "Nv." and "HP" → "PS" (battle, party, storage, summary),
  Pokédex "FORMAS" tab, double-battle "CAMBIO" button, trainer card title ("FICHA ENTREN."), naming screen
  (ABC / abc / Otros, ATRÁS), Voltorb Flip memo (Abrir/Cerrar Notas) and the slot machine
  (FICHA, PARA, GANA, NADA, FICHAS, PREMIO).
- Official Spanish art supplied by the user: put Emerald's type and status icons in `assets_E/` inside the game
  folder (e.g. `Tipo_lucha_E.png`, `Dormido_E.png`) and they are used instead of the redrawn ones.
  Nothing from the games is shipped with the app.
- Key names in game art follow the device buttons in any language: Mega Evolution / Z-Move / Ultra Burst /
  Dynamax buttons, the shift button, the naming screen key bar and Voltorb Flip.
- Recipe-based art engine (`assets/packs/<game>/art.json`, `assets/pixelfonts.txt`) with a PC preview tool
  (`tools/art/relabel.py`) to add more images without touching code.
- Translation tooling (`tools/translation`) to extract missing strings from a new game version.
- Launcher "Diagnostics" screen with the runtime patch log (translation pack, language detection, image swaps).

### Changed
- Launcher redesigned: big Play button and a console-style settings list (rows with values and toggles,
  D-pad focus bar); it opens instantly (config and image generation run in the background and are cached).
- The game always fills the screen (its window-size option is removed); PC-only notices are skipped and PC
  keys in tips (F/F7, Alt) name the device buttons; "Quit Game" shows Salir/Quit instead of Cancel;
  items get the right Spanish article instead of "un/a"; white text on black screens is readable.
- Battle buttons lettered with a pixel font in the game's style (light letters, dark outline).
- Controls screen: single buttons (A, B, X, Y) are drawn as square key caps in the game's style, with a crisp
  pixel font, instead of the long USE/BACK-sized caps.

### Fixed
- Battle buttons came out garbled on some devices: they now use the same recipe engine as the other images,
  with the buttons' own 5x9 lettering.
- Controls screen hint "(Por defecto: X)" now also shows the device button.

## [0.1.0] - 2026-10-22

First version that runs Pokémon Fire Ash on an Android handheld (tested on a Retroid Pocket Nova).

### Added
- Android build of mkxp-z (based on thehatkid/mkxp-z-android, Ruby 3.1, arm64) built by GitHub Actions.
- Launcher: import the game's original `.zip` into private storage (nothing from the game ships in the APK).
- Device detection: screen resolution, aspect ratio and refresh rate; built-in controller; small device database.
- Automatic display configuration (`mkxp.json`): pixel-perfect integer scaling when possible, otherwise sharp
  integer scaling plus a smooth final step. Display modes: Automatic, Sharp, Smooth, Stretch.
- Button setup: automatic mapping on known devices; wizard with a suggested button for each action on others.
- START opens the menu, SELECT uses the registered item.
- Auto-start: the game launches after a 3-second countdown (any button stays in the menu). Can be turned off.
- Big green Play button.
- On-screen touch controls hidden by default on devices with physical controls (toggle in the launcher).
- In-game controls screen: keyboard keys replaced by the device's buttons, both in the text and in the key icons
  (redrawn in the game's own style), and Spanish for the lines the game leaves untranslated.
- App in English, or Spanish when the system language is Spanish.

### Fixed
- `NameError: uninitialized constant PluginManager::Zlib` when starting Pokémon Essentials games.
- Controller face buttons not working in game (only the D-pad did).
- Shifted tile rows and seams on maps (fragment shader precision).
- Android status bar visible over the game.
