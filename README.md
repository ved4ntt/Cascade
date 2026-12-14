# Cascade

A custom Android notification shade and control center, built with Jetpack Compose and styled after Samsung's One UI. It replaces the system shade with its own overlay, using [Shizuku](https://github.com/RikkaApps/Shizuku) for status-bar control. No root needed.

## Highlights

- One UI-style quick settings, notification list, media player and control panel editor
- Pull-down from the status bar, with an adjustable swipe zone and an optional gap over the camera
- Optional strict block of the system's own shade (through Shizuku)
- Payment-safe mode: while a payment or banking app is open, Cascade takes its overlay windows down and, with Shizuku running, switches its accessibility service off until you leave the app

## Requirements

- Android 10 or newer
- [Shizuku](https://github.com/RikkaApps/Shizuku) running (ADB or root) for status-bar suppression and tile control
- Notification access and "Display over other apps" granted

## Building

Requires JDK 21 and the Android SDK.

```bash
./gradlew assembleDebug
```

## Privacy

Cascade has no analytics, ads or trackers. The only network request it can make is the optional update check against the GitHub releases of the repository it was built from.

## License and credits

Apache License 2.0, see [LICENSE](LICENSE) and [NOTICE](NOTICE). Cascade is a modified version of SuperShade by thejaustin.
