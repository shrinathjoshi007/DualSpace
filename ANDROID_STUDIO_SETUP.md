# Dual Space - Android Studio Setup & End-to-End Testing Guide

## 📋 Prerequisites Checklist

Before starting, ensure you have:

- [ ] **Android Studio** (Hedgehog | 2023.1.1 or later recommended)
- [ ] **JDK 17 or later** (Android Studio includes this)
- [ ] **Android SDK** with:
  - API Level 34 (Android 14)
  - Build Tools 34.0.0
  - Android SDK Platform 34
- [ ] **Physical Android Device** (Android 7.0+ / API 24+) OR **Emulator** (for basic testing)
- [ ] **USB Cable** (for physical device)
- [ ] **Internet Connection** (for Gradle sync and dependency downloads)

---

## 🚀 Step 1: Open Project in Android Studio

### Option A: From Android Studio Welcome Screen

1. **Launch Android Studio**
2. Click **"Open"** or **"Open an Existing Project"**
3. Navigate to the **DualSpace** project folder
4. Select the folder and click **"OK"**

### Option B: From File Menu

1. **File → Open...**
2. Navigate to the **DualSpace** project folder
3. Select the folder and click **"OK"**

### What to Expect

- Android Studio will detect it's a Gradle project
- You'll see a notification: **"Gradle files have changed since last project sync"**
- Wait for the initial indexing to complete (may take 1-2 minutes)

---

## 🔄 Step 2: Sync Gradle Files

### Automatic Sync

Android Studio will automatically prompt you to sync. Click **"Sync Now"**.

### Manual Sync

If sync doesn't happen automatically:

1. **File → Sync Project with Gradle Files**
   - Or click the **elephant icon** in the toolbar
   - Or press **Ctrl+Shift+O** (Windows/Linux) or **Cmd+Shift+O** (Mac)

### What Happens During Sync

- Downloads all dependencies (may take 5-10 minutes on first sync)
- Configures build files
- Indexes project files
- Sets up Hilt, Room, Compose, etc.

### Troubleshooting Sync Issues

**If sync fails:**

1. **Check Internet Connection**
   - Gradle needs to download dependencies

2. **Invalidate Caches**
   - **File → Invalidate Caches...**
   - Check all options
   - Click **"Invalidate and Restart"**

3. **Check Gradle Version**
   - Open `gradle/wrapper/gradle-wrapper.properties`
   - Ensure Gradle version is compatible (should be 8.2+)

4. **Check JDK Version**
   - **File → Project Structure → SDK Location**
   - Ensure JDK is set to 17 or later

5. **Clean and Rebuild**
   ```bash
   ./gradlew clean
   ./gradlew build --refresh-dependencies
   ```

---

## 🏗️ Step 3: Build the Project

### Build from Android Studio

1. **Build → Make Project**
   - Or press **Ctrl+F9** (Windows/Linux) or **Cmd+F9** (Mac)

### Build from Terminal

```bash
# Navigate to project root
cd /path/to/DualSpace

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing config)
./gradlew assembleRelease
```

### Verify Build Success

- Check **Build** tab at bottom of Android Studio
- Should see: **"BUILD SUCCESSFUL"**
- APK location: `app/build/outputs/apk/debug/app-debug.apk`

### Common Build Errors

**Error: "SDK location not found"**
- **File → Project Structure → SDK Location**
- Set Android SDK location

**Error: "Kotlin version mismatch"**
- Check `build.gradle.kts` files
- Ensure Kotlin version is 1.9.20 or compatible

**Error: "Hilt not found"**
- Ensure Hilt plugin is applied in `build.gradle.kts`
- Sync Gradle again

---

## 📱 Step 4: Set Up Device/Emulator

### Option A: Physical Device (Recommended for Work Profile Testing)

1. **Enable Developer Options**
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times
   - You'll see: "You are now a developer!"

2. **Enable USB Debugging**
   - Go to **Settings → Developer Options**
   - Enable **USB Debugging**
   - Enable **Install via USB** (if available)

3. **Connect Device**
   - Connect via USB cable
   - On device: Tap **"Allow USB Debugging"** when prompted
   - Check **"Always allow from this computer"**

4. **Verify Connection**
   - In Android Studio: **View → Tool Windows → Device Manager**
   - Your device should appear
   - Or run: `adb devices` in terminal

### Option B: Android Emulator

1. **Open AVD Manager**
   - **Tools → Device Manager**
   - Or click **Device Manager** icon in toolbar

2. **Create Virtual Device**
   - Click **"Create Device"**
   - Select a device (e.g., **Pixel 6**)
   - Click **"Next"**

