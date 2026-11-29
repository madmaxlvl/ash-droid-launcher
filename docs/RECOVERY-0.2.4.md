# PokéFusionDS 0.2.4 recovery candidate

Status: Phase 1 remains in progress. An ARM64 build is available; successful Infinite Fusion gameplay on the AYN Thor has not yet been established. Phases 2–7 are not complete.

## Changes

- Recovered the complete generated 0.2.3 application from commit `fb56df23adaecd2deb421d9785393185a61a7215`. That commit remains in Git history; a separate recovery bundle also preserves the baseline.
- Replaced the truncated source-generating workflow with a small workflow that builds checked-in Java, Ruby, C++, assets and CI scripts. Icon data is a repository asset.
- Corrected Ruby argument ownership and termination, added protected binding/script initialization, and made script decoding and exception reporting length-aware.
- Patched the pinned Ruby 3.1 Android build to leave fatal native signals to Android. Its previous fatal-handler chaining could call an `SA_SIGINFO` handler with the wrong calling convention. This is a crash-reporting defect; it does not establish the cause of the original Thor crash.
- Added startup-stage journals covering configuration, filesystem, SDL, OpenGL, OpenAL, SharedState, Ruby, HTTP bindings and script execution. Current and previous sessions can be copied or exported. Android exit status and startup-to-first-frame duration are reported when available.
- Reworked HTTPLite work outside the Ruby GVL to avoid Ruby API use while the GVL is released. Added bounded network timeouts, binary-safe response bodies, exception propagation, Android roots, peer/hostname validation and HTTPS downgrade rejection. End-to-end sprite downloading is unverified.
- Kept MIDI optional, corrected the Android FluidSynth library name and made optional unloading safe. FluidSynth is not packaged in this candidate. Public Kanto and Hoenn audio trees inspected contain MP3/Ogg/WAV assets and no MIDI files; their actual playback still requires testing.
- Preserved the 0.2.3 storage preferences and added validated use of an existing extracted folder without copying its game assets.
- Corrected an existing save-path mismatch: SDL's Android preference path ignores edition identifiers, while Infinite Fusion saves to `System.data_directory`. Kanto and Hoenn now use separate `<installation-slot>/saves` directories. Old game-folder saves are copied without replacing current saves; originals remain intact. Unassigned private saves require review rather than being silently assigned to an edition.
- Save export includes edition saves, game-folder saves, parked saves, old shared private saves and restore backups in distinct archive paths. Imports retain named Infinite Fusion slots and back up collisions before replacing anything. Ambiguous duplicate filenames are rejected.
- Corrected the application updater to use this repository and PokéFusionDS APK filenames.

## Runtime evidence and limits

The corrected bootstrap was exercised using the packaged ARM64 `libruby.so`, QEMU user-mode emulation and Bionic libraries extracted from the official Android 13 ARM64 test image. `ruby_sysinit`, `RUBY_INIT_STACK`, `ruby_init`, `ruby_options`, protected Ruby evaluation, Marshal round-trip and garbage collection all passed.

The 0.2.3 Ruby library also passed this isolated probe, including the old bootstrap arguments. Therefore this test does **not** reproduce the original crash or prove the argument correction fixes it. It does not exercise SharedState, graphics, JNI, native HTTP bindings or game scenes.

A full Android ARM64 emulator launch was attempted. This cloud host has no KVM, and the cross-architecture emulator failed during virtual audio-device setup before Android boot. No APK install, title screen, battle, save load or Thor dual-display test is claimed from that attempt. The Thor startup journals are needed to identify the failing stage if the crash persists.

No runtime replacement was made. The existing Ash Droid / mkxp-z / Ruby runtime and its licenses are retained. No proprietary game payload is included in either APK.

## Signing and safe testing

The reference 0.2.3 APK certificate SHA-256 is:

`b1ccab6ddcd59de1889131458bff20ba6aac884f088093a84ac38bd35b2b8dc7`

