#!/usr/bin/env bash
set -euo pipefail
bash "$(dirname "$0")/test-save-files.sh"
apk=$1
sdk_tools=$2
output_dir=$(dirname "$apk")
"$sdk_tools/apksigner" verify --verbose --print-certs "$apk" > "$output_dir/signature.txt"
"$sdk_tools/aapt" dump badging "$apk" > "$output_dir/manifest.txt"
: "${VERSION_NAME:?Expected VERSION_NAME is required}"
: "${VERSION_CODE:?Expected VERSION_CODE is required}"
grep -F "package: name='com.pokefusionds.player' versionCode='$VERSION_CODE' versionName='$VERSION_NAME'" "$output_dir/manifest.txt"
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
    assert b'PFD031 renderer probe not requested' in runtime, 'Normal startup must bypass optional GPU probe'
    assert b'RGSS thread requested stack 8 MiB' in runtime, 'Missing explicit Ruby thread stack'
    assert b'Kernel bindings ready; RPG module begin' in runtime, 'Missing fine-grained startup markers'
    assert b'PFD032 Ruby encodings locale=' in runtime, 'Missing Ruby encoding diagnostic guard'
    assert b'Ruby filesystem encoding must be UTF-8' in runtime, 'Missing filesystem encoding guard'
    assert b'PFD029 renderer:' in runtime, 'Missing renderer recovery'
    assert b'PFD026 viewport:' in runtime, 'Missing physical viewport instrumentation'
    assert 'assets/adapters/battle.rb' in z.namelist() and 'assets/adapters/speed.rb' in z.namelist()
    assert 'assets/adapters/options.rb' in z.namelist()
    assert b'@PFD030_STATS' in z.read('assets/adapters/battle.rb'), 'Missing live battle information'
    dex = b''.join(z.read(n) for n in z.namelist() if n.startswith('classes') and n.endswith('.dex'))
    assert b'FusionChrome' in dex and b'MenuNavigation' in dex, 'Missing dynamic UI/navigation'
    assert b'TouchPrefs' in dex and b'APP OPTIONS' in dex and b'Back to Info' in dex, 'Missing App Options or INFO navigation'
    assert all(name in dex for name in [b'KantoMenu',b'KantoTheme',b'KantoArt',b'GameFontRepair',b'PFD_SCENE_0313']), 'Missing current card/theme/readability installer'
    assert all(name in dex for name in [b'AdventureCard',b'CompanionArt',b'InstallationProgress',b'InstallFolders']), 'Missing guided adventure interface'
    assert all(name in dex for name in [b'JourneyChrome',b'JourneyProgressView',b'MenuActionButton']), 'Missing matching continuation/loading UI'
    assert all(name in dex for name in [b'ContinueChrome',b'CircularContinueButton',b'ContinueScreen',b'load-page',b'CartoonIcons',b'ToonEffects',b'ComicButton']), 'Missing focused Continue page and separate native options'
    assert b'CommunityNotice' in dex and b'https://discord.com/invite/infinitefusion' in dex, 'Missing first-run community guidance'
    assert 'assets/ui/utility-icons.png' in z.namelist(), 'Missing detailed utility illustrations'
    assert b'ScrollHintLayout' in dex, 'Missing launcher overflow cues'
    assert b'padding_x' in z.read('assets/adapters/readability.rb') and b'clean_font' in z.read('assets/adapters/readability.rb'), 'Missing native text padding/font cleanup'
    assert b'PFDLoadUi046' in z.read('assets/adapters/load_ui.rb'), 'Missing native Continue presentation'
    for species in [1,4,7,252,255,258]:
        assert 'assets/ui/companions/'+str(species)+'.png' in z.namelist(), 'Missing edition character artwork'
    assert 'assets/ui/companions/provenance.json' in z.namelist() and 'assets/ui/companions/LICENCE.txt' in z.namelist()
    assert b'InfinityMenu' not in dex, 'Retired infinity layout remains in the APK'
    for name in ['pokedex','quests','readability']:
        assert 'assets/adapters/'+name+'.rb' in z.namelist(), 'Missing native '+name+' adapter'
    assert b'PFDReadability0313' in z.read('assets/adapters/readability.rb') and b'skin_for' in z.read('assets/adapters/readability.rb')
    assert 'assets/ui/kanto-icons.png' in z.namelist(), 'Missing illustrated menu atlas'
    assert 'assets/adapters/trainer.rb' in z.namelist() and 'assets/adapters/save_exit.rb' in z.namelist()
    assert 'assets/fonts/PokemonSolid.ttf' in z.namelist() and 'assets/fonts/PokemonHollow.ttf' in z.namelist()
    assert all(name.encode() in dex for name in ['RingSegment','AnimeIcons','GameRemoval','GameUpdates','LaunchProgress']), 'Missing 0.3.9 interfaces'
    assert b'NamingKeyboard' in dex and b'@PFD_NAME_0310' in z.read('assets/adapters/naming.rb'), 'Missing synchronized native naming layout'
    assert b'abilityActive?' in z.read('assets/adapters/battle.rb'), 'Missing live ability metadata'
    assert b'NativeCrashTrace' in dex and b'SaveBackups' in dex, 'Missing crash trace or save snapshot support'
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
