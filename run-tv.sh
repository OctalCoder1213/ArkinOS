#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
studio_java="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
if [[ -z "${JAVA_HOME:-}" && -x "$studio_java/bin/java" ]]; then
  export JAVA_HOME="$studio_java"
fi
if [[ -z "${ANDROID_HOME:-}" && -d "$HOME/Library/Android/sdk" ]]; then
  export ANDROID_HOME="$HOME/Library/Android/sdk"
fi
if [[ -n "${ANDROID_HOME:-}" ]]; then
  export PATH="$ANDROID_HOME/platform-tools:$PATH"
fi
serial="${1:-emulator-5554}"
if ! [[ "$serial" =~ ^emulator-[0-9]+$ ]] || ! adb -s "$serial" emu avd name | tr -d '\r' | grep -qx ArkinOS-Dev; then
  echo 'Start ArkinOS-Dev and check adb devices.' >&2
  exit 1
fi
./gradlew --no-watch-fs :launcher:assembleDebug
adb -s "$serial" install -r android/launcher/build/outputs/apk/debug/launcher-debug.apk
adb -s "$serial" shell am start -W --activity-clear-top -n dev.arkinos.home/.MainActivity