Its private key is unavailable. The final recovery downloads use a new persistent private signing key, backed up separately and never committed to this public repository. The standard APK retains `com.pokefusionds.player` but **cannot update the reference 0.2.3 installation in place**. Signing compatibility with 0.2.3 is failed, not verified.

Keep 0.2.3 installed. Its exporter can miss saves held in Android-private storage, and removing the app deletes that private storage and its settings. An exported ZIP's existence alone is insufficient proof of a complete backup. There is currently no verified migration of those private files without the old signer or access to their contents.

`PokeFusionDS-0.2.4-Recovery-Test.apk` is an additional diagnostic build using `com.pokefusionds.recovery`, labeled **PokéFusionDS Recovery Test**. It can coexist with the original app. It has its own settings and private saves and cannot read 0.2.3's private files. It is not an in-place update or a migration tool. Its build script changes only package identity and launcher label, restoring the primary source files afterward.

The Actions artifact uses a runner debug certificate unless `PFD_KEYSTORE_BASE64`, `PFD_STORE_PASSWORD`, `PFD_KEY_ALIAS` and `PFD_KEY_PASSWORD` are configured. Published recovery APKs are re-signed with the persistent recovery key; their checksums therefore differ from the unsigned-content-equivalent CI download. Do not use arbitrary CI debug builds for ongoing in-place updates.

## Minimal AYN Thor test

1. Leave 0.2.3 installed and close its running game. Install **Recovery Test**, allowing Android's install permission if requested.
2. Open **Game Library → Pokémon Infinite Fusion — Kanto → Use existing folder in place**. Grant folder access, then select `/storage/9C33-6BBD/ROMs/androidapps/PokéFusionDS/kanto/game`. No game download is needed. This links existing assets and may write reversible runtime configuration/DS adapter files; do not run both apps against the folder simultaneously.
3. Open **Runtime diagnostics & DS mode**, turn DS mode off for the first launch, validate the installation, then press Play. Check whether the title screen and overworld appear.
4. If startup fails, return to **Runtime diagnostics & DS mode** and export the current report. No terminal commands or development tools are needed.
5. After standard gameplay works, test DS mode, both displays, controller/touch focus, battle, audio and suspend/resume. Test save/export/import with a disposable test save before using important progress. Loading an old private save is not part of the side-by-side test until a complete backup is available.

## Acceptance checklist

“Requires physical AYN Thor testing” means no device execution evidence is available. Host tests verify only the stated isolated behavior.

