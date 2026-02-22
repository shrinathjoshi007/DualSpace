# Implementation Plan: DualSpace → Multiple-Accounts-Style App

**Target reference:** [Multiple Accounts: Dual Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccounts) (Play Store)  
**Objective:** Evolve DualSpace so each “instance” has **isolated data** (separate logins, no cross-account interference), with UX and feature set aligned to the reference app.

---

## 1. Executive Summary

| Aspect | Current DualSpace | Target (Multiple Accounts–style) |
|--------|-------------------|----------------------------------|
| **What “instance” means** | DB record + empty folder; launch = same app | **Cloned environment**: separate data per instance, different accounts in same app |
| **Data isolation** | None (one app = one data set) | **Full**: “Data from these accounts will never interfere with the others” |
| **Use cases** | Organise / track “instances” only | Dual WhatsApp/Facebook/Instagram, work vs personal, multiple game accounts |
| **Launch** | `getLaunchIntentForPackage` + startActivity | Launch app **inside** a per-instance environment so it uses instance-specific storage |
| **Platform support** | General | Explicit support for Android 14, 15, 16; handle `REQUIRE_SECURE_ENV` and similar restrictions |

---

## 2. Feature Parity Matrix (Reference App vs Our Plan)

| Feature | Reference app | Current DualSpace | Planned |
|--------|---------------|-------------------|--------|
| Clone social/messaging apps (WhatsApp, FB, Instagram, etc.) | ✓ | ✗ (same app) | ✓ Phase 2+ |
| Clone games (FreeFire, ML, etc.) | ✓ | ✗ | ✓ Phase 2+ |
| Multiple accounts, data never interfere | ✓ | ✗ | ✓ Core goal |
| Work / personal dual spaces | ✓ | ✗ | ✓ Phase 3 (spaces/labels) |
| Unlimited clones (same app) | VIP | N/A | Phase 4 (limits + premium) |
| Security Lock (PIN/pattern) | VIP | ✗ | Phase 4 |
| Secret Zone (hide clones) | VIP | ✗ | Phase 4 |
| Stable on Android 14/15/16 | ✓ | ✓ | ✓ All phases |
| Notifications for all cloned accounts | ✓ | Partial | ✓ Phase 2 |
| Support for broad range of apps | ✓ | ✗ | ✓ Phase 2 (compatibility layer) |
| Skip cloning for REQUIRE_SECURE_ENV apps | ✓ | N/A | ✓ Phase 1 (detection + UX) |

---

## 3. Technical Approaches for True Cloning

To get **separate logins per instance**, the cloned app must see **different storage and identity** per instance. Two main options:

### Option A: Virtualisation / Container (recommended for parity)

- **Idea:** Run the target app inside a **virtual environment** that redirects:
  - File I/O (internal/external storage, app-specific dirs)
  - SharedPreferences / DataStore
  - (Where feasible) DB paths, cache dirs, etc.
- **Result:** One “clone” = one virtual environment = one set of data = one account; another clone = different data = different account.
- **Typical implementation:** A “container” process (or in-process loader) that:
  - Loads the target APK (or reuses the installed app with redirected context).
  - Hooks or replaces path resolution so `/data/data/<pkg>/` and similar resolve to `.../virtual/<pkg>/<instanceId>/...`.
- **Pros:** No second user/profile; single launcher UX; supports “unlimited” clones per app; matches how many commercial dual-space apps work.  
- **Cons:** High complexity; compatibility and maintenance (Android version, OEM, SafetyNet/Play Integrity); some apps (e.g. REQUIRE_SECURE_ENV, strong integrity checks) cannot be cloned and must be detected and excluded.

### Option B: Android Work Profile (or secondary user)

- **Idea:** Use **Managed Profile** (or secondary user); install the same app in the profile. Profile has separate storage → two installs = two accounts.
- **Pros:** No hooking; uses official APIs; good isolation.  
- **Cons:** Profile setup/onboarding; user sees “work” profile; not all devices support it; only “one extra” full environment unless you add more users (heavy UX).  
- **Use case:** Good for “one work + one personal” rather than “many clones of the same app.”

**Recommendation:** Aim for **Option A (virtualisation)** as the core engine to match Multiple Accounts (multiple clones, same app, isolated data). Option B can be a later “simple dual space” mode if needed.

---

## 4. High-Level Architecture (Target)

