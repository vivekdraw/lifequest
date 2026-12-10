# Build Fix — V1.1 (20 Oct 2026)

## What failed
`:app:compileDebugKotlin` — 23 errors. First in screenshot: `Unresolved reference 'Modifier'` at MainActivity.kt:24.

## Root cause
The 6 Compose UI files used `Modifier` and `.dp` without importing them:
- `androidx.compose.ui.Modifier`
- `androidx.compose.ui.unit.dp`

Every use counted as a separate error, across MainActivity + Home / CreateQuest / Store / Progress / Lost screens = 23.

## Fixed in this version
1. All 6 UI files rewritten with explicit, complete imports (Modifier, dp, Composable, collectAsState, getValue/setValue, LazyColumn items, etc.) — no wildcard one-liners.
2. `QuestEntity` computed properties (`lockAt`, `isLocked`, `endTime`) marked `@Ignore` so Room/KSP doesn't try to map them as columns.
3. Room `exportSchema` set to `false` (was `true` with no schema location — a KSP failure waiting to happen).
4. Reward seeding made crash-safe: unknown rarity in JSON now falls back to COMMON instead of throwing.
5. Bottom-nav clicks now use `launchSingleTop = true` so tapping tabs repeatedly can't stack/crash navigation.

## Do NOT click these in Android Studio
- "Start AGP Upgrade Assistant" — just a notice that AGP 8.5.2 has a newer version. Not an error. Ignore it.
- "New Minor Gradle Version Available" / "Migrate to Gradle Daemon toolchain" — also notices, not errors. Ignore them.

## How to use this fixed version
1. Close Android Studio.
2. Delete the old `Downloads/LifeQuest` folder.
3. Unzip this fixed project, open the new `LifeQuest` folder in Android Studio.
4. Build → the TECNO LJ7 phone already connected in your screenshot is perfect for Run ▶.

## Fix #2 — 2026-10-20, 3 errors in Entities.kt
Error: "This annotation is not applicable to target 'member property without backing field or delegate'" (lines 15, 16, 17).
Cause: @Ignore was placed on computed properties (lockAt / isLocked / endTime) that have only a getter.
Fix: removed @Ignore and converted all three to functions — fun lockAt(), fun isLocked(), fun endTime().
Room ignores functions automatically, and no other file used them as properties, so nothing else changes.
