# Dual Space — Product Direction (Multiple Accounts–style)

## Purpose

This document is the single source of truth for the product direction: **we are building an app similar to Multiple Accounts: Dual Space.** It clarifies the reference product, our phased approach, and what “done” means for the current MVP.

## Reference apps

We align with apps that clone others with isolated data and optional VIP:

- **[Multiple Accounts: Dual Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccounts&hl=en_IN)** — Clones social, messaging, and gaming apps; data never interferes; work/personal dual spaces; VIP: unlimited, Security Lock, Secret Zone; Android 14/15/16; no REQUIRE_SECURE_ENV.
- **[2Accounts - Dual Apps Space](https://play.google.com/store/apps/details?id=com.excelliance.multiaccount&hl=en_IN)** — Two accounts in parallel; data stored independently; clone social/gaming apps; VIP: Secret Zone, Security Lock, multiple accounts.
- **[Dual App - Multiple Accounts](https://play.google.com/store/apps/details?id=com.app.hider.master.dual.app&hl=en_IN)** — App clone into dual space; cloned apps run under independent runtime; dual or multiple accounts; dual browser option.

All state they do not collect personal information and use permissions only for normal operation.

## Our phases

1. **MVP (current refactor)**  
   Foundation without work profile or device-owner APIs: best-effort sandboxing (per-instance storage + standard launch intents), minimal permissions (POST_NOTIFICATIONS only), compatibility labels, and defensive error handling. Preserve existing UI and theme. See the MVP refactor plan (e.g. Dual Space MVP Refactor — Implementation Plan in `.cursor/plans/` or equivalent) for Phases 1–8.

2. **Later**  
   True isolation (virtualization/container), simplified user journey, then VIP-style features (unlimited clones, Security Lock, Secret Zone). Full vision and phased plan:
   - [docs/plans/2026-01-27-true-cloning-full-vision-design.md](2026-01-27-true-cloning-full-vision-design.md) — design
   - [docs/plans/2026-01-27-true-cloning-full-vision.md](2026-01-27-true-cloning-full-vision.md) — implementation plan
   - [docs/IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md](../IMPLEMENTATION_PLAN_MULTIPLE_ACCOUNTS.md)
   - [docs/PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md](../PLAN_VIRTUALIZATION_SIMPLIFIED_JOURNEY.md)

## Success for MVP

- App runs without work profile or device admin; Splash → Intro (first run) or Home.
- User can create, open, stop, and delete instances; delete only when stopped, with “Close the app first to delete” when running.
- Compatibility labels (Supported / Limited / Not Supported) in app selection; confirmation for Limited before creating instance.
- Errors (e.g. storage full, app not available) are shown to the user; the app does not crash on expected failure paths.