```
┌─────────────────────────────────────────────────────────────────┐
│  UI Layer (existing, extended)                                   │
│  Splash → Intro → Home → App Selection → Create Instance →       │
│  Instance list → [Launch into container]                         │
└─────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────┐
│  Domain / Use cases (extend)                                     │
│  CreateInstance, StartInstance, StopInstance, DeleteInstance,   │
│  + CloneEngine.createClone(), CloneEngine.launchInContainer()   │
└─────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────┐
│  NEW: Clone / Container layer                                   │
│  • CloneEngine: create environment, install/copy APK or bind     │
│  • InstanceContainer: per-instance storage, env config          │
│  • LaunchBridge: start target app in container (VA or PM)       │
└─────────────────────────────────────────────────────────────────┘
                                    │
                    ┌───────────────┴───────────────┐
                    ▼                               ▼
┌──────────────────────────────┐   ┌──────────────────────────────┐
│  Virtualisation path (Phase 2)│   │  Work profile path (optional)│
│  • VirtualApp / VA-like core  │   │  • DevicePolicyManager       │
│  • Path redirection           │   │  • Work profile provisioning │
│  • Per-instance storage       │   │  • Install in profile        │
└──────────────────────────────┘   └──────────────────────────────┘
```

---

## 5. Phased Implementation Plan

### Phase 1: Foundation and compatibility (no cloning yet)

**Goal:** Harden current app, align UX with reference, and prepare for cloning (detection, limits, storage layout).

| # | Task | Description | Deliverables |
|---|------|-------------|-------------|
| 1.1 | **REQUIRE_SECURE_ENV and cloneability** | Detect apps that declare REQUIRE_SECURE_ENV or similar; mark as “not clonable” and do not offer clone or show a clear message. | `CloneabilityChecker`; filter in App Selection; strings for “Cannot clone this app”. |
| 1.2 | **Instance storage layout** | Define and implement a single layout for per-instance data (e.g. `virtual/<packageName>/<instanceId>/` with subdirs: files, shared_prefs, databases, cache). Use it for any future redirection. | `InstanceStorageLayout`; migrate/create dirs in `InstanceStorageHelper`. |
| 1.3 | **Instance limit (free tier)** | Configurable limit (e.g. 2 instances per app for free); enforce in CreateInstance flow and show upgrade prompt for VIP. | `InstanceLimitPolicy`; checks in CreateInstanceUseCase; UI copy. |
| 1.4 | **Android 14/15/16 compatibility** | Run and test on SDK 34/35; fix foreground service, notifications, and any deprecated APIs. | Verified on 14/15/16; no regressions. |
| 1.5 | **UX copy and flows** | Align strings and flows with reference: “Clone app”, “Multiple accounts”, “Data never interfere” (as promise for later), work/personal labels placeholder. | Updated strings; optional “Space” or “Label” field on instance (DB + UI). |

**Exit criteria:** App runs on 14/15/16; cloneability is checked; instance storage layout is fixed; free limit is enforced; UX messaging is aligned.

---

### Phase 2: Virtualisation core (true cloning)

**Goal:** Introduce a clone engine that creates per-instance environments and launches the target app so it uses instance-specific storage (separate accounts).

| # | Task | Description | Deliverables |
|---|------|-------------|-------------|
| 2.1 | **Clone engine interface** | Define `CloneEngine`: create environment for (packageName, instanceId), destroy environment, and launch(packageName, instanceId). | Interface + stub implementation that still launches current (non-isolated) as fallback. |
| 2.2 | **Virtualisation implementation** | Implement engine using a VirtualApp-style approach or an open-source VA fork: load/copy APK for the instance, run in a container process with path redirection so app data dirs point to `InstanceStorageLayout` for that instance. | Working “clone” that uses per-instance dirs; one instance = one account. |
| 2.3 | **Integrate with CreateInstance** | On create: call CloneEngine to create environment (and, if needed, copy or bind APK). On launch: call CloneEngine.launch(instanceId) instead of system launch intent. | CreateInstanceUseCase + InstanceLifecycleManager use CloneEngine. |
| 2.4 | **Notifications for cloned apps** | Ensure notifications from cloned instances are delivered and, if possible, tagged by instance (e.g. “WhatsApp (Work)”). | Notification handling; optional per-instance channel. |
| 2.5 | **Compatibility and fallbacks** | If an app fails to run in the container, mark instance as CORRUPTED or LIMITED; fallback to “open original app” with a clear message. | Robust error handling; user-facing messages. |

**Exit criteria:** User can create a clone, open it, log in with a different account; data does not mix with the original or other clones; notifications work.

---

### Phase 3: Spaces, work/personal, and UX polish

**Goal:** Match “dual spaces”, work vs personal, and easy switching.

| # | Task | Description | Deliverables |
|---|------|-------------|-------------|
| 3.1 | **Spaces / labels** | Add “Space” or “Label” to instance (e.g. Work, Personal, Gaming). Store in DB; filter and group on Home and instance list. | Schema + DAO + Repository; UI to assign and filter by space. |
| 3.2 | **Home grouping** | Group instances by space and by app; show “Work” vs “Personal” sections or tabs. | Updated Home UI and ViewModels. |
| 3.3 | **Quick switch** | From Home or instance list, switch to another account (same app) with minimal taps. | One-tap “Switch to X” or similar. |
| 3.4 | **Onboarding** | Short onboarding explaining “multiple accounts”, “data never interfere”, and how to create first clone. | Copy + screens; optional short video. |

