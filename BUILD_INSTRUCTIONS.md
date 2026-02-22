# Dual Space - Build Instructions

## Prerequisites

1. **Android Studio**: Arctic Fox or later (recommended: Latest stable version)
2. **JDK**: 17 or later
3. **Android SDK**: 
   - Min SDK: 24 (Android 7.0)
   - Target SDK: 34 (Android 14)
   - Compile SDK: 34

## Build Steps

### 1. Open Project
```bash
# Open the project in Android Studio
# File → Open → Select DualSpace folder
```

### 2. Sync Gradle
- Android Studio will automatically prompt to sync
- Or: File → Sync Project with Gradle Files
- Wait for all dependencies to download

### 3. Build Project
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

### 4. Run Tests
```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

## Running on Device/Emulator

### Requirements for Testing
- **Physical Device** (recommended for Work Profile testing)
- **Android 7.0+** (API 24+)
- **Device Admin Permission** (will be requested during setup)

### Steps
1. Enable Developer Options on device
2. Enable USB Debugging
3. Connect device or start emulator
4. Click "Run" in Android Studio
5. Select device/emulator
6. App will install and launch

## Work Profile Setup

1. Launch the app
2. Complete onboarding (Splash → Intro → Permissions)
3. Enable Device Admin when prompted
4. Grant required permissions
5. Start creating app instances

## Known Limitations

1. **Work Profile API**: Requires Device Admin permission. Some devices may have restrictions.
2. **App Installation**: Installing apps in work profile requires the APK file. Some apps may not be installable.
3. **Battery Optimization**: Varies by OEM. Some devices may require manual setup.

## Troubleshooting

### Build Errors
- **Gradle Sync Failed**: Check internet connection, try "Invalidate Caches / Restart"
- **Dependency Issues**: Update Gradle wrapper, check repository URLs
- **Kotlin Version**: Ensure Kotlin 1.9+ is used

### Runtime Errors
- **Device Admin Not Working**: Check if device supports Work Profile API
- **App Installation Fails**: Verify app is installed on device, check permissions
- **Database Errors**: Clear app data and reinstall

## Production Build

1. Update version code and name in `build.gradle.kts`
2. Generate signing key
3. Configure signing in `build.gradle.kts`
4. Build release APK or AAB
5. Test thoroughly before distribution

## Testing Checklist

- [ ] Splash screen displays correctly
- [ ] Onboarding flow works
- [ ] Device Admin setup completes
- [ ] Permissions are requested properly
- [ ] Home dashboard loads instances
- [ ] App selection shows installed apps
- [ ] Instance creation works
- [ ] Instance launch works
- [ ] Instance stop works
- [ ] Instance delete works
- [ ] Settings screen displays correctly
- [ ] Error handling works
- [ ] Battery optimization detection works

## Next Steps

1. Add actual app icons (replace placeholders)
2. Test on multiple devices
3. Gather user feedback
4. Iterate on UI/UX
5. Add analytics (if needed)
6. Prepare for Play Store submission
