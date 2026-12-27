# ArkinOS roadmap

## Available in v0.7

- TV home screen with remote navigation, local app search and persistent favourites
- Storage and RAM dashboard, low-memory wallpaper sizing and per-app Play Store links
- App reordering, hiding, Play Store shortcut and optional Mac Home bridge
- App launch animation and clock preferences
- Four wallpapers, reduced motion and app information controls
- Device info panel and a read-only ADB report

## Next up

- Make the build portable with a Gradle wrapper and a documented SDK setup.
- Test focus, search, launch and return on multiple screen sizes. Record startup time and memory use before adding more animation.
- Investigate default Home behaviour on supported test devices. The current emulator prioritises its built-in launcher.

## Fire TV feasibility

The initial target is a first-generation Fire TV Stick HD. Its exact model and firmware still need confirmation on the physical device.

1. Match the device report to manufacturer documentation. Record the model, board, firmware, kernel and CPU architecture.
2. Establish whether the exact build has a supported installation path and a tested way to restore stock firmware.
3. Check kernel sources, device configuration, vendor components and redistribution rights.
4. Only if installation and recovery are viable, test an Android build on dedicated hardware. Verify display acceleration, audio, Wi-Fi, Bluetooth, remote input and playback certification separately.

If the stick cannot safely run a custom image, keep the app usable and evaluate another Android TV development target.

## Longer term

A system release would need reproducible builds, signed updates and recovery testing. An optional assistant could run inference off the TV and request only explicitly permitted actions. No assistant or update service ships in v0.7.
