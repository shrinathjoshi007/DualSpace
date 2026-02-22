# Virtualization Approach Decision (Phase 2)

**Date:** 2026-01-27  
**Status:** Decided  
**Context:** Phase 2 of Dual Space true cloning; see [2026-01-27-true-cloning-full-vision.md](2026-01-27-true-cloning-full-vision.md).

---

## 1. Options Considered

| Option | Description |
|--------|-------------|
| **(a) Integrate open-source VirtualApp / LiteVM (or similar)** | Use an existing VA-style library or module that loads the target APK and provides hooking/context so app code runs with redirected paths. Dual Space would depend on that project and wire it to `CloneEngine` and `InstanceStorageLayout`. |
| **(b) In-house minimal container** | Build a minimal container inside Dual Space that loads the target APK (or reuses the system-installed app) and redirects storage paths to `InstanceStorageLayout` for each instance. No external VA dependency; path redirection via custom Context, process boundary, or targeted hooks. |

---

## 2. Decision: Recommend **(b) In-house minimal container**

**Rationale:**

1. **Control and scope** — We only need storage isolation (files, shared_prefs, databases, cache). An in-house solution can restrict itself to path redirection and avoid broad hook frameworks that increase attack surface and compatibility risk.
2. **Existing layout** — `InstanceStorageLayout` already defines the canonical layout (`virtual/{packageName}/{instanceId}/{files|shared_prefs|databases|cache}`). The container’s job is to bind the target app’s storage to these dirs; we don’t need a full VA feature set.
3. **Licensing and maintenance** — Many VA-style projects are GPL, abandoned, or tied to older SDKs. An in-house implementation keeps the codebase under our license and avoids depending on upstream releases or security patches.
4. **Play Integrity and safety** — Third-party hook frameworks are more likely to be flagged by integrity or safety checks. A minimal, targeted redirection layer is easier to justify and keep within policy.
5. **Incremental delivery** — We can implement a first version that uses the same process (e.g. launch target via system and inject or wrap Context only where we control the flow), then evolve to a separate process or deeper redirection if needed.

**When to revisit (a):** If we find a well-maintained, permissively licensed VA that (i) supports current Android SDK and (ii) exposes a clear API to bind a single app to a given data directory without broad system hooks, we can re-evaluate integration as an optional or fallback path.

---

## 3. Risks and Mitigations

| Risk | Description | Mitigation |
|------|-------------|------------|
| **OEM compatibility** | Some OEMs aggressively kill background or “duplicate” apps; custom DUAL-app or “clone” detection may break or kill our process. | Keep using foreground service when a clone is in use; document “disable battery optimization for Dual Space” and show a one-time warning; no guarantee on all OEMs. |
| **Play Integrity / Safety** | Cloning and running another app’s code can trigger integrity or “untrusted environment” checks inside the cloned app. | We do not support and do not run apps that declare `REQUIRE_SECURE_ENV` (see §4). For other apps, we do not modify app code or use broad hook frameworks; we only redirect storage. Document that some apps may detect non-standard environment and refuse to run. |
| **Maintenance** | In-house container code must be maintained and adapted to new Android versions and OEM behavior. | Keep the container layer small and behind `CloneEngine`; retain `LegacyCloneEngine` as fallback; add fallback UX when launch in container fails (“Open original app”). |
| **Scope creep** | In-house solution could grow into a full VA. | Explicitly out of scope: full process isolation, multi-user, or system-level hooks. Only path redirection and launch flow needed for per-clone storage. |

---

## 4. Excluding REQUIRE_SECURE_ENV Apps

Apps that declare **REQUIRE_SECURE_ENV** (API 34+) must **never** be run inside our container. We exclude them in two places:

1. **At clone creation (Add Clone)**  
   `CloneabilityChecker.canClone(packageName)` already returns `false` for packages with `ApplicationInfo` flag `REQUIRE_SECURE_ENV`. The Add Clone UI must only offer apps for which `canClone()` is true; we never create an `Instance` for a non-clonable package.

2. **At launch (defence in depth)**  
   Only instances that exist in our DB can be opened; those instances were created only for packages that passed `canClone()`. As an extra safeguard, `VirtualizationCloneEngine.launchInContainer(instanceId)` can re-check `CloneabilityChecker.canClone(instance.packageName)` before starting the container and refuse to launch if the app was updated to set REQUIRE_SECURE_ENV after the clone was created.

**Summary:** We never attempt to run REQUIRE_SECURE_ENV apps in the container. CloneabilityChecker ensures they are not offered for cloning; only packages that pass `canClone()` can have instances. The container engine is invoked only for existing instances and may re-verify cloneability before launch.

---

## 5. What VirtualizationCloneEngine Must Do (aligned with this decision)

- **createEnvironment(instance)** — Ensure `InstanceStorageLayout` dirs exist for that instance (reuse `InstanceStorageHelper`). If we later need to “install” the target APK into a process, do the minimal bind/copy here.
- **launchInContainer(instanceId)** — Start the target app in the minimal container with storage paths redirected to `InstanceStorageLayout` for this instance. Optionally re-check `CloneabilityChecker.canClone(packageName)` before launch.
- **destroyEnvironment(instanceId)** — Delete instance storage (e.g. via `InstanceStorageHelper.deleteInstanceDir`); if the container keeps per-instance state, tear it down here.
- **Fallback** — If launch in container fails, return `Result.failure` with a clear message; mark instance as LIMITED or CORRUPTED as appropriate; UI shows “Couldn’t open in isolated mode” and optionally “Open original app”.

**Phase 2.3 first delivery:** Fallback and error handling implemented; instance marked CORRUPTED on launch failure with clear failure messages. Full container launch (path redirection) TBD.

---

## 6. References

- [2026-01-27-true-cloning-full-vision.md](2026-01-27-true-cloning-full-vision.md) — Phase 2 tasks and verification
- [2026-01-27-true-cloning-full-vision-design.md](2026-01-27-true-cloning-full-vision-design.md) — Architecture and CloneEngine
- [PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md](../PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md) — Phase 2.2 VA choice and path redirection
- `CloneEngine`, `InstanceStorageLayout`, `CloneabilityChecker` — `app/src/main/java/com/dualspace/app/core/clone/`