| Item | Status | Evidence / remaining work |
|---|---|---|
| Build workflow and ARM64 package checks | Verified | Successful recovery build; final run and checksums accompany the release |
| Save copying, overwrite backups and edition separation | Verified | 14 host filesystem assertions; Android integration still unverified |
| Isolated ARM64 Ruby bootstrap | Verified | Bionic/QEMU probe described above; not a game launch |
| In-place update over reference 0.2.3 | Failed | Different signer; original private key unavailable |
| APK installs | Requires physical AYN Thor testing | Package/signature verified statically only |
| APK launches | Requires physical AYN Thor testing | Full Android emulator did not boot |
| Existing installations detected | Implemented but unverified | Stored paths retained; new test package requires folder linking |
| Existing saves preserved | Implemented but unverified | Host preservation checks pass; old private-storage migration blocked |
| Kanto launches | Requires physical AYN Thor testing | No title-screen evidence |
| Hoenn launches | Requires physical AYN Thor testing | No title-screen evidence |
| Game reaches title screen | Requires physical AYN Thor testing | No game startup claim |
| New game creation | Requires physical AYN Thor testing | Runtime-dependent |
| Existing saves load | Requires physical AYN Thor testing | Complete known save backup required |
| Overworld movement | Requires physical AYN Thor testing | Runtime/controller-dependent |
| NPC dialogue | Requires physical AYN Thor testing | Runtime-dependent |
| Pokémon battles | Requires physical AYN Thor testing | Runtime-dependent |
| Music | Requires physical AYN Thor testing | Optional FluidSynth absent; game audio untested |
| Sound effects | Requires physical AYN Thor testing | Runtime-dependent |
| HTTPLite | Implemented but unverified | Binding compiled; real requests need game execution |
| Sprite downloading | Implemented but unverified | Uses actual game downloader; end-to-end untested |
| Top display | Requires physical AYN Thor testing | No Thor display access |
| Bottom display | Requires physical AYN Thor testing | Existing presentation retained |
| Physical controller | Requires physical AYN Thor testing | Existing mappings retained |
| Touch controls | Requires physical AYN Thor testing | Existing input bridge retained |
| Dedicated DS party interface | Not implemented | Existing native game menu remains the fallback |
| Dedicated DS bag interface | Not implemented | Existing native game menu remains the fallback |
| Dedicated DS Pokédex interface | Not implemented | Existing native game menu remains the fallback |
| Dedicated DS battle menus | Not implemented | Existing native game battle scene remains authoritative |
| Dedicated DS fusion interface | Not implemented | Existing game fusion functionality is unchanged |
| Keyboard | Implemented but unverified | Existing guarded naming adapter; full requested keyboard not complete |
| Saving | Requires physical AYN Thor testing | New edition save path requires real game test |
| Suspension | Requires physical AYN Thor testing | Lifecycle/audio/focus untested |
| Resume | Requires physical AYN Thor testing | Lifecycle/audio/focus untested |
| MicroSD installation | Requires physical AYN Thor testing | Native permissions and Unicode path require device validation |
| Custom installation paths | Implemented but unverified | Existing metadata and custom slots retained |
| Extracted-folder import | Implemented but unverified | Copy and direct-use modes compiled |
| Download progress | Implemented but unverified | Percentage, size, speed and extraction status retained |
| Estimated download time | Implemented but unverified | Bounded estimates and unknown-total fallback retained |
| Game adapters can be disabled | Implemented but unverified | DS mode independently switchable |
| Original scripts can be restored | Implemented but unverified | Guarded reversible backups retained |

## Remaining work

Phase 1 requires an actual successful game launch. MIDI synthesis, download pause/resume, game relocation, full settings migration, version-specific Kanto/Hoenn adapters and polished DS menus are not complete. Scene integration currently covers guarded overworld/menu/naming hooks; it does not provide live party, inventory, battle or fusion data views.

After the Thor report confirms a working runtime, the next work is reliable dual-display/focus routing and explicit structured game commands, followed by the DS visual and menu phases. These later phases are not labeled complete by this release.

## Build verification — November 29, 2026

- Primary GitHub Actions run: [46275416977](https://github.com/madmaxlvl/ash-droid-launcher/actions/runs/46275416977), all steps successful.
- Compiled source commit: `af7ebc24a4cb518f1d0b7047c8ab106159c0108e`. Later documentation and CI-helper changes do not alter the application runtime sources.
- Version name/code: **0.2.4 / 6**. Architecture: **ARM64-v8a only**, seven ELF64 AArch64 libraries; archive integrity and APK signatures verified.
- Both delivered APKs use v2/v3 signing and the same persistent certificate SHA-256: `bc4681264cd35981409b997f359d9d7703872972535e32ba8f9b72739778be50`.
- Recovery Test was compiled locally with the same runtime sources and NDK, changing package identity and launcher label only. The primary APK was retrieved from GitHub Actions and re-signed locally.
- Fourteen save-safety host checks pass. The ARM64 Ruby library extracted from the final primary APK passes the isolated Bionic/QEMU probe. Neither APK has been installed or run on an AYN Thor in this environment.

| File | Application ID | Bytes | SHA-256 |
|---|---|---:|---|
| `PokeFusionDS-0.2.4.apk` | `com.pokefusionds.player` | 21,926,914 | `6a18b270389d611ad31be54e66c8aa5f72ee7ac376d8f4baa169d247db318216` |
| `PokeFusionDS-0.2.4-Recovery-Test.apk` | `com.pokefusionds.recovery` | 21,926,914 | `32d74af562dd5c55821a17e27b8f7d1445668d86b6c5c024bd7600bfbb064d77` |
