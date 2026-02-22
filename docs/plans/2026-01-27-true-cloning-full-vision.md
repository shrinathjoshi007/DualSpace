# True App Cloning (Full Vision) Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Evolve Dual Space so it can clone apps like Multiple Accounts / 2Accounts / Dual App: true isolation (Phase 2), simplified journey (Phase 3), and VIP features (Phase 4), implemented in that order.

**Architecture:** CloneEngine abstraction already exists; Phase 2 adds a VirtualizationCloneEngine (VA-style or in-house container) with path redirection to InstanceStorageLayout. Phase 3 merges screens to Main + Add Clone. Phase 4 adds limits, Security Lock, and Secret Zone. See [2026-01-27-true-cloning-full-vision-design.md](2026-01-27-true-cloning-full-vision-design.md).

**Tech Stack:** Kotlin, Android (SDK 24–34), Hilt, Room, Compose/XML, optional VirtualApp/LiteVM or in-house container for Phase 2.

---

## Phase 2: True isolation (virtualization)

### Task 2.1: Decide and document VA approach

**Files:**
- Create: `docs/plans/2026-01-27-virtualization-approach-decision.md`

**Step 1:** Document the choice: (a) integrate an open-source VirtualApp/LiteVM (or similar) as a library or module, or (b) in-house minimal container that loads the target APK and redirects paths. Include risks (OEM compatibility, Play Integrity, maintenance) and how REQUIRE_SECURE_ENV apps are excluded.

**Step 2:** Commit with message: `docs: document virtualization approach decision for Phase 2`

---

### Task 2.2: VirtualizationCloneEngine skeleton and DI

**Files:**
- Create: `app/src/main/java/com/dualspace/app/core/clone/VirtualizationCloneEngine.kt`
- Modify: `app/src/main/java/com/dualspace/app/core/di/AppModule.kt` (or clone module) to bind CloneEngine to VirtualizationCloneEngine when enabled, else LegacyCloneEngine

**Step 1:** Add `VirtualizationCloneEngine` implementing `CloneEngine`. Implement `createEnvironment` to ensure InstanceStorageLayout dirs exist (reuse InstanceStorageHelper). Implement `launchInContainer` to call current system launch (same as LegacyCloneEngine) as temporary behavior. Implement `destroyEnvironment` to delete instance dir via InstanceStorageHelper.

**Step 2:** Add a way to switch engine (e.g. BuildConfig flag or feature flag). Ensure existing tests still pass with LegacyCloneEngine.

**Step 3:** Run: `./gradlew :app:testDebugUnitTest` — existing CloneEngine-using tests must pass.

**Step 4:** Commit: `feat(phase2): add VirtualizationCloneEngine skeleton and DI switch`

---

### Task 2.3: Path redirection and launch in container (real implementation)

**Files:**
- Modify: `app/src/main/java/com/dualspace/app/core/clone/VirtualizationCloneEngine.kt`
- Reference: `app/src/main/java/com/dualspace/app/core/clone/InstanceStorageLayout.kt`

**Step 1:** Implement path redirection so that when the target app runs, its data dir (and if needed cache) resolve to `InstanceStorageLayout` for that instance. This depends on the VA approach: either use the VA’s hooking/context or implement a minimal in-process/process boundary that wraps Context or intercepts file paths.

**Step 2:** Implement `launchInContainer(instanceId)` to start the target app inside the container with the redirected storage (replace the temporary system-launch behavior). Ensure `createEnvironment` prepares whatever the container needs (e.g. copy/bind APK if the chosen VA requires it).

**Step 3:** Add fallback: if launch in container fails, mark instance as LIMITED or CORRUPTED and return Result.failure with a clear message; optionally expose “Open original app” from UI.

**Step 4:** Run unit tests; run manual test: create two clones of one app, open each, verify separate data (e.g. different login).

**Step 5:** Commit: `feat(phase2): implement launch in container with path redirection`

