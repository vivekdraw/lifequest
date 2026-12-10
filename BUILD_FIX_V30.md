# BUILD_FIX_V30 — V30 build failure (7 errors), fixed in place

**Same version: 30.0.0-v30, versionCode 300. DB stays v10. No game-rule, schema, or behaviour change.**

## What the build reported

`Build LifeQuestV30: failed … with 7 errors, 1 warning` — `:app:compileDebugKotlin`, 7 errors:

- `Reminders.kt` — 1 error: `Unresolved reference 'cancelUniquePeriodicWork'` (line 165).
- `SettingsScreen.kt` — 6 errors: `Unresolved reference 'Box'` (lines 355, 401) plus 4 cascade errors
  (`@Composable invocations can only happen from the context of a @Composable function`, lines 356, 359, 402, 403).

The 1 warning ("New Minor Gradle Version Available" / "recommend a newer Android Gradle plugin to use
compileSdk = 35") is a notice, not an error. Do NOT upgrade Gradle/AGP to chase it — it changes nothing
about these errors and risks new issues.

## Root causes (2, not 7)

1. **Wrong WorkManager method name (1 error).** `WorkManager` has no `cancelUniquePeriodicWork`
   method. Unique work — one-time or periodic — is cancelled with `cancelUniqueWork(name)`.
   Line 165 was the only occurrence in the tree; the same file already uses `cancelUniqueWork`
   correctly in 4 other places. Fix: rename the call, nothing else changes (same unique name
   `"streak-check"`, same try/catch, same behaviour).

2. **Missing import (6 errors).** `SettingsScreen.kt` uses `Box { … }` twice (per-quest reminder-mode
   dropdown row, and the `HourPicker`) but its import block never imported
   `androidx.compose.foundation.layout.Box`. The 2 "unresolved Box" errors are the real defect;
   the 4 `@Composable`-context errors are cascades: with `Box` unresolved, the compiler does not
   treat its content lambda as a `@Composable` scope, so the buttons/menus inside it fail too.
   Fix: add the one import beside the other layout imports. A sweep confirmed no other file
   uses `Box` without the import.

## Changes (2 lines, 2 files)

- `app/src/main/java/com/lifequest/app/core/notifications/Reminders.kt:165`:
  `cancelUniquePeriodicWork("streak-check")` → `cancelUniqueWork("streak-check")`.
- `app/src/main/java/com/lifequest/app/feature/profile/SettingsScreen.kt:6`:
  added `import androidx.compose.foundation.layout.Box`.

## Verification here (static only — no Android SDK on this machine)

- String-aware brace/paren/bracket balance: 0/0 on both modified files.
- Grep: zero `cancelUniquePeriodicWork` anywhere in the tree; `Box` import present; no other file
  missing a `Box` import.
- Version still 300 / 30.0.0-v30; DB still v10; `Models.kt` untouched; nothing else changed.

## To the user

Replace the project folder with the `LifeQuest-Android-V30-FIXED.zip` contents and rebuild.
Do NOT uninstall the app from the phone (that would wipe local data). All 7 errors trace to the
2 fixes above, so the build should now pass `:app:compileDebugKotlin`; if a new, different error
appears, it is unrelated to these two — send a screenshot of the expanded error group.
