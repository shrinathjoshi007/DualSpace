# Detailed Plan: Virtualization (Option A) + Simplified User Journey

**Scope:** Option A (virtualization) for true app cloning; minimal screens; Phase 1 first, then Phase 2.

---

## Part A: Simplified User Journey

### Current flow (to simplify)

```
Splash → Intro (first run) → Home
         ↓
Home → [Add Dual App] → AppSelection → pick app → CreateInstance (name + toggles) → InstanceCreated (Open / Create another)
     → [Tap app row]  → InstancesActivity (list per app) → Open / Stop / Delete

Other: PermissionsActivity (not in main flow?), Settings, Error (deep link)
```

**Pain points:** Too many steps to create a clone (4 screens); separate Instances screen per app; InstanceCreated is a full screen for two buttons; Intro is an extra step.

---

### Target flow (minimal screens)

```
Splash (2–3s) ──first run──► Main (single hub)
     │                            │
     └──returning─────────────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    ▼             ▼             ▼
              [My Clones]   [Add Clone]   [Settings]
              list + open      │              (optional)
              long-press       │
              delete/options   ▼
                         AddClone (one screen)
                         • Pick app
                         • Instance name
                         • Create → back to Main + Snackbar
```

**Screens in the simplified app:**

| Screen | Purpose | Replaces / merges |
|--------|---------|-------------------|
| **Splash** | Branding + route (first run vs returning). Optional: one-time 1–2 slide “What is DualSpace” or skip. | Keep; optionally absorb Intro content. |
| **Main** | Single hub: list of all clones (grouped by app or flat), tap = open clone, long-press = delete/options, FAB = Add Clone. | Home + Instances combined. |
| **AddClone** | One screen: app list → select app → instance name (+ optional 1–2 toggles). Create → finish to Main with Snackbar. | AppSelection + CreateInstance + remove InstanceCreated. |
| **Settings** | Single screen: notifications, about, storage (optional). | Keep one activity. |
| **Permissions** | Only when needed (e.g. notification for FGS); can be dialog or one lightweight activity. | Keep minimal. |
| **Error** | Deep link / crash recovery; can be a dialog or small activity. | Keep minimal. |

**Removed or merged:**

| Current | Action |
|---------|--------|
| IntroActivity | Remove or merge into Splash (one-time “Get started” or 1 slide). |
| AppSelectionActivity | Merge into AddClone (first step = app list). |
| CreateInstanceActivity | Merge into AddClone (same screen: name + create). |
| InstanceCreatedActivity | Remove; on success → finish to Main + Snackbar “Clone created. Tap to open.” |
| InstancesActivity | Remove; Main shows all clones (with grouping by app if needed). |

---

### User stories (simplified)

1. **First open:** Splash → Main (empty list). Optional: short “Create your first clone” hint.
2. **Create clone:** Main → Add Clone → pick app → enter name → Create → back to Main, Snackbar, new clone in list.
3. **Open clone:** Main → tap clone → app opens (Phase 1: same app; Phase 2: in container).
4. **Delete clone:** Main → long-press clone → Delete → confirm → removed from list.
5. **Settings:** Main → menu/icon → Settings (notifications, about).

---

## Part B: Phase 1 – Detailed Plan (Foundation)

**Goal:** Simplified journey + cloneability + storage layout + limits + Android 14/15/16. No virtualization yet; launch still “same app” but flow and data model ready for Phase 2.

### Phase 1.1 – Simplify screens and navigation

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.1.1 | **Single Main screen** | One activity that shows all clones (not per-app). List or grouped list by app; each item: icon, app name, instance name, status (Running/Stopped). Tap = open, long-press = context menu (Open, Delete). FAB or prominent “Add Clone”. | `MainActivity` (rename/refactor from Home); single source of truth = `getAllInstances()`. |
| P1.1.2 | **Merge Add Clone into one screen** | One activity/fragment: (1) List of installable apps (current AppSelection list), (2) On select → same screen shows name field + Create. No navigation to CreateInstance or InstanceCreated. On success → `setResult` + finish; Main shows Snackbar. | `AddCloneActivity` or `AddCloneFragment`; remove `CreateInstanceActivity`, `InstanceCreatedActivity`. |
| P1.1.3 | **Remove Intro or fold into Splash** | If onboarding needed: show one “Get started” or single slide on first launch from Splash, then set onboarding complete and go to Main. Else: Splash → Main only. | Splash logic; delete or stub `IntroActivity`. |
| P1.1.4 | **Remove InstancesActivity** | All clone actions (open, delete) from Main. Deep link `dualspace://instances?package=x` can open Main with optional filter. | Remove `InstancesActivity`; update manifest and any links. |
| P1.1.5 | **Navigation and back stack** | Add Clone: start for result; Main: single task or clear top so back from Add Clone returns to Main. No deep back stack. | Intent flags; test back behaviour. |

