# Building PokéFusionDS

The supported environment is the GitHub Actions Ubuntu 22.04 workflow, Java 17, Gradle 7.4, Android platform/build-tools 33 and ARM64-v8a. See `.github/workflows/pokefusionds-build.yml` for the complete install/build sequence. SDK/NDK downloads and dependency network access are required.

## Normal build

The native runtime is unchanged for 0.3.10. Stage its exact public release libraries before running Gradle:

```sh
python3 ci/fetch-pinned-runtime.py /tmp/pfd-runtime
export PFD_PREBUILT_RUNTIME_DIR=/tmp/pfd-runtime
export PFD_BUILD_COMMIT=$(git rev-parse HEAD)
export VERSION_NAME=0.3.10 VERSION_CODE=23
./gradlew --no-daemon testDebugUnitTest assembleDebug
```

The script verifies both the complete source APK checksum and each of the seven library checksums before writing any libraries. `--apk PATH` permits offline use of the exact pinned APK. It extracts no Java, assets, resources or game payload. See `ci/runtime-lock.json` for URL and hashes.

Debug APKs use Android's debug signer and cannot replace an installed release. For a release build, provide the private signing environment variables documented in `app/build.gradle` and run `assembleRelease`. Keys/passwords do not belong in the repository. Published APKs use the persistent recovery certificate; CI without release secrets uses a disposable signer explicitly reported by `ci/verify-apk.sh`.

## Full native build

Run **PokéFusionDS Android → Run workflow → full_native**. This disables prebuilt reuse, installs NDK `25.2.9519653`, fetches the pinned dependencies, reproduces the Ruby UTF-8 startup regression, builds the ARM64 native dependencies/runtime, and then packages/tests the application. The workflow also retains native debug symbols. Its permissions are read-only; source upload, merges and release publication are independent operations.

For local native builds, follow that workflow's `app/jni/get_deps.sh`, make environment and mkxp-z `make_xxd.sh` steps, leaving `PFD_PREBUILT_RUNTIME_DIR` unset. A full rebuild is source-based, but byte-for-byte reproducibility across toolchains is not claimed.

## Verification

```sh
python3 ci/fetch-game-reference.py /tmp/pfd-references
PFD_REFERENCE_ROOT=/tmp/pfd-references bash ci/test-ds.sh
PFD_RENDER_PREFIX=/usr LIBGL_ALWAYS_SOFTWARE=1 bash ci/test-render.sh
./gradlew --no-daemon --max-workers=2 testDebugUnitTest
VERSION_NAME=0.3.10 VERSION_CODE=23 ci/verify-apk.sh path/to/PokeFusionDS-0.3.10.apk "$ANDROID_SDK_ROOT/build-tools/33.0.2"
```

The renderer check requires SDL2, SDL2_image, SDL2_ttf, pixman, EGL and GLES development libraries. Game reference downloads are pinned to separate public Kanto/Hoenn commits for tests only and are never packaged. Android production-view captures are written to `app/build/reports/ds-ui0310`; they use fixture data and are not device screenshots. Physical dual-screen/gameplay verification remains necessary.
