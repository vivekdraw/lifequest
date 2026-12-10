# BUILD FIX — V34-FIXED-19 (same version 34.0.0-v34, versionCode 340)

## 1. The end-photo bug is still present in FIXED-18 — the handoff is replaced, not patched

**Correction first:** FIXED-18 changed the order inside the camera-result
effect, but the user tested on the phone and the quest still does not
submit after the end photo. The flow-based handoff itself is the
problem, so this fix removes it entirely instead of reordering it again.

**What happens on the phone (from the user's 10:04 log + code):** no
crash, no fatal exception. The camera opens again and again, the photo
is taken, the screen returns to the quest, and nothing happens — no
Cleared screen, no message, End proof still "waiting". The photo result
is lost on the way back, every time, silently.

**Root cause:** the result travelled through
`SavedStateHandle.getStateFlow(...).collect { cameraResult = it }` in
`QuestDetailScreen.kt`. That collector only lives while the detail
screen is composed. Leaving for the camera disposes it, and the stored
value (`"end|/path"`) was not reliably replayed when the screen came
back — so the consumer effect never saw a result to consume. Reordering
the consumer (FIXED-18) could not fix a value that never arrived.

**Fix (only `QuestDetailScreen.kt`, one file):**

- The result is now read DIRECTLY from the handle with a plain
  `handle.get<String>(CAMERA_RESULT)` — no StateFlow, no collector,
  no `currentBackStackEntryAsState` in this screen. `getStateFlow`
  now occurs nowhere in the tree (verified by grep; MainActivity's
  own `currentBackStackEntryAsState` route tracking is untouched).
- The read runs in two places that cannot miss a return from the
  camera: `LaunchedEffect(questId)` (effects restart when the
  destination re-enters composition) AND an `ON_RESUME` lifecycle
  observer (fires when the camera pops back to this screen).
- The value is removed from the handle synchronously, before any
  suspension, so it can never be read twice — even though two
  triggers call the same function.
- The quest row is read fresh from the database
  (`db.quests().getById(questId)`) instead of the composed snapshot,
  so a stale or not-yet-loaded row can no longer drop the result.
- Start/end handling, file-on-disk validation, the `finishing`
  in-flight guard, and navigate-only-on-`Success` (FIXED-18) are
  unchanged in behaviour. Every failure path now shows a message on
  the quest screen instead of silence: bad file, missing quest, or
  the engine's own reason — with the end photo already saved, so
  FINISH can be tapped again.

No camera, engine, database, route, or spec change. No migration.
The Phase 2 visibility changes from FIXED-18 (sky alphas, wave) are
kept untouched.

## 2. Verification (no Java / Android SDK on this machine — no build here)

- String-aware scanner: **0/0 on all 74 Kotlin files** (`tools/v32_scanner.py`
  over `app/src`).
- Grep: zero `getStateFlow` / `cameraResult` state in
  `QuestDetailScreen.kt`; the new `processCameraResult` is called
  from both triggers; `getById` is suspend (Daos.kt:26), so the
  fresh read is legal from the suspend function.
- Version untouched: 34.0.0-v34, versionCode 340, DB v11, no migration.
  Replace the project folder, do NOT uninstall, rebuild on the Mac.

## 3. Phone check (the proof this fix needs)

Create a quest → BEGIN (start photo, expect "Start evidence captured")
→ FINISH (end photo, tap "Use this photo") → the Cleared screen MUST
open with the XP/coins reveal. If anything else happens, the screen
now shows a message — send the exact message text and the time, and
take the log again from that run.
