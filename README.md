# Dual Space - Android App Cloning Utility

Dual Space is a native Android utility that lets you run a second instance of any app on one device (e.g. a second Facebook or WhatsApp account). It uses **one** Android work profile; all cloned app instances live in that single Dual Space.

## Features

- **One Dual Space**: A single second space on the device; no multiple profiles.
- **Clone apps**: List installed apps, pick one, create a clone. Each clone has its own data and account.
- **Instance management**: Open, stop, and delete clones. Delete is only allowed when the clone is closed (not running).
- **Minimal permissions**: Device Admin (one-time setup for Dual Space) and install capability; no QUERY_ALL_PACKAGES, storage, or notification required for the minimal flow.

## Technology Stack

- **Language**: Kotlin 1.9+
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: Clean Architecture with MVI pattern
- **Dependency Injection**: Hilt
- **Database**: Room
- **UI**: Compose + Material 3
- **Navigation**: Explicit Intents

## Project Structure

```
app/
├── data/           # Data layer (repositories, database, models)
├── domain/         # Domain layer (use cases, repository interfaces)
├── presentation/   # Presentation layer (UI, ViewModels)
└── core/           # Core utilities (DI, helpers, constants)
```

## Setup

1. Clone the repository.
2. Open in Android Studio.
3. Sync Gradle files.
4. Build: `./gradlew assembleDebug` (APK: `app/build/outputs/apk/debug/app-debug.apk`).
5. With a phone connected via USB and USB debugging enabled:  
   `adb install -r app/build/outputs/apk/debug/app-debug.apk`  
   then launch:  
   `adb shell am start -n com.dualspace.app/.presentation.ui.splash.SplashActivity`

## Permissions

- **Device Admin (profile owner)**: Required for creating and using the single work profile (Dual Space).
- **REQUEST_INSTALL_PACKAGES**: Used when installing a cloned app into the profile.
- App listing uses `<queries>` for launcher apps only (no QUERY_ALL_PACKAGES).

## Work Profile / Provisioning

This app uses **one** work profile. All cloned app instances run inside that profile with independent data storage.

On stock Android, creating the Dual Space may require either (a) **Device Owner** provisioning (e.g. during device setup), or (b) the user adding a work profile manually in Settings. The in-app flow uses Device Admin; `createAndManageUser` is a Device Owner API and may only succeed when the app is provisioned as Device Owner. See code comments in `WorkProfileManager` for details.

## License

Copyright 2026 - Dual Space
