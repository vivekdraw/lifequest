# BUILD FIX — V24-FIXED (2026-10-25)

## The crash
Pressing **"Add it"** on the "Suggested for you" card on Today crashed the app
every time.

## Root cause
`ReminderScheduler.schedule()` in `core/notifications/Reminders.kt` built all
three reminder requests (early / 5-minute / at-start) with BOTH
`.setInitialDelay(...)` AND `.setExpedited(...)`. Android's WorkManager
refuses that combination: since WorkManager 2.7.1 an exception is thrown
immediately when a delayed work request is marked as expedited.

The "Add it" button calls `schedule()` with no try/catch
(`feature/home/HomeScreen.kt`, was line 320), so the exception killed the app.

The normal Create page calls the SAME `schedule()` but inside
`try { } catch (_: Exception) { }` (V16 hardening, `CreateQuestScreen.kt`
line 383) — so there the error was silently swallowed. Side effect worth
knowing: until this fix, quest reminders were effectively NEVER scheduled
from either path. After this fix they schedule normally again.

## What changed (only this)
1. `core/notifications/Reminders.kt` — removed the `.setExpedited(...)` line
   from all three delayed reminder builders (early, 5-minute, at-start).
   The delays, tags, input data and unique-work names are untouched, so
   reminders now actually enqueue. The streak check was already fine
   (delay, no expedited) and is untouched.
2. `feature/home/HomeScreen.kt` — the "Add it" schedule call is now wrapped
   in `try { } catch (_: Exception) { }`, exactly like Create, so a future
   scheduler failure can never crash the app again.

## What did NOT change
Nothing else. Same version (24.0.0-v24), same database (v9), same screens,
same Coach v3, same icon, same rewards. Your saved data is safe.

## How to install
Unzip, replace your LifeQuestV24 folder, rebuild on your Mac the same way.
Then press "Add it" on a suggested quest — it should add the quest AND set
its reminders without crashing.