3. **Select System Image**
   - Choose **API Level 34** (Android 14) or **API Level 33** (Android 13)
   - Download if needed (click **Download**)
   - Click **"Next"**

4. **Configure AVD**
   - Name: "DualSpace_Test"
   - Click **"Finish"**

5. **Start Emulator**
   - Click **Play** button next to your AVD
   - Wait for emulator to boot (may take 1-2 minutes)

**Note:** Work Profile API may have limitations on emulators. Physical device is recommended.

---

## ▶️ Step 5: Run the App

### Run from Android Studio

1. **Select Device**
   - Click device dropdown at top toolbar
   - Select your device/emulator

2. **Run App**
   - Click **Run** button (green play icon)
   - Or press **Shift+F10** (Windows/Linux) or **Ctrl+R** (Mac)

3. **First Launch**
   - App will install on device
   - May take 30-60 seconds
   - App will launch automatically

### Run from Terminal

```bash
# Install and run
./gradlew installDebug
adb shell am start -n com.dualspace.app/.presentation.ui.splash.SplashActivity
```

---

## 🧪 Step 6: End-to-End Testing Guide

### Test Flow 1: First Launch & Onboarding

**Objective:** Verify complete onboarding flow

1. **Splash Screen**
   - [ ] App launches to Splash screen
   - [ ] Shows "Dual Space" title
   - [ ] Shows subtitle
   - [ ] Automatically navigates after 2-3 seconds

2. **Device Admin Check**
   - [ ] If Device Admin not enabled → Navigates to Device Admin Setup
   - [ ] If Device Admin enabled → Navigates to Intro or Home

3. **Device Admin Setup Screen**
   - [ ] Shows lock icon
   - [ ] Shows explanation text
   - [ ] Click **"Enable Device Admin"**
   - [ ] System dialog appears
   - [ ] Click **"Activate"**
   - [ ] Returns to app → Navigates to Intro

4. **Intro Screens (2 pages)**
   - [ ] Page 1: "Use multiple accounts on one phone"
   - [ ] Swipe or wait → Page 2: "Each instance runs independently"
   - [ ] **"Continue"** button appears on last page
   - [ ] Click **"Continue"** → Navigates to Permissions

5. **Permissions Screen**
   - [ ] Shows permission cards
   - [ ] Click **"Grant Permissions"**
   - [ ] System permission dialogs appear
   - [ ] Grant all permissions
   - [ ] Navigates to Home screen

**Expected Result:** Successfully completes onboarding and reaches Home screen

---

### Test Flow 2: Home Dashboard

**Objective:** Verify home screen displays correctly

1. **Home Screen Loads**
   - [ ] Shows loading indicator initially
   - [ ] Device info card appears (white pill on dark background)
   - [ ] Shows device name and info

2. **Overview Section**
   - [ ] Shows "Overview" title
   - [ ] Two progress cards:
     - [ ] "Active Apps" card with progress bar
     - [ ] "Total Instances" card with progress bar
   - [ ] Values display correctly (initially 0)

3. **My Dual Apps Section**
   - [ ] Shows "My Dual Apps" title
   - [ ] Shows "No dual apps yet" message (if no instances)
   - [ ] Or shows list of apps with instances

4. **Add Dual App Button**
   - [ ] Shows "Add Dual App" card with dashed border
   - [ ] Has plus icon
   - [ ] Click → Navigates to App Selection

**Expected Result:** Home screen displays all components correctly

---

### Test Flow 3: App Selection & Instance Creation

**Objective:** Create first app instance

1. **App Selection Screen**
   - [ ] Shows top bar with back button
   - [ ] Shows "Select App" title
   - [ ] Shows loading indicator
   - [ ] List of installed apps appears
   - [ ] Each app shows:
     - [ ] App icon
     - [ ] App name
     - [ ] Support badge (SUPPORTED/LIMITED/NOT_SUPPORTED)

2. **Select an App**
   - [ ] Tap an app with "SUPPORTED" badge
   - [ ] App card highlights (selected state)
   - [ ] Bottom button becomes enabled
   - [ ] Button shows "Create Dual App"

3. **Create Instance**
   - [ ] Click **"Create Dual App"**
   - [ ] Navigates to Create Instance screen
   - [ ] Shows top bar with back button
   - [ ] Shows "Create Instance" title

4. **Fill Instance Form**
   - [ ] Instance Name field is empty
   - [ ] Type instance name (e.g., "Work Account")
   - [ ] "Allow Notifications" toggle is ON
   - [ ] "Keep in Background" toggle is ON
   - [ ] "Create Instance" button is enabled

5. **Submit Form**
   - [ ] Click **"Create Instance"**
   - [ ] Button shows "Creating..." with spinner
   - [ ] After creation → Navigates to Instance Created screen

