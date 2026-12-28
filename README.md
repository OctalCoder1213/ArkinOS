# ArkinOS

A quiet home screen for Android TV. Pin your favourite apps, find them by name, and change the scenery without signing in or loading a recommendation feed.

**v0.9 preview** · Kotlin · Tested on the Android 16 TV emulator

![ArkinOS home screen with an alpine sunset, clock and installed TV apps](docs/screenshots/home.png)

ArkinOS is the first part of a longer project to build an open-source TV operating system. Today it runs as a launcher app. The emulator keeps its stock Home button behaviour. No Fire TV firmware is included, and compatibility with the Fire TV Stick HD is still unknown. See the [roadmap](ROADMAP.md) for the hardware questions that need answers first.

## Build on macOS, Windows or Linux

Open the repository root in Android Studio, or use the included Gradle wrapper. Install JDK 17 or newer (the tested Mac uses Android Studio’s bundled JDK 25), Android SDK Platform 37.0, Build Tools 36.0.0 and Platform Tools. Set `JAVA_HOME` to the JDK and `ANDROID_HOME` to the SDK for command-line use. The first build downloads Gradle and plugin dependencies.

| Platform | Build from the repository root |
| --- | --- |
| macOS or Linux | `./gradlew :launcher:assembleDebug` |
| Windows PowerShell | `.\gradlew.bat :launcher:assembleDebug` |

The debug APK is written to `android/launcher/build/outputs/apk/debug/launcher-debug.apk`. The Android Gradle plugin handles Kotlin compilation and debug signing. Existing developers with a local `.build/debug.jks` from the original build retain that signing identity. Never commit signing keys.

## Run on Android TV

In Android Studio Device Manager, start a **Television (1080p)** emulator. The tested profile is named `ArkinOS-Dev` with an Android TV ARM64 API 36 image. Select the launcher module and the virtual TV in Android Studio and click Run. For the named emulator on macOS or Linux, you can also use the following shortcut. Substitute the ID from `adb devices`.

```sh
adb devices
./run-tv.sh emulator-5554
```

The script checks the emulator name before building and installing. On macOS, double-click [Open-ArkinOS.command](Open-ArkinOS.command) to reopen the installed app.

If Gradle dependencies are unavailable on the original Mac, `./run-offline-mac.sh` uses the bundled Android Studio Rabbit 3 compiler and installed SDK. This fallback is specific to that Mac setup. Use the Gradle wrapper for normal builds.

[Android CI](.github/workflows/android.yml) builds a debug APK on Linux on pushes and pull requests. It does not publish or sign a release.

## Explore the home screen

| Action | How |
| --- | --- |
| Open an app | Use the arrow keys and Enter. Clicking also works on touch-enabled profiles. |
| Find an app | Select **Search** and type part of its name. |
| Pin a favourite | Choose **Manage**, select an app, then choose **Add to favourites**. |
| Change the look | Open **Settings** to pick one of four wallpapers or reduce motion. |
| Set the clock | Choose **Settings → Clock** for system time format, 12-hour, 24-hour or hidden. |
| Inspect the device | Open **Settings → Device info** for Android version, CPU architecture, display, usable RAM and data storage. |

![Device info panel showing the Android TV emulator's specifications](docs/screenshots/info.png)

The short logo animation runs on app launch. Turn on **Settings → Reduce motion** to skip it. Android TV still controls device startup.

## Add and organise apps

Choose **Manage → Get apps from Play Store** on images that include Google Play. Sign in if required and install a compatible TV app. ArkinOS refreshes the list on return. Only apps advertising a TV launcher activity appear. Use Manage to move an app within its group, hide it from Home or show it again. Hidden apps remain installed and searchable. App info opens Android’s management controls.

Choose **Manage → an app → Check for updates in Play Store** to open its listing. Google Play handles account sign-in, compatibility, installation and updates. The shortcut does not determine whether an update is available.

## Storage and memory

Open **Settings → Storage & memory** and choose **Refresh** to sample the data volume and system RAM. These readings cover the device, not just ArkinOS. **Settings → Lite mode** turns off launcher animations, halves the photo dimensions, requests 16-bit photo decoding and renders drawn wallpapers at 800 pixels wide. It defaults on if Android flags low RAM or reports at most 1,280 MiB of usable memory. A manual choice takes precedence and survives restarts. Turning it off restores the previous motion preference.

![Storage and memory on the Android TV emulator](docs/screenshots/dashboard.png)

## Optional Home bridge

On the tested Android 16 image, double-click `Home-Bridge.command` on the Mac with ArkinOS-Dev running, or run `./Home-Bridge.command emulator-5554` with the correct emulator ID. Leave its Terminal open. The helper listens to Android activity resume events without saving them. When the stock launcher comes forward, including via Back, it reopens ArkinOS. The stock screen can appear briefly. Press Control-C to stop. This does not replace the default launcher, run at boot or support physical TVs.

## Check hardware

[device-report.sh](device-report.sh) reads selected properties from one already authorised ADB device. Run it with the exact ID shown by `adb devices`.

```sh
./device-report.sh emulator-5554
```

The example reports virtual hardware. Storage figures cover the data volume. Missing boot properties cannot establish whether a device can run custom firmware. Keep raw reports in the ignored `.build/` folder.

## Project notes

- [MainActivity.kt](android/launcher/src/main/kotlin/dev/arkinos/home/MainActivity.kt) handles navigation, app discovery, search, settings and local preferences. The launcher requests no network permission. Streaming apps manage their own sign-in and playback.
- [Scenery.kt](android/launcher/src/main/kotlin/dev/arkinos/home/Scenery.kt) draws three wallpapers locally. Alpine Dusk is an AI-generated image bundled with the app.
- App banners come from installed apps. Third-party names and logos in the screenshots belong to their respective owners.

ArkinOS is licensed under the [Apache License 2.0](LICENSE).
