#!/bin/bash
set -euo pipefail
export PATH="/opt/homebrew/bin:$HOME/Library/Android/sdk/platform-tools:$PATH"
while read -r serial status rest; do
  [[ "$serial" =~ ^emulator-[0-9]+$ && "$status" == device ]] || continue
  if adb -s "$serial" emu avd name | tr -d '\r' | grep -qx ArkinOS-Dev; then
    exec adb -s "$serial" shell am start -W --activity-clear-top -n dev.arkinos.home/.MainActivity
  fi
done < <(adb devices)
echo "Start ArkinOS-Dev in Android Studio first."
exit 1