---

### Task 2.4: Notifications and FGS for cloned apps

**Files:**
- Modify: `app/src/main/java/com/dualspace/app/core/runtime/InstanceForegroundService.kt`
- Modify: `app/src/main/java/com/dualspace/app/core/runtime/InstanceLifecycleManager.kt` (already starts FGS on open; ensure it ties to container lifecycle if needed)

**Step 1:** Ensure FGS starts when launchInContainer succeeds and stops when user leaves clone or taps Stop. Notifications: ensure cloned app notifications are delivered; if possible, tag by instance (e.g. “WhatsApp (Work)”). May require notification listener or VA-specific handling depending on approach.

**Step 2:** Run tests and manual check: open clone, see FGS notification; leave clone or Stop, FGS stops.

**Step 3:** Commit: `feat(phase2): FGS and notifications for cloned apps`

---

### Task 2.5: Cloneability and fallback UX

**Files:**
- Modify: `app/src/main/java/com/dualspace/app/core/clone/CloneabilityChecker.kt` (if not already checking REQUIRE_SECURE_ENV)
- Modify: UI that shows “Open original app” or “Couldn’t open in isolated mode” when launch fails

**Step 1:** Ensure CloneabilityChecker detects REQUIRE_SECURE_ENV and any other “do not clone” flags; exclude these from clone offer and show clear message.

**Step 2:** When CloneEngine.launchInContainer fails, show user-facing message (e.g. “Couldn’t open in isolated mode. Open original app?”) and optionally start system launch.

**Step 3:** Commit: `feat(phase2): cloneability and fallback UX`

---

## Phase 3: Simplified journey

### Task 3.1: Main hub (single list of all clones)

**Files:**
- Create or refactor: `app/src/main/java/com/dualspace/app/presentation/ui/main/MainActivity.kt` (or refactor HomeActivity to Main)
- Modify: `app/src/main/java/com/dualspace/app/presentation/ui/home/HomeViewModel.kt` (or new MainViewModel) to load all instances via InstanceRepository.getAllInstances()

**Step 1:** One screen that lists all clones (grouped by app or flat). Tap = open clone (call InstanceLifecycleManager.openInstance). Long-press = context menu: Open, Delete. FAB or prominent “Add Clone” → navigates to Add Clone.

**Step 2:** Wire navigation: Splash → Main (or Splash → Intro (first run) → Main). Remove or redirect any navigation that used to go to separate InstancesActivity for a single app.

**Step 3:** Run and verify: open app → see all clones → tap opens clone, long-press shows delete.

**Step 4:** Commit: `feat(phase3): Main hub with all clones, open and delete`

---

### Task 3.2: Add Clone (one screen)

**Files:**
- Create: `app/src/main/java/com/dualspace/app/presentation/ui/addclone/AddCloneActivity.kt` (or Fragment) if not present
- Modify: app list + instance name + Create on one screen; on success finish to Main with Snackbar “Clone created. Tap to open.”

**Step 1:** Add Clone screen: (1) list of installable apps (from AppRepository.getInstalledApps; filter by CloneabilityChecker); (2) on select, show instance name field and Create button; (3) on Create call CreateInstanceUseCase; (4) on success finish with setResult and show Snackbar from Main; (5) on failure show Snackbar or inline error.

**Step 2:** Remove or deprecate navigation to CreateInstanceActivity and InstanceCreatedActivity from the main flow; deep links or legacy intents can still resolve to Main or Add Clone.

**Step 3:** Commit: `feat(phase3): Add Clone single screen, success to Main + Snackbar`

---

### Task 3.3: Remove or merge Intro, InstanceCreated, InstancesActivity

**Files:**
- Modify: `app/src/main/AndroidManifest.xml` (remove or keep activities as deprecated)
- Modify: navigation and intents so no flow goes to Intro (or merge into Splash), InstanceCreatedActivity (removed), InstancesActivity (removed; list is on Main)