**Exit criteria (P1.1):** User can do first launch → Main → Add Clone (one screen) → Create → back to Main with Snackbar; open/delete from Main only.

---

### Phase 1.2 – Cloneability (REQUIRE_SECURE_ENV and co.)

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.2.1 | **CloneabilityChecker** | New component: given `packageName`, return whether the app can be cloned (e.g. check manifest for `REQUIRE_SECURE_ENV`, or other flags that imply no clone). Use `PackageManager.getPackageInfo` / manifest parsing. | `core.clone.CloneabilityChecker`; interface `fun canClone(packageName: String): Boolean` or `CloneabilityResult`. |
| P1.2.2 | **Integrate in Add Clone** | In app list: grey out or hide non-clonable apps; or show with “Cannot clone” and no select. When user selects a non-clonable app, show a short message (e.g. “This app cannot be cloned for security reasons”). | Filter or badge in AddClone UI; string resources. |
| P1.2.3 | **Document and test** | List 2–3 known packages that declare REQUIRE_SECURE_ENV; unit test or manual test that they are marked not clonable. | Doc or test; optional unit test. |

**Exit criteria (P1.2):** Non-clonable apps are detected and not offered (or shown as unavailable) in Add Clone.

---

### Phase 1.3 – Instance storage layout (canonical)

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.3.1 | **InstanceStorageLayout** | Define canonical layout under app files, e.g. `virtual/<packageName>/<instanceId>/` with subdirs: `files/`, `shared_prefs/`, `databases/`, `cache/`. One place (constant or small class) that returns `File` for each. | `core.clone.InstanceStorageLayout`; used by `InstanceStorageHelper`. |
| P1.3.2 | **InstanceStorageHelper alignment** | Ensure `getOrCreateInstanceDir` and any other helpers create/use the canonical subdirs so Phase 2 redirection can rely on them. Migrate existing `virtual/<pkg>/<id>` if current structure differs. | Updated `InstanceStorageHelper`; migration if needed. |
| P1.3.3 | **Per-instance dirs on create** | When creating an instance (CreateInstanceUseCase / AppCloner), create the full layout (e.g. files, shared_prefs, databases, cache) so container can bind immediately in Phase 2. | Called from `cloneApp()` or CreateInstanceUseCase. |

**Exit criteria (P1.3):** Every new instance has a well-defined directory layout; code uses `InstanceStorageLayout` everywhere.

---

### Phase 1.4 – Instance limit (free tier)

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.4.1 | **InstanceLimitPolicy** | Configurable: max instances per app (e.g. 2) and/or max total (e.g. 5) for free. Interface + impl; read from BuildConfig or remote config later. | `core.clone.InstanceLimitPolicy`; e.g. `fun canCreateClone(packageName: String): Boolean`, `fun remainingSlots(packageName: String): Int`. |
| P1.4.2 | **Enforce in create flow** | Before creating clone, check `canCreateClone(packageName)`; if false, return error (e.g. “Limit reached. Upgrade for more clones.”) and show in Add Clone UI. | CreateInstanceUseCase or AddClone VM; string; optional “Upgrade” button. |
| P1.4.3 | **UI feedback** | In Add Clone, when listing apps, show “1/2 clones” or “2/2 clones” per app; disable Create when limit reached. | AddClone screen. |

**Exit criteria (P1.4):** Free-tier limit enforced; user sees clear message when limit reached.

---

### Phase 1.5 – Android 14/15/16 and stability

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.5.1 | **Compile and run on SDK 34/35** | Ensure `compileSdk`/`targetSdk` at least 34; fix any deprecations (e.g. notification channels, foreground service types). | `build.gradle`; no deprecation warnings in critical paths. |
| P1.5.2 | **Foreground service** | Confirm FGS is used only when a clone is “in use” (or as per current design); use correct `foregroundServiceType` and permission. | InstanceForegroundService; manifest. |
| P1.5.3 | **Notifications** | POST_NOTIFICATIONS requested at runtime on 13+; channels created; no crash on 14/15/16. | Permission flow; notification helper. |
| P1.5.4 | **Changelog note** | Document “Support Android 14, 15, 16” and “Discontinued support for cloning apps that require secure environment” (aligned with reference). | Strings or in-app “What’s new”. |

