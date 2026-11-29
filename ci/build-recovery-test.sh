#!/usr/bin/env bash
# Builds a separate diagnostic installation. The primary application ID stays unchanged.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
scratch=$(mktemp -d)
cp app/build.gradle "$scratch/build.gradle"
cp app/src/main/res/values/strings.xml "$scratch/strings.xml"
restore_sources() {
    cp "$scratch/build.gradle" app/build.gradle
    cp "$scratch/strings.xml" app/src/main/res/values/strings.xml
    rm -rf "$scratch"
}
trap restore_sources EXIT
python3 - <<'PY'
from pathlib import Path
build = Path('app/build.gradle')
text = build.read_text()
assert text.count('applicationId "com.pokefusionds.player"') == 1
build.write_text(text.replace('applicationId "com.pokefusionds.player"', 'applicationId "com.pokefusionds.recovery"'))
strings = Path('app/src/main/res/values/strings.xml')
text = strings.read_text()
import re
text, count = re.subn(r'(<string name="app_name"[^>]*>)[^<]*(</string>)', r'\1PokéFusionDS Recovery Test\2', text)
assert count == 1
strings.write_text(text)
PY
build_command=("$@")
if [[ ${#build_command[@]} -eq 0 ]]; then build_command=(./gradlew); fi
"${build_command[@]}" --no-daemon assembleDebug
mkdir -p dist-recovery
apks=(app/build/outputs/apk/debug/*.apk)
test "${#apks[@]}" -eq 1
cp "${apks[0]}" dist-recovery/PokeFusionDS-0.2.4-Recovery-Test.apk
echo 'Built com.pokefusionds.recovery; does not replace com.pokefusionds.player.'
