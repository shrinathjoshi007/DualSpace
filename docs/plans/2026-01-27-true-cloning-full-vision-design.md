# True App Cloning — Full Vision Design

## Purpose

This design describes the full product vision for Dual Space to **clone apps** like [Multiple Accounts: Dual Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccounts&hl=en_IN), [2Accounts - Dual Apps Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccount&hl=en_IN), and [Dual App - Multiple Accounts](https://play.google.com/store/apps/details?id=com.app.hider.master.dual.app&hl=en_IN): each clone runs in an isolated environment, data does not mix between clones, and optional VIP adds limits, Security Lock, and Secret Zone. Implementation is phased: isolation first, then simplified journey, then VIP.

---

## Section 1: Product vision and phased outcomes

**Vision:** Dual Space allows users to clone apps so that each clone has its own data (separate accounts); “data from these accounts will never interfere.” Optional VIP adds unlimited clones, Security Lock, and Secret Zone.

**Phased outcomes:**

| Phase | Outcome |
|-------|--------|
| **Phase 2 – True isolation** | User creates a clone and opens it; the app runs inside a per-instance environment (container/virtualization). Each clone has its own storage; a second clone of the same app can use a different account. REQUIRE_SECURE_ENV and similar apps are detected and not offered. Notifications and FGS work for cloned apps. Current screens stay; only the launch path changes from system launch to launch-in-container. |
| **Phase 3 – Simplified journey** | Single Main hub (all clones in one list; tap = open, long-press = delete/options; FAB = Add Clone). One Add Clone screen (pick app + name + create → back to Main with Snackbar). Intro, InstanceCreated, and separate Instances screen removed or merged. Optional work/personal labels and grouping. |
| **Phase 4 – VIP** | Free tier: enforced clone limits (e.g. per-app and/or total). Premium: unlimited clones, Security Lock (PIN/pattern), Secret Zone (hide selected clones). Core cloning unchanged. |

**Out of scope:** Work profile or device-owner as primary cloning mechanism; root; supporting REQUIRE_SECURE_ENV apps.

---

## Section 2: Architecture and components

**Layers:**

- **UI:** Existing then simplified in Phase 3 (Splash, Home → Main, App selection → Add Clone, Create instance, Instance list, Settings, Error). ViewModels and Compose/XML remain; Phase 3 only merges screens and navigation.
- **Domain:** Use cases call a **CloneEngine** abstraction only; no use case depends on the container directly.
- **Clone / container layer (Phase 2):**  
  - **CloneEngine** (interface, already in codebase): `createEnvironment(instance)`, `launchInContainer(instanceId)`, `destroyEnvironment(instanceId)`. Implementations: **LegacyCloneEngine** (current system launch + per-instance dirs) and **VirtualizationCloneEngine** (or VA-based) that runs the app in a per-instance environment with redirected storage.  
  - **Instance storage:** **InstanceStorageLayout** defines `virtual/{packageName}/{instanceId}/{files|shared_prefs|databases|cache}`. The container uses this for path redirection.  
  - **Launch bridge:** Inside the virtualization implementation, the target app is loaded and its file/SharedPreferences/DB paths are redirected to the instance dir. No new public API beyond CloneEngine.
- **Data:** Room, InstanceRepository, AppRepository, CloneabilityChecker, InstanceLimitPolicy. Phase 4 uses policy for limits and VIP; no large schema change for Phase 2/3.

**Key components:**

| Component | Role |
|-----------|------|
| CloneEngine | Single abstraction for create env, launch clone, destroy env. Swappable (stub today → virtualization in Phase 2). |
| VirtualizationCloneEngine (Phase 2) | Implements CloneEngine by running the target app in a container with path redirection to InstanceStorageLayout. May wrap or integrate a VA-style solution. |
| InstanceLifecycleManager | Uses CloneEngine for open/delete. No API change; only engine implementation changes. |
| CloneabilityChecker | Excludes REQUIRE_SECURE_ENV and similar; no cloning attempt for unsupported apps. |

**Dependency direction:** UI → ViewModels → Use cases → CloneEngine / Repositories. CloneEngine is implemented in core/clone and injected (e.g. Hilt).

---

## Section 3: Data flow and error handling

**Create instance:** User picks app (cloneability checked) → enters name → CreateInstanceUseCase checks limit → AppCloner allocates id and creates dirs → InstanceRepository.insert → CloneEngine.createEnvironment (ensure layout or “install” into container). On failure (storage, limit, cloneability): return Result.failure; show user-facing message; do not crash.

**Open instance:** User taps Open → InstanceLifecycleManager.openInstance(instanceId) → get instance from repo; if RUNNING, no-op or bring to front → CloneEngine.launchInContainer(instanceId). If launch fails (e.g. app not available, container error): mark LIMITED/CORRUPTED if appropriate; show “App not available” or “Couldn’t open in isolated mode”; optionally offer “Open original app.” Start FGS and set RUNNING only after successful launch; if notification permission denied, still allow launch and skip FGS.

**Delete instance:** Only when STOPPED. If RUNNING, show “Close the app first to delete.” Otherwise: CloneEngine.destroyEnvironment(instanceId) (wipe dir / uninstall from container) → InstanceRepository.deleteInstance.

**Package replaced:** BroadcastReceiver for ACTION_PACKAGE_REPLACED; for packages we have instances for, mark those instances CORRUPTED and show or log a one-time warning.

**Battery/OEM:** Detection only (BatteryOptimizationHelper); show once-per-device warning; no auto-fix.

All use-case and UI entry points: catch exceptions, log, show user-facing message; never crash.

---

## Section 4: Testing

- **Unit:** CloneEngine implementations (stub returns success; virtualization impl tested with mocks or minimal target app). CreateInstanceUseCase, InstanceLifecycleManager (delete when RUNNING, open when already RUNNING). CloneabilityChecker, InstanceLimitPolicy.
- **Integration:** InstanceStorageLayout + InstanceStorageHelper (real dirs under test temp). Repository + Room for instance CRUD and runtime state.
- **Manual / device:** Create clone → open → use second account; verify data isolation with 2–3 apps (e.g. simple app, one with storage, one messaging). Verify REQUIRE_SECURE_ENV apps are not offered. Verify fallback message when container launch fails.
- **Regression:** Existing unit tests remain green; no removal of cloneability or limit checks.

---

## References

- [Multiple Accounts: Dual Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccounts&hl=en_IN)
- [2Accounts - Dual Apps Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccount&hl=en_IN)
- [Dual App - Multiple Accounts](https://play.google.com/store/apps/details?id=com.app.hider.master.dual.app&hl=en_IN)
- [docs/IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md](../IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md)
- [docs/PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md](../PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md)
