# ArkinOS

A quiet home screen for Android TV. Pin your favourite apps, find them by name, and change the scenery without signing in or loading a recommendation feed.

**v0.7 preview** · Kotlin · Tested on the Android 16 TV emulator

![ArkinOS home screen with an alpine sunset, clock and installed TV apps](docs/screenshots/home.png)

ArkinOS is the first part of a longer project to build an open-source TV operating system. Today it runs as a launcher app. The emulator keeps its stock Home button behaviour. No Fire TV firmware is included, and compatibility with the Fire TV Stick HD is still unknown. See the [roadmap](ROADMAP.md) for the hardware questions that need answers first.

## Try it on a Mac

The current build script targets the development setup below. It uses Android Studio's bundled Java, Kotlin and D8 tools directly, so a different installation layout may require changes to [run-tv.sh](run-tv.sh).

1. Install Android Studio in Applications. The tested version is Rabbit 3 with SDK Platform 37.0 and Build Tools 36.0.0 in the default SDK location. Make sure `adb` is on your PATH.
2. In Device Manager, create a **Television (1080p)** emulator named `ArkinOS-Dev` using the Android TV ARM64 API 36 image. Start it and wait for Android TV to load.
3. From the project folder, run the following commands. Replace the emulator ID with the one in your device list.

```sh
adb devices
./run-tv.sh emulator-5554
```

The script checks the virtual device name, creates a local debug key in `.build/`, builds the APK, installs it and opens ArkinOS. To reopen it without rebuilding, double-click [Open-ArkinOS.command](Open-ArkinOS.command) in Finder.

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

Open **Settings → Storage & memory** and choose **Refresh** to sample the data volume and system RAM. These readings cover the device, not just ArkinOS. On devices Android classifies as low RAM, the launcher decodes the photo at half width and height and renders generated scenery at 960 pixels wide.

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

- [MainActivity.kt](android/launcher/MainActivity.kt) handles navigation, app discovery, search, settings and local preferences. The launcher requests no network permission. Streaming apps manage their own sign-in and playback.
- [Scenery.kt](android/launcher/Scenery.kt) draws three wallpapers locally. Alpine Dusk is an AI-generated image bundled with the app.
- App banners come from installed apps. Third-party names and logos in the screenshots belong to their respective owners.

ArkinOS is licensed under the [Apache License 2.0](LICENSE).
