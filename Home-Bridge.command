#!/bin/bash
set -euo pipefail
export PATH="/opt/homebrew/bin:$HOME/Library/Android/sdk/platform-tools:$PATH"
serial="${1:-emulator-5554}"
tv() { adb -s "$serial" "$@"; }
[[ "$serial" =~ ^emulator-[0-9]+$ ]] && tv emu avd name | tr -d '\r' | grep -qx ArkinOS-Dev || { echo 'Start ArkinOS-Dev first.'; exit 1; }
show_home() {
  tv shell am start --activity-clear-top -n dev.arkinos.home/.MainActivity >/dev/null
}
tv shell pm path dev.arkinos.home | grep -q '^package:' || { echo 'Install ArkinOS first.'; exit 1; }
show_home
echo 'ArkinOS Home bridge active. Press Control-C to stop.'
# Only consume activity resume events. No event data is saved.
tv logcat -b events -T 1 -v raw -s wm_set_resumed_activity:I | while IFS= read -r event; do
  case "$event" in
    "[0,com.google.android.tvlauncher/.MainActivity,"*)
      sleep 0.15
      if tv shell dumpsys activity activities | grep -E 'topResumedActivity=.*com\.google\.android\.tvlauncher/\.MainActivity ' >/dev/null; then
        show_home
      fi ;;
  esac
done
