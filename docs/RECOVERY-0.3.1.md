# PokéFusionDS 0.3.1 recovery build

This is a boot investigation and save safety release. It does not claim to finish the larger companion feature update or prove that the game is stable on AYN Thor.

## Device evidence

The user's 0.3.0 report (build 59d0cbb26cc2d13938394a19a121566579622b26) shows successful SDL, Adreno/OpenGL, OpenAL, cached filesystem, Ruby initialization, JNI and HTTPLite registration. The renderer probe passed. Android then recorded a native crash: reason 5, signal/status 11. The last marker was `HTTP bindings ready`, before `native bindings ready` and `game scripts begin`.

This places the observed crash in the remaining native binding bootstrap, before the user's Ruby scripts and DS adapters execute. It does not prove that HTTP caused it. FluidSynth, sprite downloads and game pre-rendering are not supported explanations for this particular report. The exact faulting instruction requires a native backtrace.

## Changes

- Request an explicit 8 MiB stack for the RGSS/Ruby native thread; record the actual Android stack capacity. This is a mitigation for variable native thread defaults, not a proven root cause.
- Move the GPU/font self-test off normal startup. The actual rendering fixes remain. The self-test stays in CI and can be requested with `PFD_RENDER_PROBE=1`. Its framebuffer is now restored even when font setup throws.
- Add markers around Kernel, embedded RPG module, System, configuration and Zlib binding stages after HTTP.
- Decode Android's protobuf native tombstone into the crash signal, fault address and crashing thread's symbol/PC/build-ID frames. Do not export raw memory, log buffers, environment or unrelated threads. Read current AND previous reports, including an existing 0.3.0 crash when Android still has its trace.
- Start the journal before launch preparation. Record preparation exceptions, Java crashes and display dispatch failures. Avoid a second null-layout crash after SDL has already detected a missing/incompatible library. Show a failed-launch notice once.
- Add a one-attempt safe launch that restores original scripts. The user's DS preference is retained, and the next normal launch installs the adapters again.
- Linked microSD installations use persistent saves beside a managed `kanto/game` or `hoenn/game` folder. Arbitrary linked folders use `.pokefusionds/<edition>/saves` inside that game folder. Existing private saves are copied when no conflicting save exists; originals stay intact. If both locations contain different versions of the same slot, the current location remains active and both copies are kept. Export before uninstalling in this case.
- Before Play, create a checksum-validated snapshot of changed save files; retain the newest ten different snapshots. Unchanged content reuses an existing snapshot. Restore validates the snapshot and backs up current matching slots before replacement. Restore is blocked while the game runs and requires a confirmation.
- Retain native symbols as CI artifacts for offline symbolication.

## Test on Thor

1. Install `PokeFusionDS-0.3.1.apk` over 0.3.0. Do not uninstall. The package and release certificate remain the same.
2. Before pressing Play, open **Runtime diagnostics & DS mode → Copy current report**. This version can decode the previous 0.3.0 native trace if Android retained it; send that report.
3. Press Play once with the existing linked folder. If it closes, copy the new current report. It should name the narrower stage and include a native backtrace when Android supplies one.
4. A single safe-launch attempt is available from diagnostics or the failed-launch notice. It is not expected to fix a crash proven to occur before game scripts, but isolates later adapter failures.
5. Check the reported save path before relying on it. Snapshot restore is under **Runtime diagnostics & DS mode → Restore automatic save backup**.

## Verification limits and remaining work

Cloud checks cover source compilation, real bitmap/GLES pixel operations, adapter fixtures, save copying/migration/snapshot/restore and bounded native-trace parsing. They do not run the full user game on an Adreno 740 or emulate two Thor displays. The native startup crash is **not yet verified fixed**.

Existing animated touch UI, battle-stat opt-in, Back/Home navigation and native top-screen menus are retained. Expanded live summaries, PC/Dex/map/quests/fusion companion pages, scene-aware speeds, controller tab focus and the rest of the PokéDaisy-style feature list remain pending runtime recovery. No full-parity claim is made.
