#!/usr/bin/env bash
set -euo pipefail
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
source_file=app/src/main/java/io/github/afsenovilla/ashdroid/launcher/SaveFiles.java
javac -d "$work" "$source_file" ci/tests/SaveFilesTest.java
java -cp "$work" io.github.afsenovilla.ashdroid.launcher.SaveFilesTest
