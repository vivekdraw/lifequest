# BUILD FIX — V34-FIXED-18 (same version 34.0.0-v34, versionCode 340)

## 1. The quest bug: the finishing photo was silently thrown away

**What the user saw:** a quest could be created, the ending photo could be
taken in the camera, but after returning to the quest nothing happened —
no Cleared screen, no message, End proof still "waiting". The quest was
stuck. The start photo could be lost the same way.

**Root cause (1 cause, read from the code):** in
`feature/questdetail/QuestDetailScreen.kt` the camera-result effect
consumed the navigation result BEFORE checking that the quest row was
loaded:

```kotlin
LaunchedEffect(cameraResult) {
    val result = cameraResult ?: return@LaunchedEffect
    ...
    detailEntry?.savedStateHandle?.remove<String>(CAMERA_RESULT) // consumed
    cameraResult = null
    val q = quest ?: return@LaunchedEffect // <-- too late: result already gone
```

The quest comes from Room's `observeById`, which starts at `null` and
emits asynchronously. The `savedStateHandle` flow replays its stored
value (`"end|/path"`) immediately when the detail screen re-composes
after returning from the camera. On a fresh return the result effect
almost always ran before the first Room emission, so the photo result
was deleted from the handle and dropped — silently, every time, because
every return re-creates the composition with the quest at null again.
The camera itself was fine: it saved the file and wrote the result
correctly (`CameraScreen.kt:314`, `safeKind` exactly `"start"`/`"end"`).

**Fix (only `QuestDetailScreen.kt`):**

- The effect is now `LaunchedEffect(cameraResult, quest?.id)`, so it
  re-runs when the quest row arrives.
- The quest is required BEFORE the result is consumed. A not-yet-loaded
  quest simply waits; nothing is deleted.
- The result is consumed only after the file has been validated on disk.
  A bad file still shows "That photo could not be saved — please capture
  it again."
- The start-photo branch is unchanged in behaviour, now race-safe too.

**Second defect in the same flow (also fixed):** `completeQuest` returns
a `CompletionResult` instead of throwing, and the old code ignored it —
it navigated to the Cleared screen even when completion reported
failure. Now the screen navigates only on `Success`; on `Failure` it
shows the engine's reason and leaves the quest retryable (the end photo
is already saved on the quest, so its "End proof captured" badge shows
and FINISH can be tapped again).

No camera, engine, database, route, or spec change. No migration.

## 2. Phase 2 audit — all features were present; two were too faint

The user reported that not all Phase 2 features seemed present. Every
Phase 2 feature was verified present and wired in this tree by grep:

- Skybox Canvas in `MascotHabitat.kt` (behind the aura rings; the
  stage's own canvases paint only translucent glow/particles, so the
  sky shows through) + video stage wired in `MainActivity.kt:297`
- `touchTilt` on Home quest rows, `SwipeToDismissBox` slash rows,
  floating "+5" combat text + critical vignette overlays in
  `HomeScreen.kt`, liquid wave in `GhostXpBar` (`Celebrations.kt`),
  dock spotlight beam in `LifeQuestDock` (`Components.kt`),
  `staggeredEntrance` in Store (6 sections) + Purchases,
  `RollingOdometer` HUD tiles, shimmer on locked DreamCards,
  56-orb burst with CyberCyan.

Two visibility fixes (the rest needed none):

- **Skybox** (`MascotHabitat.kt`): gradient alphas 0.20/0.12 → 0.32/0.22;
  night stars 1.0–2.6px → 1.8–3.6px, held twinkle 0.7 → 0.85. The old
  values were too faint to see on the phone in daylight.
- **Liquid XP bar** (`Celebrations.kt`): wave amplitude 1.6dp → 2.4dp,
  crest line alpha 0.35 → 0.55 with a 1.25dp stroke, bubbles
  1.0–1.5dp → 1.4–2.1dp at alpha 0.45. Same 9dp track, same fill
  animation, same glowing head.

No new feature was added. The spec's Phase 3 (new screens / AI
features) was NOT built here — it was never approved; see §4.

## 3. Verification (no Java / Android SDK on this machine — no build here)

- String-aware scanner: **0/0 on all 74 Kotlin files** (`tools/v32_scanner.py`
  over `app/src`).
- Re-read the rewritten effect: consume-after-validate ordering,
  exhaustive `when` over `CompletionResult` (Success/Failure), `finishing`
  guard and retry path intact, start branch behaviour unchanged.
- Grep: no remaining `LaunchedEffect(cameraResult)` single-key effect;
  no remaining unconditional navigate-after-`completeQuest`.
- Version untouched: 34.0.0-v34, versionCode 340, DB v11, no migration.
  Replace the project folder, do NOT uninstall, rebuild on the Mac.

## 4. Open questions for the user

- The "phase three features" in the report: if that meant the RPG
  spec's Phase 3 (10 new screens + AI features), it is still a proposal
  only — offline + realistic was chosen, and replace-vs-add routes /
  migrate-vs-restart data were never decided. Say the word and the
  Phase 3 plan will be put up for approval first; nothing of it is in
  this zip.
- Phone check for the bug: create a quest → BEGIN (start photo) →
  FINISH (end photo) → the Cleared screen must open with the XP/coins
  reveal. If it ever shows a message instead, send the exact message
  text — it now names the failure instead of going silent.
