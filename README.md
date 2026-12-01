<h1 align="center">TaskFlow Android</h1>

<p align="center">
  A native Android productivity app for organising tasks, goals and focus time,<br>
  built with Kotlin and Jetpack Compose on top of a Node.js REST API.
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Gradle-8.13-02303A?logo=gradle&logoColor=white">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white">
  <img alt="Status" src="https://img.shields.io/badge/Status-In%20development-orange">
</p>

---

## Overview

**TaskFlow** is a personal productivity product with two clients that share one backend:

- **TaskFlow Web** (React) in a separate repository
- **TaskFlow Android** (this repository), a native app written in Kotlin with Jetpack Compose

This repository contains the Android client. It talks to the TaskFlow REST API over HTTPS, so both clients work with the same user data.

## What this project demonstrates

- Building a **native Android UI with Jetpack Compose**
- Integrating a mobile client with a **real, deployed REST API**
- Working on one product across **multiple platforms** (web, mobile and backend)
- Shipping a working build and **smoke-testing it** on an emulator before release

## Features

All of the following were verified by building the debug app, installing it on a Pixel 8 emulator and smoke-testing it:

| Screen / capability | Status |
|---|---|
| Guest login | ✅ Working |
| Backend API connectivity | ✅ Working |
| Home dashboard | ✅ Smoke-tested |
| Tasks | ✅ Smoke-tested |
| Goals | ✅ Smoke-tested |
| Analytics | ✅ Smoke-tested |
| Focus timer | ✅ Tested |
| Profile | ✅ Smoke-tested |

No critical crashes or ANRs (Application Not Responding errors) were observed during testing.

<!--
SCREENSHOTS: after you add images to docs/screenshots/, delete this comment markers and keep the table.

## Screenshots

| Home | Tasks | Focus Timer | Goals |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="200"> | <img src="docs/screenshots/tasks.png" width="200"> | <img src="docs/screenshots/focus.png" width="200"> | <img src="docs/screenshots/goals.png" width="200"> |
-->

## How it works

### System architecture

TaskFlow has two clients, one API and one database.

```mermaid
flowchart LR
    subgraph Clients
        A["TaskFlow Android<br/>Kotlin + Jetpack Compose"]
        W["TaskFlow Web<br/>React + Vite"]
    end
    S["REST API<br/>Node.js + Express<br/>JWT authentication"]
    D[("PostgreSQL<br/>Neon")]
    A -->|"HTTPS / JSON"| S
    W -->|"HTTPS / JSON"| S
    S -->|"Sequelize ORM"| D
```

### Request flow

Every screen follows the same round trip.

```mermaid
sequenceDiagram
    participant U as User
    participant A as Android app (Compose UI)
    participant S as TaskFlow API (Express)
    participant D as PostgreSQL (Neon)
    U->>A: Interacts with a screen
    A->>S: HTTPS request (JSON)
    S->>D: Query via Sequelize
    D-->>S: Result
    S-->>A: JSON response
    A-->>U: UI updates
```

### User flow

```mermaid
flowchart TD
    L([App launch]) --> G[Guest login]
    G --> H[Home dashboard]
    H --> NAV{{"Bottom navigation"}}
    NAV --> T[Tasks]
    NAV --> F[Focus timer]
    NAV --> GO[Goals]
    NAV --> P[Profile]
```

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.0.21 |
| UI toolkit | Jetpack Compose |
| Build system | Gradle 8.13 with Android Gradle Plugin 8.13.2 |
| Application ID | `com.joegodwin.taskflow` |
| Backend | Node.js and Express REST API with JWT authentication |
| Database | PostgreSQL (Neon), accessed only through the API |

## Repository structure

```text
TaskFlow-Android/
├── app/                    # Android application module
│   └── src/main/           # Kotlin sources, Compose UI, resources, manifest
├── gradle/wrapper/         # Gradle wrapper, for reproducible builds
├── gradlew, gradlew.bat    # Wrapper scripts (Linux/macOS and Windows)
├── build.gradle(.kts)      # Root build configuration
├── settings.gradle(.kts)   # Module configuration
└── README.md
```

## Getting started

### Prerequisites

- Android Studio (recent stable release)
- JDK 17 or newer
- Android SDK, installed through Android Studio
- An emulator or a physical device with USB debugging enabled

### Run from Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/joegodwin04/TaskFlow-Android.git
   ```
2. Open the project folder in Android Studio and wait for Gradle sync to finish. Android Studio creates a `local.properties` file pointing at your SDK. It is machine-specific and deliberately not committed.
3. Choose an emulator or device and click **Run**.

### Build from the command line

```bash
# Windows (PowerShell)
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Backend integration

The app calls the TaskFlow REST API over HTTPS. The API base URL is defined in the app's source and build configuration, so it can change without this README changing. The same API serves the web client.

## Development status

TaskFlow Android is a **working debug build under active development**.

- ✅ Debug build running on a Pixel 8 emulator
- ✅ Core screens smoke-tested against the live API
- 🚧 Planned: UI/UX redesign with Light, Dark and System Default themes
- 🚧 Planned: release build and signing
- Not yet published to the Play Store

## Related projects

- **TaskFlow Web:** the web client for the same product, in a separate codebase: <https://taskflow-productivity-one.vercel.app>

## Author

**Joe Godwin**
[GitHub](https://github.com/joegodwin04) · [Portfolio](https://joe-godwin-portfolio.vercel.app/) · [LinkedIn](https://linkedin.com/in/joe-godwin-869858275)

## License

TaskFlow Android is an open-source project distributed under the **MIT License**.

Copyright © 2026 Joe Godwin.

The MIT License permits the use, modification, and distribution of this software, subject to its terms and conditions.

For complete licensing details, please refer to the [LICENSE](LICENSE) file included in this repository.
