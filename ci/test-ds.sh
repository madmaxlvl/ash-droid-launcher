#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac -d "$work" app/src/main/java/org/libsdl/app/DsMenuState.java app/src/main/java/io/github/afsenovilla/ashdroid/launcher/DisplayPolicy.java app/src/main/java/io/github/afsenovilla/ashdroid/launcher/GameScriptHooks.java ci/tests/DsBridgeTest.java
java -cp "$work" org.libsdl.app.DsBridgeTest
ruby -c app/src/main/assets/pfd_bridge.rb
for source in app/src/main/assets/adapters/*.rb; do ruby -c "$source"; done
if [[ -f ci/tests/ds_adapters_test.rb ]]; then ruby ci/tests/ds_adapters_test.rb; fi
if [[ -n "${PFD_REFERENCE_ROOT:-}" ]]; then
  javac -cp "$work" -d "$work" ci/tests/GameReferenceTest.java
  java -cp "$work" GameReferenceTest "$PFD_REFERENCE_ROOT" "$work/patched"
  for source in "$work"/patched/*/*.rb; do ruby -c "$source"; done
fi
