#!/usr/bin/env bash
set -euo pipefail
bash "$(dirname "$0")/test-save-files.sh"
apk=$1
sdk_tools=$2
output_dir=$(dirname "$apk")
"$sdk_tools/apksigner" verify --verbose --print-certs "$apk" > "$output_dir/signature.txt"
"$sdk_tools/aapt" dump badging "$apk" > "$output_dir/manifest.txt"
grep -F "package: name='com.pokefusionds.player' versionCode='12' versionName='0.3.0'" "$output_dir/manifest.txt"
grep -Fx "native-code: 'arm64-v8a'" "$output_dir/manifest.txt"
python3 - "$apk" <<'PY'
import struct, sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    libs = [p for p in z.namelist() if p.startswith('lib/') and p.endswith('.so')]
    required = {'libmkxp-z.so', 'libruby.so', 'libSDL2.so', 'libopenal.so', 'libSDL2_image.so', 'libSDL2_ttf.so', 'libSDL2_sound.so'}
    assert required <= {p.rsplit('/', 1)[1] for p in libs}
    for entry in libs:
        with z.open(entry) as lib:
            head = lib.read(20)
        assert entry.startswith('lib/arm64-v8a/') and head[:6] == b'\x7fELF\x02\x01' and struct.unpack_from('<H', head, 18)[0] == 183, entry
    runtime = z.read('lib/arm64-v8a/libmkxp-z.so')
    assert b'Java_org_libsdl_app_PfdRuntime_nativeConfigure' in runtime, 'Missing native scene bridge'
    assert b'PFDPATH028' in runtime, 'Missing persistent native resource index'
    assert b'PFD028: path index ' in runtime, 'Missing path-index startup instrumentation'
    assert b'PFD029 bitmap rendering check passed' in runtime, 'Missing device GPU pixel probe'
    assert b'PFD029 renderer:' in runtime, 'Missing renderer recovery'
    assert b'PFD026 viewport:' in runtime, 'Missing physical viewport instrumentation'
    assert 'assets/adapters/battle.rb' in z.namelist() and 'assets/adapters/speed.rb' in z.namelist()
    assert 'assets/adapters/options.rb' in z.namelist()
    assert b'@PFD030_STATS' in z.read('assets/adapters/battle.rb'), 'Missing opt-in live opponent information'
    dex = b''.join(z.read(n) for n in z.namelist() if n.startswith('classes') and n.endswith('.dex'))
    assert b'FusionChrome' in dex and b'MenuNavigation' in dex, 'Missing dynamic UI/navigation'
    assert b'PFDSteadyCursor026' not in z.read('assets/pfd_bridge.rb')
    assert z.testzip() is None
PY
signer=$(sed -n 's/^Signer #1 certificate SHA-256 digest: //p' "$output_dir/signature.txt")
test -n "$signer"
if [[ "$signer" == bc4681264cd35981409b997f359d9d7703872972535e32ba8f9b72739778be50 ]]; then
  echo "0.2.4 recovery release certificate matches; compatible with its in-place APK update." | tee "$output_dir/upgrade.txt"
elif [[ "$signer" == b1ccab6ddcd59de1889131458bff20ba6aac884f088093a84ac38bd35b2b8dc7 ]]; then
  echo "0.2.3 certificate matches; differs from the published 0.2.4 recovery release." | tee "$output_dir/upgrade.txt"
else
  echo "Build certificate is not a published release certificate. Re-sign with the persistent release key before delivering an update." | tee "$output_dir/upgrade.txt"
fi
(cd "$output_dir" && sha256sum "$(basename "$apk")" > SHA256SUMS.txt)
