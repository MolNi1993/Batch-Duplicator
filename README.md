<p align="center">
  <img src="docs/icon.png" width="112" alt="Batch Duplicator app icon">
</p>

<h1 align="center">Batch Duplicator</h1>

<p align="center">
  <b>Copy folders and files into many destination folders at once – offline.</b><br>
  Multiple destinations · Tick folders · Background copying · 11 languages
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="No internet permission" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Batch Duplicator copies whole folders (with all subfolders) and individual files into **any number of destination folders in one run**. It uses Android's Storage Access Framework, so it works with internal storage, SD cards, USB drives and document providers – without the broad “all files” permission. On the phone the app is called **Duplicator**.

**Download:** the APK is on the [Releases page](../../releases/latest). Requires Android 7.0 or later.

## Screenshots

<p align="center">
  <img src="docs/screenshots/en/1_language.png" width="250" alt="First start: choose the language">
  <img src="docs/screenshots/en/2_main.png" width="250" alt="Copying into two destinations">
  <img src="docs/screenshots/en/3_settings.png" width="250" alt="Settings: language and debug log">
</p>

## Features

- **Tick folders instead of picking them one by one** – grant access to a base folder once, then tick as many folders as you like on any level (“Open”, “One level up”, “All here”, “None”). A ticked subfolder is copied on its own, not the whole base folder.
- **Many destinations in one run** – everything is copied into every destination. “All here” takes all subfolders of a folder as destinations in one tap.
- **Name conflicts:** overwrite, skip or rename (keep both).
- **Progress** with percentage, elapsed time and estimated remaining time – in the app and in the notification.
- **Keeps working in the background** as a foreground service. If Android 15+ ends the run at its 6-hour limit, the run stops cleanly; start again with “Skip” to continue.
- **11 languages:** English, German, Mandarin Chinese, Hindi, Spanish, French, Arabic, Bengali, Portuguese, Russian, Urdu (right-to-left supported). Chosen on first start, changeable in Settings.
- **Debug log (.txt):** active for the first 24 hours after installation, then for the first minute after each start. In Settings: start logging now, set the minutes after each start (1–525600) or log permanently. View, share, save or delete logs from the menu – nothing is sent anywhere.
- **Reset** and **Exit** buttons always visible at the bottom.
- No internet permission, no ads, no tracking, no cloud backup of app data.

## How to use

1. Tap **Choose folders** and grant access to a base folder; tick the folders to copy (or tap **Add files**).
2. Tap **Choose destination folders**, grant access and tick one or more destinations.
3. Pick the options (subfolder, name conflicts) and tap **Start copying**.

## Build from source

Requirements: Android Studio or JDK 17+ with the Android SDK (platform 35).

```bash
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
./gradlew testReleaseUnitTest
```

Without further setup the release build is signed with your local debug key. To sign with your own key, create `signing.properties` in the project folder (ignored by git) with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

UI texts are generated from `tools/strings_data.py` (`python3 tools/gen_strings.py app/src/main/res`).

## Technical details

Kotlin, Views + Material 3, minSdk 24 (Android 7.0), targetSdk 35. 20 automated tests (JUnit + Robolectric).

## License

Apache License 2.0 – see [LICENSE](LICENSE).
