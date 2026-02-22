# Thread Safety and Locks – Monitoring Guide

This document lists all shared mutable state and synchronization points so they can be reviewed when changing code or debugging concurrency issues.

## 1. DualSpaceDatabase (Singleton)

- **File:** `app/src/main/java/com/dualspace/app/data/local/database/DualSpaceDatabase.kt`
- **Pattern:** Double-checked locking with `@Volatile INSTANCE` and `synchronized(companion)`.
- **What to check:** Do not add more mutable static state. When adding migrations, ensure `getDatabase()` still returns a single instance.

## 2. ImageLoader (Icon Cache)

- **File:** `app/src/main/java/com/dualspace/app/core/util/ImageLoader.kt`
- **Shared state:** `iconCache` – `Collections.synchronizedMap(mutableMapOf())`.
- **Access:** `getAppIcon()` (main or IO), `clearCache()`.
- **What to check:** Any new method that reads/writes `iconCache` must do so in a thread-safe way (use the map’s mutator methods or `synchronized(iconCache)` for compound operations).

## 3. AppRepository (App Info Cache)

- **File:** `app/src/main/java/com/dualspace/app/data/repository/AppRepository.kt`
- **Shared state:** `appInfoCache` – `Collections.synchronizedMap(mutableMapOf())`.
- **Access:** `getAppInfo()` (suspend, any dispatcher), `clearCache()`.
- **What to check:** Same as ImageLoader – any new cache access must be thread-safe.

## 4. InstanceStatusMonitor (Monitoring Flag)

- **File:** `app/src/main/java/com/dualspace/app/core/util/InstanceStatusMonitor.kt`
- **Shared state:** `isMonitoring` – `@Volatile`; access protected by `synchronized(monitorLock)` in `startMonitoring()` and `stopMonitoring()`.
- **What to check:** Any new read/write of `isMonitoring` must use `monitorLock` or be aware of volatile visibility.

## 5. Logger

- **File:** `app/src/main/java/com/dualspace/app/core/util/Logger.kt`
- **Note:** Logger is a thin wrapper around Timber; Timber is thread-safe. No extra locking needed.

---

## Adding New Shared State

When introducing new shared mutable state (caches, flags, singletons):

1. Prefer **immutable data** or **confined-to-dispatcher** state (e.g. `MutableStateFlow` on a single scope).
2. If you need a shared cache or flag:
   - Use `Collections.synchronizedMap()` / `ConcurrentHashMap` for maps, or `synchronized(lock) { }` for critical sections.
   - Use `@Volatile` for simple flags visible across threads.
3. Document the new state and locking in this file under a new numbered section.

## Quick Audit Command

Search for potential lock/sync points:

```bash
grep -rn "synchronized\|@Volatile\|MutableMap\|mutableMapOf\|ConcurrentHashMap\|Collections.synchronized" app/src/main/java --include="*.kt"
```
