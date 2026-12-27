#!/bin/bash
set -euo pipefail
if [[ $# != 1 ]]; then
  echo "Run adb devices, then supply one device ID: ./device-report.sh DEVICE_ID" >&2
  exit 2
fi
target="$1"
[[ "$(adb -s "$target" get-state)" == device ]] || exit 1
case "$target" in
  emulator-*) echo "ArkinOS | Virtual device only. Not Fire TV evidence." ;;
  *) echo "ArkinOS | Connected device. Verify model before drawing conclusions." ;;
esac
adb -s "$target" shell 'for prop in ro.product.manufacturer ro.product.model ro.product.device ro.build.display.id ro.build.version.incremental ro.build.version.release ro.build.version.sdk ro.build.version.security_patch ro.hardware ro.board.platform ro.product.cpu.abilist ro.bootloader ro.boot.flash.locked ro.boot.verifiedbootstate; do
  value=$(getprop "$prop")
  printf "%s = %s\n" "$prop" "${value:-unreported}"
done
printf "Kernel = "
uname -r
grep "^MemTotal:" /proc/meminfo
wm size
df -h /data'
