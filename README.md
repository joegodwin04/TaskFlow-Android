# TaskFlow Android

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Status](https://img.shields.io/badge/Status-In%20development-orange)](#development-status)

The native Android client for **TaskFlow**, a personal productivity app for organising work and tracking progress. It is built with Kotlin and Jetpack Compose and connects to the same Node.js/Express REST API as the TaskFlow web application.

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Backend integration](#backend-integration)
- [Getting started](#getting-started)
- [Development status](#development-status)
- [Related projects](#related-projects)
- [Author](#author)

## Features

The following were verified by building the debug app, installing it on a Pixel 8 emulator and smoke-testing it:

- **Guest login** to get into the app without an account
- **Backend connectivity** with the TaskFlow REST API
- **Home** dashboard
- **Tasks** screen
- **Goals** screen
- **Analytics** screen
- **Focus Timer** screen
- **Profile** screen

No critical crashes or ANRs (Application Not Responding errors) were observed during testing.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.0.21 |
| UI toolkit | Jetpack Compose |
| Build system | Gradle 8.13 |
| Android Gradle Plugin | 8.13.2 |
| Application ID | `com.joegodwin.taskflow` |
| Backend | Node.js / Express REST API |

## Backend integration

TaskFlow Android talks to the TaskFlow REST API over HTTPS. The same API serves the TaskFlow web app, so both clients work with the same data. The API base URL is defined in the app's source and build configuration, so it is not repeated in this README.

## Getting started

### Prerequisites

- Android Studio (a recent stable release)
- JDK 17 or newer
- Android SDK, installed through Android Studio
- An Android emulator or a physical device with USB debugging enabled

### Clone

```bash
git clone https://github.com/joegodwin04/TaskFlow-Android.git
cd TaskFlow-Android
```

### Run from Android Studio

1. Open the project folder in Android Studio.
2. Wait for the Gradle sync to finish. Android Studio generates a `local.properties` file that points to your SDK. It is machine-specific and is deliberately not committed.
3. Choose an emulator or device and click **Run**.

### Build from the command line

```bash
# Windows (PowerShell)
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Development status

TaskFlow Android is a working debug build and is still in active development.

- A debug build runs on the Pixel 8 emulator
- The screens listed under [Features](#features) have been smoke-tested
- No release or signed build has been published, and the app is not on the Play Store

## Related projects

- **TaskFlow Web:** the web version of the same product, in a separate codebase: <https://taskflow-productivity-one.vercel.app>

## Author

**Joe Godwin**
GitHub: [@joegodwin04](https://github.com/joegodwin04)

## License

No license has been specified yet. All rights reserved.
