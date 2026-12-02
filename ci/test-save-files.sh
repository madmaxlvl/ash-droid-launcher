#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
source_file=app/src/main/java/io/github/afsenovilla/ashdroid/launcher/SaveFiles.java
javac -d "$work" "$source_file" ci/tests/SaveFilesTest.java
java -cp "$work" io.github.afsenovilla.ashdroid.launcher.SaveFilesTest

javac -d "$work" app/src/main/java/io/github/afsenovilla/ashdroid/launcher/NativeCrashTrace.java ci/tests/NativeCrashTraceTest.java
java -cp "$work" io.github.afsenovilla.ashdroid.launcher.NativeCrashTraceTest
