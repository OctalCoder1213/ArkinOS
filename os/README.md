# ArkinOS platform integration

The first AOSP module is ArkinHome. It uses public Android APIs and needs no platform signing key. The module is experimental and has not been compiled in an Android source tree.

On a supported [Linux build host](https://source.android.com/docs/setup/start/requirements) with an API 36 or newer AOSP checkout, run this from ArkinOS, replacing the path with your checkout:

    ./os/stage-aosp.sh /path/to/aosp/packages/apps/ArkinHome

The destination must be new. In the AOSP checkout, initialise the build environment, select a compatible virtual product with lunch, then run `m ArkinHome`. Add `PRODUCT_PACKAGES += ArkinHome` to a custom product and build the image to include it. Verify TV features, Home resolution, remote input and cold boot on a virtual target. Inclusion alone does not select a default launcher. Google Play and YouTube are separate proprietary apps.

## Fire TV status

Only the emulator has been tested. Compare the physical device report with [Amazon's model table](https://developer.amazon.com/docs/device-specs/identify-fire-tv-devices). AFTSS also appears for the 2020 Lite. Confirm retail generation, board, build and kernel together. No verified installation or recovery path, matching vendor components or DRM results are available for this unit. No flashable image is provided.
