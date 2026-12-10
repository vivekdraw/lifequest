# LifeQuest

Turn everyday life management into a persistent progression system: plan real activities, complete them with lightweight evidence, earn XP and coins, unlock new capabilities, choose personalized rewards, and eventually let an adaptive engine improve the schedule itself.

**Version in this repo:** 53.0.0-v53 (versionCode 530), Database v14 — delivered 13 Nov 2026 as `LifeQuest-Android-V53-FIXED-2.zip`.

## What it does

- **Quest loop:** create → lock → complete with evidence → earn XP and coins → stats → reward store
- **Difficulty gating:** Easy L1, Medium L3, Hard L6, Boss L10, God L15
- **Reward store:** seeded catalogue, purchases with a full XP/coin ledger
- **Progress & analytics:** goals, challenges, weekly review, insights from stored data only
- **30-Day Plan (V53):** Today / Calendar / Tasks / Subjects & Exams / Courses / Habits / Review, plus notifications that arrive even when the app is closed
- **On-device coach:** local rules over your own saved data — no chat, no internet, no LLM

## Tech

- Kotlin, Jetpack Compose, Material 3
- Room / SQLite (Database v14), DataStore, WorkManager, CameraX
- **Offline-first:** no INTERNET permission, no account. All data stays on the phone.
- compileSdk / targetSdk 36, minSdk 26, Java 17, Gradle 8.11.1

## How to run

1. Open this folder in **Android Studio** (Apple Silicon version on Mac).
2. Let Gradle sync — first sync needs internet to download libraries. After that, building and running is offline.
3. Use JVM 21 in Android Studio Gradle settings. Gradle 8.11.1 is required — do not upgrade to the "new minor version" notice.
4. Best on a real Android phone via USB debugging (Developer Options → USB Debugging), then Run. An ARM64 emulator also works.
5. Build an APK: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

## Honest status

This code was written and statically checked, but **not compiled or run on a phone in the environment where it was built** — the Mac build + phone checks are still required. See `V53_UPDATES.md` and `release/RELEASE_CHECKLIST.md` for what to verify first.

## Project layout

- `app/src/main/java/com/lifequest/app/core/` — models, Room database, engines, UI system
- `app/src/main/java/com/lifequest/app/feature/` — Home, Quest, Store, Progress, Plan, and other screens
- `app/src/main/java/com/lifequest/app/MainActivity.kt` — navigation

## Author

Vivek Singh — CS undergraduate, IILM University, Greater Noida.
LinkedIn: https://www.linkedin.com/in/vivek-singh-b73b89272