**Expected Result:** Successfully creates instance and navigates to success screen

---

### Test Flow 4: Instance Created & Launch

**Objective:** Verify instance creation success and launch

1. **Instance Created Screen**
   - [ ] Shows "Instance Created Successfully" message
   - [ ] Shows "Independent app instance is ready" subtitle
   - [ ] Shows **"Open App"** button
   - [ ] Shows **"Create Another Instance"** button

2. **Launch Instance**
   - [ ] Click **"Open App"**
   - [ ] Button shows loading spinner
   - [ ] Instance launches in work profile
   - [ ] App opens (may take a few seconds)
   - [ ] Returns to Instances screen

3. **Instances Screen**
   - [ ] Shows app name in top bar
   - [ ] Shows list of instances for that app
   - [ ] Instance card shows:
     - [ ] Instance name
     - [ ] Status badge (ACTIVE/STOPPED)
     - [ ] Last opened timestamp
     - [ ] Action buttons (Open, Stop, Delete)

**Expected Result:** Instance launches successfully and appears in instances list

---

### Test Flow 5: Instance Management

**Objective:** Test all instance operations

1. **View Instances**
   - [ ] From Home → Tap an app with instances
   - [ ] Navigates to Instances screen
   - [ ] Shows all instances for that app
   - [ ] Status badges are correct

2. **Open Instance**
   - [ ] Click **"Open"** button on an instance
   - [ ] Instance launches
   - [ ] Status changes to ACTIVE
   - [ ] Last opened timestamp updates

3. **Stop Instance**
   - [ ] Click **"Stop"** button on ACTIVE instance
   - [ ] Status changes to STOPPED
   - [ ] Snackbar shows "Instance stopped successfully"

4. **Delete Instance**
   - [ ] Click **"Delete"** button
   - [ ] Confirmation dialog appears
   - [ ] Click **"Delete"** in dialog
   - [ ] Instance is removed from list
   - [ ] Snackbar shows "Instance deleted successfully"

**Expected Result:** All instance operations work correctly

---

### Test Flow 6: Error Handling

**Objective:** Verify error handling and recovery

1. **Network/Data Errors**
   - [ ] Turn off internet (if applicable)
   - [ ] Try to load apps
   - [ ] Error message appears
   - [ ] Retry button works

2. **Empty States**
   - [ ] Home screen with no instances
   - [ ] Shows "No dual apps yet" message
   - [ ] Instances screen with no instances
   - [ ] Shows "No instances found" with refresh button

3. **Validation Errors**
   - [ ] Create Instance with empty name
   - [ ] Error message appears
   - [ ] Create Instance with very long name
   - [ ] Error message appears

4. **Battery Optimization**
   - [ ] Navigate to Error screen (if triggered)
   - [ ] Shows "App stopped by system" message
   - [ ] **"Fix Now"** button opens settings
   - [ ] **"Ignore"** button dismisses

**Expected Result:** All error scenarios handled gracefully

---

### Test Flow 7: Settings & System Info

**Objective:** Verify settings screen

1. **Navigate to Settings**
   - [ ] From Home → Open settings (if available)
   - [ ] Or navigate via menu

2. **Settings Screen**
   - [ ] Shows "Settings" title
   - [ ] System Compatibility card:
     - [ ] Shows OEM name
     - [ ] Shows battery optimization status
   - [ ] About & Privacy card:
     - [ ] Shows version name
     - [ ] Shows version code

**Expected Result:** Settings screen displays system information correctly

---

### Test Flow 8: State Restoration

**Objective:** Verify state survives configuration changes

1. **Rotate Device**
   - [ ] On Home screen → Rotate device
   - [ ] Screen rotates
   - [ ] Data persists (no reload)

2. **Background/Foreground**
   - [ ] Open app
   - [ ] Press Home button (background)
   - [ ] Return to app (foreground)
   - [ ] Data refreshes (onResume)

3. **Form State**
   - [ ] On Create Instance screen
   - [ ] Type instance name
   - [ ] Rotate device
   - [ ] Text persists (if using rememberSaveable)

**Expected Result:** State is preserved during configuration changes

---

### Test Flow 9: Deep Linking

**Objective:** Test deep link functionality

1. **Error Activity Deep Link**
   ```bash
   adb shell am start -a android.intent.action.VIEW -d "dualspace://error?type=battery"
   ```
   - [ ] ErrorActivity opens
   - [ ] Shows error information

2. **Instances Activity Deep Link**
   ```bash
   adb shell am start -a android.intent.action.VIEW -d "dualspace://instances?package=com.example.app"
   ```
   - [ ] InstancesActivity opens
   - [ ] Shows instances for specified package

**Expected Result:** Deep links navigate to correct screens

---