**Exit criteria (P1.5):** App runs on Android 14, 15, 16; no regressions; store-ready messaging.

---

### Phase 1.6 – UX copy and minimal “space” placeholder

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P1.6.1 | **Strings** | Replace “instance” with “clone” in user-facing strings where appropriate; add “Clone app”, “Multiple accounts”, “Your clones”. Optional: “Data from each clone stays separate” (promise for Phase 2). | `strings.xml` (and any Compose strings). |
| P1.6.2 | **Optional label/space** | Add optional `label` or `space` field to `Instance` (e.g. “Work”, “Personal”). DB migration; show in Main list if present. No full “Spaces” feature yet. | `Instance`/`InstanceEntity`; migration; Main list item subtitle. |

**Exit criteria (P1.6):** Copy aligned with reference; optional label stored and shown.

---

### Phase 1 – Summary checklist

- [ ] P1.1: Main = single hub; Add Clone = one screen; Intro/Instances/CreateInstance/InstanceCreated removed or merged.
- [ ] P1.2: CloneabilityChecker; non-clonable apps excluded or marked in Add Clone.
- [ ] P1.3: InstanceStorageLayout canonical; InstanceStorageHelper and create flow use it.
- [ ] P1.4: InstanceLimitPolicy; enforced in create; UI shows limits.
- [ ] P1.5: Android 14/15/16; FGS and notifications correct.
- [ ] P1.6: Strings and optional label field.

---

## Part C: Phase 2 – Detailed Plan (Virtualization core)

**Goal:** Run the target app inside a per-instance environment so it uses instance-specific storage (separate accounts). Option A: virtualization/container.

### Phase 2.1 – CloneEngine interface and stub

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P2.1.1 | **CloneEngine interface** | Define interface, e.g. `createEnvironment(instance: Instance): Result<Unit>`, `launchInContainer(instanceId: String): Result<Unit>`, `destroyEnvironment(instanceId: String): Result<Unit>`. | `core.clone.CloneEngine` (interface). |
| P2.1.2 | **Stub implementation** | Default implementation: `createEnvironment` = ensure storage layout dirs exist (already done in P1.3); `launchInContainer` = current behaviour (launch via `getLaunchIntentForPackage` + NEW_TASK); `destroyEnvironment` = delete storage dir. | `DefaultCloneEngine` or `LegacyCloneEngine`; injectable. |
| P2.1.3 | **Wire into CreateInstance and Launch** | CreateInstanceUseCase: after creating Instance and inserting into DB, call `CloneEngine.createEnvironment(instance)`. InstanceLifecycleManager (or equivalent): replace direct `appCloner.launchInstance` with `CloneEngine.launchInContainer(instanceId)`. | Use cases and runtime use CloneEngine. |

**Exit criteria (P2.1):** App behaves as today but all create/launch/destroy go through CloneEngine; ready to swap implementation.

---

### Phase 2.2 – Virtualization implementation (container)

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P2.2.1 | **Choose VA approach** | Option (a) Integrate open-source VirtualApp (or LiteVM) as library/module; Option (b) In-house minimal container that loads target APK in a separate process and redirects paths. Document choice and risks. | Decision doc; dependency or new module. |
| P2.2.2 | **Path redirection** | Ensure target app’s data dir (and if needed cache, external) resolve to `InstanceStorageLayout` for that instance. Depends on VA: hook file open, or wrap Context.getFilesDir() etc. in a custom Context. | Redirection layer; tests with a simple test app. |
| P2.2.3 | **Launch in container** | When user taps “Open” on a clone: start the target app inside the container (VA or in-house) so it runs with redirected storage. One clone = one account; another clone = different storage = different account. | `VirtualizationCloneEngine` or VA integration; replaces stub in P2.1.2 for launch. |
| P2.2.4 | **Create environment (Phase 2)** | If VA requires “installing” the APK into the container, `createEnvironment` should do that (copy/bind APK for that instance). If VA uses one shared install + per-instance data, createEnvironment may only ensure dirs. | Implement createEnvironment in virtualization engine. |
| P2.2.5 | **Compatibility and fallback** | If launch in container fails (unsupported app, OEM quirk), mark instance as LIMITED or CORRUPTED; fallback to “Open original app” with message “This clone couldn’t be opened in isolated mode. Opening main app.” | Error handling; user-facing strings. |