**Step 1:** Splash: first run can show one-time “Get started” or 1 slide then set onboarding complete and go to Main; returning users go to Main. Remove InstanceCreatedActivity from flow. InstancesActivity: delete or make unreachable; clone list and per-app actions live on Main.

**Step 2:** Update any deep links (e.g. dualspace://instances?package=x) to open Main with optional filter.

**Step 3:** Commit: `feat(phase3): remove Intro/InstanceCreated/Instances from flow, Main is hub`

---

### Task 3.4: Optional labels (work/personal) and grouping

**Files:**
- Modify: `app/src/main/java/com/dualspace/app/data/model/Instance.kt` (label already exists)
- Modify: Main UI to show label if present and optionally group by label or app

**Step 1:** Allow assigning a label (e.g. Work, Personal) to an instance (DB and UI). Display label in Main list and optionally group by “Work” vs “Personal” or by app.

**Step 2:** Commit: `feat(phase3): optional instance labels and grouping on Main`

---

## Phase 4: VIP (limits, Security Lock, Secret Zone)

### Task 4.1: Enforce free-tier limits and paywall

**Files:**
- Modify: `app/src/main/java/com/dualspace/app/core/clone/InstanceLimitPolicy.kt` (already exists)
- Create or modify: paywall UI when limit reached; optional billing module

**Step 1:** Enforce max clones per app and/or max total for free tier in CreateInstanceUseCase (already wired). When limit reached, show clear message and optional “Upgrade” / paywall.

**Step 2:** Add in-app purchase or subscription for “unlimited”; when premium, InstanceLimitPolicy allows creation beyond free limit.

**Step 3:** Commit: `feat(phase4): enforce free limits and paywall for premium`

---

### Task 4.2: Security Lock (PIN/pattern)

**Files:**
- Create: lock screen activity or fragment; secure storage for PIN hash
- Modify: Splash or Main to check lock on launch; settings to set PIN/pattern

**Step 1:** On app launch (or when opening Main), if lock enabled, show lock screen; after correct PIN/pattern, proceed. Store PIN hash securely (e.g. AndroidX Security).

**Step 2:** Settings: enable/disable Security Lock, change PIN/pattern.

**Step 3:** Commit: `feat(phase4): Security Lock (PIN/pattern) for Dual Space`

---

### Task 4.3: Secret Zone (hide clones)

**Files:**
- Modify: Instance or new “hidden” flag; Main (or separate entry point) to show/hide Secret Zone clones
- Modify: access to Secret Zone (e.g. after Security Lock or gesture)

**Step 1:** Add way to mark clones as “in Secret Zone.” Secret Zone clones are hidden from main list until user enters PIN or gesture. Add/remove from Secret Zone from clone options.

**Step 2:** Commit: `feat(phase4): Secret Zone to hide selected clones`

---

### Task 4.4: Privacy policy and in-app disclosure

**Files:**
- Create or update: privacy policy (web or in-app)
- Modify: Settings or first-run to show “we do not collect or store personal information” and link to policy

**Step 1:** Align with reference apps: short in-app disclosure and link to full policy. No code change to cloning logic.

**Step 2:** Commit: `docs(phase4): privacy policy and in-app disclosure`

---

## Verification

- **Phase 2:** Create two clones of same app → open each → different accounts; REQUIRE_SECURE_ENV apps not offered; fallback message when container fails.
- **Phase 3:** Single Main list; Add Clone one screen; no Intro/InstanceCreated/Instances in flow.
- **Phase 4:** Free limit enforced; premium unlocks; Security Lock and Secret Zone work; privacy copy present.

---

## References

- Design: [2026-01-27-true-cloning-full-vision-design.md](2026-01-27-true-cloning-full-vision-design.md)
- [docs/IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md](../IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md)
- [docs/PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md](../PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md)