### Test Flow 10: Accessibility

**Objective:** Verify accessibility support

1. **Enable TalkBack**
   - [ ] Settings → Accessibility → TalkBack → ON

2. **Navigate App**
   - [ ] Swipe through screens
   - [ ] All buttons have content descriptions
   - [ ] All icons have descriptions
   - [ ] Text is readable

**Expected Result:** App is fully accessible with TalkBack

---

## 🐛 Troubleshooting Common Issues

### Issue: "Gradle sync failed"

**Solutions:**
1. Check internet connection
2. File → Invalidate Caches → Restart
3. Delete `.gradle` folder in project root
4. Sync again

### Issue: "Build failed - Hilt not found"

**Solutions:**
1. Ensure Hilt plugin is in `build.gradle.kts`
2. Sync Gradle
3. Clean project: **Build → Clean Project**
4. Rebuild: **Build → Rebuild Project**

### Issue: "App crashes on launch"

**Solutions:**
1. Check Logcat for error messages
2. Ensure Device Admin is enabled (if required)
3. Clear app data: **Settings → Apps → Dual Space → Clear Data**
4. Reinstall app

### Issue: "Work Profile not created"

**Solutions:**
1. Verify Device Admin is enabled
2. Check device supports Work Profile API
3. Some devices require additional setup
4. Check Logcat for specific errors

### Issue: "App icons not loading"

**Solutions:**
1. Check app has QUERY_ALL_PACKAGES permission
2. Verify PackageManager access
3. Check Logcat for permission errors

### Issue: "Database errors"

**Solutions:**
1. Clear app data
2. Uninstall and reinstall
3. Check Room database version
4. Verify migrations (if any)

---

## 📊 Testing Checklist Summary

### Core Functionality
- [ ] App launches successfully
- [ ] Onboarding flow completes
- [ ] Device Admin setup works
- [ ] Permissions are granted
- [ ] Home screen loads
- [ ] App selection works
- [ ] Instance creation works
- [ ] Instance launch works
- [ ] Instance stop works
- [ ] Instance delete works
- [ ] Settings screen works

### UI/UX
- [ ] All screens display correctly
- [ ] Navigation works smoothly
- [ ] Loading states appear
- [ ] Error messages are clear
- [ ] Empty states are handled
- [ ] Animations are smooth

### Performance
- [ ] App loads quickly
- [ ] No memory leaks (check with Profiler)
- [ ] Database queries are fast
- [ ] Images load efficiently

### Accessibility
- [ ] TalkBack support works
- [ ] Content descriptions present
- [ ] Text is readable
- [ ] Touch targets are adequate

### Edge Cases
- [ ] Works with no internet (if applicable)
- [ ] Handles missing permissions
- [ ] Handles invalid input
- [ ] Handles empty states
- [ ] Handles configuration changes

---

## 🎯 Quick Test Commands

### Build Commands
```bash
# Clean build
./gradlew clean

# Build debug
./gradlew assembleDebug

# Build and install
./gradlew installDebug

# Run tests
./gradlew test
```

### ADB Commands
```bash
# List devices
adb devices

# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Uninstall app
adb uninstall com.dualspace.app

# Clear app data
adb shell pm clear com.dualspace.app

# View logs
adb logcat | grep DualSpace

# Launch specific activity
adb shell am start -n com.dualspace.app/.presentation.ui.splash.SplashActivity
```

### Debug Commands
```bash
# Check app info
adb shell dumpsys package com.dualspace.app

# Check work profile
adb shell dumpsys device_policy

# Monitor memory
adb shell dumpsys meminfo com.dualspace.app
```

---

## ✅ Success Criteria

Your app is ready when:

1. ✅ **Builds successfully** without errors
2. ✅ **Installs** on device/emulator
3. ✅ **Launches** without crashes
4. ✅ **Onboarding** completes smoothly
5. ✅ **Instance creation** works
6. ✅ **Instance management** works (open, stop, delete)
7. ✅ **Error handling** works gracefully
8. ✅ **State restoration** works
9. ✅ **Accessibility** is supported
10. ✅ **Performance** is acceptable

---

## 📝 Next Steps After Testing

1. **Fix any bugs** found during testing
2. **Optimize performance** if needed
3. **Add analytics** (optional)
4. **Prepare for release**:
   - Update version code
   - Generate signing key
   - Configure ProGuard
   - Build release APK/AAB
5. **Submit to Play Store** (if applicable)

---

## 🆘 Need Help?

If you encounter issues:

1. Check **Logcat** for error messages
2. Review **Build** output for warnings
3. Check **Device Logs** for runtime errors
4. Verify all **prerequisites** are met
5. Review **troubleshooting** section above

---

**Happy Testing! 🚀**