**Exit criteria (P2.2):** User can create a clone and open it; clone uses isolated storage; second clone of same app can use a different account.

---

### Phase 2.3 – Notifications and FGS

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P2.3.1 | **Notification for cloned app** | When clone is running, ensure notifications from that app (if any) are shown and ideally tagged (e.g. “WhatsApp (Work)”). May require notification listener or VA-specific handling. | Notification handling; optional per-instance channel. |
| P2.3.2 | **Foreground service** | Keep FGS when user is “using” a clone so the clone is not killed by OEM. Start FGS when launch in container succeeds; stop when user leaves clone or taps Stop. | InstanceForegroundService; tie to container lifecycle. |

**Exit criteria (P2.3):** Notifications work for cloned apps; FGS aligns with clone in use.

---

### Phase 2.4 – Testing and hardening

| Task ID | Task | Details | Deliverables |
|---------|------|---------|--------------|
| P2.4.1 | **Test apps** | Test with 2–3 real apps (e.g. one simple app, one with storage, one messaging) to verify isolation and no cross-account data. | Test matrix; known-good list. |
| P2.4.2 | **REQUIRE_SECURE_ENV** | Ensure Phase 1 cloneability is respected; do not attempt to run these in container. | No change to P1.2; regression test. |
| P2.4.3 | **Documentation** | Update IMPLEMENTATION_PLAN and this doc with “Virtualization (Option A) in place”; list supported Android versions and known limitations. | Docs updated. |

**Exit criteria (P2.4):** Isolation verified; docs updated.

---

### Phase 2 – Summary checklist

- [ ] P2.1: CloneEngine interface; stub impl; create/launch/destroy wired.
- [ ] P2.2: Virtualization impl (VA or in-house); path redirection; launch in container; fallback.
- [ ] P2.3: Notifications and FGS for clones.
- [ ] P2.4: Tests and docs.

---

## Part D: File and module map (simplified journey + Phase 1/2)

### Screens (after simplification)

| Screen | Activity / Fragment | Notes |
|--------|---------------------|--------|
| Splash | `SplashActivity` | Keep; optional first-run slide. |
| Main | `MainActivity` (refactor from Home) | All clones; open; long-press delete; FAB Add Clone. |
| Add Clone | `AddCloneActivity` or `AddCloneFragment` | App list + name + Create; one screen. |
| Settings | `SettingsActivity` | Keep. |
| Permissions | `PermissionsActivity` or dialog | When needed. |
| Error | `ErrorActivity` or dialog | Deep link / error. |

### Removed or deprecated

- `IntroActivity` – remove or merge into Splash.
- `AppSelectionActivity` – merged into AddClone.
- `CreateInstanceActivity` – merged into AddClone.
- `InstanceCreatedActivity` – removed; Snackbar from Main.
- `InstancesActivity` – removed; Main shows all.

### New / moved components (Phase 1)

- `core.clone.CloneabilityChecker`
- `core.clone.InstanceStorageLayout`
- `core.clone.InstanceLimitPolicy`
- `Instance` / `InstanceEntity`: optional `label` / `space`

### New / extended (Phase 2)

- `core.clone.CloneEngine` (interface)
- `core.clone.DefaultCloneEngine` or `LegacyCloneEngine` (stub)
- `core.clone.VirtualizationCloneEngine` or VA module (real container)
- Path redirection layer (inside VA or clone module)

---

## Part E: Implementation order (recommended)

**Phase 1 (do first):**

1. P1.1 – Simplify journey (Main + Add Clone; remove/merge screens).
2. P1.2 – CloneabilityChecker and Add Clone integration.
3. P1.3 – InstanceStorageLayout and InstanceStorageHelper.
4. P1.4 – InstanceLimitPolicy and enforce in create.
5. P1.5 – Android 14/15/16 and FGS/notifications.
6. P1.6 – Strings and optional label.

**Phase 2 (after Phase 1):**

1. P2.1 – CloneEngine interface + stub + wire create/launch/destroy.
2. P2.2 – Virtualization implementation (VA or in-house); path redirection; launch in container.
3. P2.3 – Notifications and FGS for clones.
4. P2.4 – Testing and docs.

---

*Plan version: 1.0 — Option A (virtualization), simplified user journey, Phase 1 then Phase 2.*
