#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
c++ -std=c++11 -I app/jni/mkxp-z/src ci/tests/display_test.cpp -o "$work/display-test"
"$work/display-test"
c++ -std=c++11 -I app/jni/mkxp-z/src ci/tests/path_cache_test.cpp -o "$work/path-cache-test"
"$work/path-cache-test"
javac -d "$work" app/src/main/java/org/libsdl/app/NamingKeyboard.java app/src/main/java/org/libsdl/app/BattleDetails.java app/src/main/java/org/libsdl/app/MenuNavigation.java app/src/main/java/org/libsdl/app/DsMenuState.java app/src/main/java/io/github/afsenovilla/ashdroid/launcher/DisplayPolicy.java app/src/main/java/io/github/afsenovilla/ashdroid/launcher/GameScriptHooks.java ci/tests/DsBridgeTest.java
java -cp "$work" org.libsdl.app.DsBridgeTest
javac -d "$work" app/src/main/java/io/github/afsenovilla/ashdroid/launcher/RenderPolicy.java ci/tests/RenderPolicyTest.java
java -cp "$work" RenderPolicyTest
bash ci/test-save-files.sh
ruby -c app/src/main/assets/pfd_bridge.rb
for source in app/src/main/assets/adapters/*.rb; do ruby -c "$source"; done
if [[ -f ci/tests/ds_adapters_test.rb ]]; then ruby ci/tests/ds_adapters_test.rb; fi
ruby ci/tests/speed_adapter_test.rb
ruby ci/tests/field_stability_test.rb
ruby ci/tests/save_exit_test.rb
ruby ci/tests/opponent_details_test.rb
ruby ci/tests/quest_item_test.rb
if [[ -n "${PFD_REFERENCE_ROOT:-}" ]]; then
  javac -cp "$work" -d "$work" ci/tests/GameReferenceTest.java
  java -cp "$work" GameReferenceTest "$PFD_REFERENCE_ROOT" "$work/patched"
  javac -d "$work" ci/tests/WindowSkinFixtures.java
  java -cp "$work" WindowSkinFixtures "$PFD_REFERENCE_ROOT" "$work/skins"
  for source in "$work"/patched/*/*.rb; do ruby -c "$source"; done
  ruby ci/tests/battle_scene_test.rb "$work/patched"
  for edition in kanto hoenn; do
    ruby ci/tests/unreal_time_test.rb "$work/patched" "$PFD_REFERENCE_ROOT" "$edition"
    ruby ci/tests/menu_scene_test.rb "$work/patched" "$PFD_REFERENCE_ROOT" "$edition"
    ruby ci/tests/load_ui_test.rb "$work/patched" "$edition"
    ruby ci/tests/naming_scene_test.rb "$work/patched" "$edition"
    ruby ci/tests/pokedex_scene_test.rb "$work/patched" "$edition"
    ruby ci/tests/quest_scene_test.rb "$work/patched" "$edition"
    ruby ci/tests/readability_test.rb "$work/patched" "$PFD_REFERENCE_ROOT" "$work/skins" "$edition"
  done
fi
