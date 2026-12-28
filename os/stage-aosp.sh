#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
src=android/launcher/src/main
dest="${1:?Supply a new staging directory}"
mkdir "$dest"
cp -R "$src/kotlin" "$src/assets" os/Android.bp "$dest/"
sed 's/<manifest /<manifest package="dev.arkinos.home" /' "$src/AndroidManifest.xml" > "$dest/AndroidManifest.xml"