**Exit criteria:** Users can label instances (work/personal), see them grouped, and switch between accounts quickly.

---

### Phase 4: Premium and safety (VIP-style)

**Goal:** Optional premium features and safety without blocking core cloning.

| # | Task | Description | Deliverables |
|---|------|-------------|-------------|
| 4.1 | **Instance limits and paywall** | Enforce “unlimited” only for premium; free tier limited (e.g. 2–3 instances per app, or total). In-app purchase or subscription. | Billing module; limit checks; paywall UI. |
| 4.2 | **Security Lock** | PIN or pattern to open DualSpace (or to open a specific space). | Lock screen; secure storage of PIN hash; settings. |
| 4.3 | **Secret Zone** | Option to “hide” selected clones (e.g. move to a zone that is only visible after entering PIN or a gesture). | Hidden list; access control; UI to add/remove from Secret Zone. |
| 4.4 | **Privacy and policy** | Align with reference: “does not collect or store personal information”; clear privacy policy and in-app disclosure. | Privacy policy; in-app text; consent if needed. |

**Exit criteria:** Monetisation and safety features are optional and documented; core cloning remains usable without paying.

---

## 6. Key Design Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| **Isolation mechanism** | Virtualisation (Option A) first | Matches reference (many clones, same app, isolated data); Work Profile can be added later for “one work profile” use case. |
| **Storage layout** | Single canonical layout under app files | Clear place for redirection; same layout for all Android versions and future engine changes. |
| **Cloneability** | Explicit check (REQUIRE_SECURE_ENV, etc.) before offering clone | Avoids broken or unsupported clones; better UX and store compliance. |
| **Free vs premium** | Limit clones in free; “unlimited” + lock + secret in premium | Aligns with reference; keeps free tier useful for trying the product. |
| **Spaces/labels** | Optional field on instance; no strict “only two spaces” | Supports work/personal without locking the model to exactly two. |

---

## 7. Risks and Mitigations

| Risk | Mitigation |
|------|------------|
| **Virtualisation breaks on some OEMs or Android versions** | Fallback to “open original app” with message; document supported devices; test matrix. |
| **SafetyNet / Play Integrity** | Do not hook or modify system; keep cloning in user space; follow store policies; skip cloning for apps that require secure environment. |
| **REQUIRE_SECURE_ENV and future flags** | Phase 1 cloneability check; periodic updates of “unsupported” list; clear in-app messaging. |
| **Battery and performance** | Reuse reference messaging: “cloned apps use their typical resources”; avoid unnecessary background work; use foreground service only when a clone is “in use” if needed. |
| **Notification complexity** | Start with “all clone notifications” in one channel; later add per-instance or per-space channels. |

---

## 8. Suggested File and Module Layout (for implementation)

```
app/
  src/main/java/.../
    core/
      clone/
        CloneEngine.kt              # Interface for create/launch/destroy
        CloneabilityChecker.kt      # REQUIRE_SECURE_ENV etc.
        InstanceStorageLayout.kt    # Paths per instance
      runtime/
        InstanceLifecycleManager.kt # Use CloneEngine for launch
    data/
      model/
        Instance.kt                 # Optional: space/label field
    domain/
      usecase/
        CreateInstanceUseCase.kt   # Call CloneEngine.create; enforce limit
    presentation/
      ui/
        home/                       # Group by space
        appselection/               # Filter by cloneability
        createinstance/             # Show limit / paywall
docs/
  IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md  # This file
```

(Optional later: separate `:virtual` or `:container` module for the VA-style implementation.)

---

## 9. Success Criteria (Overall)

1. **Isolation:** Each instance has its own data; logging into one instance does not affect another.  
2. **Stability:** No crashes on Android 14/15/16; graceful handling of unsupported apps.  
3. **UX:** Create clone → open → use second account; work/personal grouping; clear messaging when an app cannot be cloned.  
4. **Compliance:** No cloning of apps that declare REQUIRE_SECURE_ENV; privacy and permissions aligned with store and reference.  
5. **Optional premium:** Limits and VIP-style features (unlimited, lock, secret zone) can be added without breaking free tier.

---

## 10. Next Steps

1. **Confirm approach:** Decide between in-house VirtualApp-style implementation vs integrating an existing open-source VA fork (e.g. VirtualApp, LiteVM), and whether Work Profile will be supported later.  
2. **Phase 1 sprint:** Implement cloneability check, instance storage layout, free-tier limit, and Android 14/15/16 checks; ship as “foundation” update.  
3. **Phase 2 spike:** Proof-of-concept of CloneEngine with one target app (e.g. a simple app) to validate path redirection and launch flow before full rollout.  
4. **Roadmap:** Schedule Phases 2–4 and assign ownership (clone engine, billing, security, UX).

---

*Document version: 1.0 — aligned to Multiple Accounts: Dual Space (Play Store) and current DualSpace codebase.*
