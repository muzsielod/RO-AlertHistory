# RO-Alert History

A small Android shortcut for opening the phone's built-in RO-Alert / Cell Broadcast history.

## What it does

- The warning-triangle **!** app icon opens Android's native Cell Broadcast history.
- The optional home-screen widget shows the same warning symbol and opens the history with one tap.
- If a phone vendor has removed or restricted that activity, the app shows a fallback with a route to Android Settings.
- The app does **not** copy, store, parse, or transmit alert messages. It opens the device's own system history.

## Privacy and permissions

The app requests no permissions. It does not use the network, SMS, location, notification access, or storage. It only launches the system Cell Broadcast history activity.

Android restricts direct access to the Cell Broadcast database to privileged/system components and the default SMS app. This app deliberately avoids trying to bypass that restriction.

## Install and use

1. Install the APK.
2. Tap **RO-Alert History** to open the native alert list.
3. For home-screen access, long-press an empty area of the launcher, choose **Widgets**, find **RO-Alert History**, and place the widget.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow is included. It builds the debug APK on pushes to `main` and can also be started manually from **Actions → Build Android APK**. Download the `ro-alert-history-debug-apk` workflow artifact after a successful run.

## Compatibility note

The shortcut targets the AOSP Cell Broadcast history activity:

`com.android.cellbroadcastreceiver/com.android.cellbroadcastreceiver.CellBroadcastListActivity`

The Android Open Source Project declares this activity exported, and Google's CellBroadcast integration documentation identifies this exact component for linking to message history. Xiaomi/HyperOS builds can still differ by region or software release, so the first real-device test should be on the target Redmi phone. The fallback screen covers builds that do not expose the activity.

## License

GPL-2.0-or-later. See [COPYING](COPYING).
