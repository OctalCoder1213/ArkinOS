#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
studio="/Applications/Android Studio.app/Contents"
export JAVA_HOME="$studio/jbr/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
sdk="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
tools="$sdk/build-tools/36.0.0"
platform="$sdk/platforms/android-37.0/android.jar"
kotlin="$studio/plugins/Kotlin/kotlinc"
serial="${1:-emulator-5554}"
[[ "$serial" =~ ^emulator-[0-9]+$ ]] && adb -s "$serial" emu avd name | tr -d '\r' | grep -qx ArkinOS-Dev || { echo 'Start ArkinOS-Dev and check adb devices.'; exit 1; }
mkdir -p .build
cd .build
if [[ ! -f debug.jks ]]; then
  keytool -genkeypair -keystore debug.jks -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname "CN=ArkinOS Local Debug"
fi
"$kotlin/bin/kotlinc" ../android/launcher/src/main/kotlin/dev/arkinos/home/*.kt -classpath "$platform" -jvm-target 1.8 -d home.jar
java -cp "$studio/plugins/android/lib/r8.jar" com.android.tools.r8.D8 --min-api 28 --lib "$platform" home.jar "$kotlin/lib/kotlin-stdlib.jar" --output .
sed 's/<manifest /<manifest package="dev.arkinos.home" /' ../android/launcher/src/main/AndroidManifest.xml > debug-manifest.xml
"$tools/aapt2" link -I "$platform" --manifest debug-manifest.xml --min-sdk-version 28 --target-sdk-version 36 --version-code 7 --version-name 0.7 -A ../android/launcher/src/main/assets -o base.apk
zip -q base.apk classes.dex
"$tools/zipalign" -f 4 base.apk aligned.apk
"$tools/apksigner" sign --ks debug.jks --ks-pass pass:android --out home.apk aligned.apk
adb -s "$serial" install -r home.apk
adb -s "$serial" shell am start -W --activity-clear-top -n dev.arkinos.home/.MainActivity
