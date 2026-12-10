# LifeQuest V31 — Final Release Hardening (31.0.0-v31, versionCode 310)

## 1. Executive verdict — NOT RELEASE-READY (blocked on verification)

The V31 code work is complete, done exactly per `LifeQuest_V30_Final_Release_Hardening_Prompt.md`,
in small slices with static verification after each slice. But this release is **not fully
release-ready until the blocked items clear**, so the honest verdict is:

> **Not release-ready (blocked on verification).**

Precise reasons — nothing below was run, so nothing below is marked PASS:

1. **No build ran here.** There is no Android SDK, no Java, no device and no signing key on this
   machine. Every `./gradlew` attempt failed before compilation with
   `ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.`
   That is an environment failure, not a code verdict — but it means compile errors, if any,
   are unobserved.
2. **No test ran here.** 66 JVM unit tests and 14 instrumented tests were written, none executed.
3. **No device check ran here.** All 88 manual-QA rows are PENDING (see `release/MANUAL_QA_MATRIX.md`).
4. **No signing happened here.** No AAB/APK was generated; no keystore, key or password exists in
   this tree. Signing is an owner step.
5. **No hosted privacy policy exists.** `release/PRIVACY_POLICY_DRAFT.md` is a complete draft with
   owner name/email/HTTPS URL marked OWNER TODO. No live URL or company identity was invented.
6. **No Play Console action happened here.** Version-code history for 310, Data safety answers,
   listing upload and any closed test are owner/Console tasks (see §8).

What IS done: every P0/P1 fix the prompt required, the 4-step onboarding with real saves, the
CameraX evidence flow, transactional idempotent completion and ledger integrity, the deterministic
startup gate, the dead-control sweep, the refined icon family, the test suite, and the full
release documentation set. The remaining work is verification and owner steps, not new features.

## 2. Findings table (severity / source / impact / fix / test / status)

| # | Severity | Issue (source) | Impact | Fix in V31 | Test evidence | Status |
|---|----------|---------------|--------|------------|---------------|--------|
| F-P0-01 | P0 | `ProgressionEngine.completeQuest` non-transactional, no idempotency guard; end-evidence written before the award (`core/engine/Engines.kt`) | Interrupted/replayed finish could double-award XP/coins | Entire award (player XP/coins, XP + COIN ledger rows, ability growth, quest status, goal progress) inside one `withTransaction` that re-reads the quest by id; settled values from the fresh row; side effects (reminder cancel, recurrence spawn) only after a fresh success commits | JVM: completion idempotence is Room-dependent, so androidTest/manual only (see §5). Typed result `CompletionResult` (Success / Failure DUPLICATE/MISSING/STORAGE_ERROR) | Fixed in source, NOT run |
| F-P1-01 | P1 | Onboarding save failure swallowed, yet completion flag still set (`feature/onboarding/OnboardingScreen.kt`, V30 bug) | User could lose their answers and never see onboarding again | Room player-upsert + goal-insert in ONE `withTransaction`, then prefs, then flag via `commit()` (not `apply()`) AFTER Room success; on failure values stay on screen + clear error + Retry, flag untouched | UI test: persist/skip/returning-user (save-failure UI itself is manual-only — forcing a Room failure needs a production test hook) | Fixed in source, NOT run |
| F-P1-02 | P1 | Profile "Send test alert" claimed success without a permission check (`feature/profile/ProfileScreen.kt`) | Deceptive success copy when permission denied | Checks `POST_NOTIFICATIONS` first (SDK <33 = granted); denied → red "Test not sent…" copy, sender never called; granted → try/catch + real outcome | Manual QA row | Fixed in source, NOT run |
| F-P1-03 | P1 | Daily-activity toggles ON without permission silently no-op (V29 open item; Home + Settings paths) | User believes reminders are on; nothing fires | Toggling ON with missing permission triggers the contextual request once (asked-flag); denial → stays OFF + inline explanation + "Open notification settings"; OFF never asks | Manual QA rows (grant/deny/permanent-deny) | Fixed in source, NOT run |
| F-P1-04 | P1 | Notification "Mark done" paid 0 coins vs +5 in-app (`core/notifications/Reminders.kt`) | Inconsistent reward for the same action | `DailyActivityDoneReceiver` awards +5 coins + one ledger row exactly like the in-app tap, only when `markDone()` returns true | Manual QA row (double-check-off pays nothing) | Fixed in source, NOT run |
| F-P1-05 | P1 | Double-tap races: daily +5 and challenge completion | Double payment / double success copy | Daily +5: in-flight guard + atomic `markDone()` under `synchronized(markLock)`; challenge: transactional re-read, already-DONE → Failure | UI: wallet transitions; manual: double-tap rows | Fixed in source, NOT run |
| F-P1-06 | P1 | DEAD-quest evidence never cleaned and not manually deletable | Dead evidence accumulates with no user control | Manual delete extended from COMPLETED-only to COMPLETED or DEAD. Auto-cleanup for DEAD deliberately NOT added: no settlement timestamp exists (see §6) | Manual QA row | Fixed (manual path); auto-cleanup declined with reason, documented |
| F-P1-07 | P1 | QuestDetail camera explainer missing despite its comment | Users did not know capture is in-app, private, no gallery | Visible explainer block in the evidence section (in-app CameraX, no gallery, private on-phone storage, capture → review → Use/Retake, Cancel leaves quest unchanged, permission-denied → Settings path) | Manual QA row | Fixed in source, NOT run |
| F-P1-08 | P1 | One-tap unconfirmed deletes (quest/goal/activity) | Accidental data loss | Confirmation dialogs for quest delete (detail), goal delete (count + consequence copy), daily-activity delete (dialog suppresses edit dialog so dialogs never stack) | UI tests: goal/quest keep/delete, wipe-cancel | Fixed in source, NOT run |
| F-P1-09 | P1 | Non-atomic wipe with misleading failure copy (Settings) | Partial wipe could be reported as success | 11 ordered idempotent steps (reminders → quests → ledger → purchases → abilities → goals → challenges → wishlist → player → evidence → all 5 prefs files); first failure stops, reports failed step + what was NOT deleted + "Retry delete"; success copy + onboarding navigation only after every step succeeds | UI test: wipe-cancel leaves everything intact | Fixed in source, NOT run |
| F-P1-10 | P1 | Unguarded async seeding on every launch; gate loaded all quests to count them | Startup race; DB failure misread as "brand-new user" | `LifeQuestApp.SeedState` (LOADING/READY/FAILED) + `retrySeed()`; gate waits (bounded 15 s) then reads player + `hasAnyQuest()` EXISTS query — loads zero quests; failure → in-app error screen + Retry, never onboarding | UI tests wait for seedState off LOADING before seeding | Fixed in source, NOT run |
| F-P1-11 | P1 | Settings per-quest controls capped at 10 upcoming quests | Quests beyond 10 unconfigurable | `.take(10)` deleted; all upcoming quests listed (screen scrolls) | Manual QA row | Fixed in source, NOT run |
| F-P1-12 | P1 | Mark-enjoyed checked the caller's stale entity, not a DB re-read | Stale-state enjoy could misbehave | Re-read via `PurchaseDao.getById` inside the transaction; missing/already-enjoyed/expired → Failure | UI test: wallet transitions | Fixed in source, NOT run |
| F-P1-13 | P1 | Challenge completion: no transaction, no guard, credited coins with NO ledger row; missing player row marked challenge DONE but unpaid (`core/engine/StatusRefresh.kt`) | Lost ledger integrity; unpaid DONE state | Transactional re-read via `getByQuest`; already-DONE → Failure, pays nothing; payment + COIN ledger row (`"Challenge: <title>"`) commit together; missing player → no DONE mark, no payment. Assignment guard re-checked inside `withTransaction` (double-assign race closed) | UI: challenge flows via Challenges screen; manual rows | Fixed in source, NOT run |
| F-P1-14 | P1 | Forge debited 150 coins with NO ledger row (StoreScreen inline block) | Ledger/balance reconciliation off by 150 per forge | Store Forge now calls transactional `PurchaseEngine.forgeShield` (debit + COIN ledger row `"Aegis Shield Forge"`); prefs shield count increments only on Success | UI/manual Store rows | Fixed in source, NOT run |
| F-P1-15 | P1 | Shield-rescue tap used a stale Flow snapshot, no busy guard (LostScreen) | Rapid second tap with 2+ shields consumed a second shield and reset the +2 h window | Handler re-reads via `getById`; spends nothing unless the quest is still PENDING; updates the fresh row. Rule, price and +2 h window unchanged | Manual double-tap row | Fixed in source, NOT run |
| F-P1-16 | P1 | Deferred notification work escaped cancellation (separate `streak-check-deferred` / `daily-activity-deferred-$id` names) | Disabled toggles could still fire deferred pings | Every cancel site now cancels both base and deferred names (names NOT merged — a one-time name colliding with the periodic `streak-check` name risks WorkManager conflicts) | Manual QA rows | Fixed in source, NOT run |
| F-P1-17 | P1 | Test notification ignored the hide-titles pref | Privacy pref did not apply to all notification types | Test builder honours hide-titles (hidden → generic text + `VISIBILITY_SECRET`; shown → informative wording). All 4 builders verified on `ic_notification.xml` | Manual QA privacy-titles rows | Fixed in source, NOT run |
| F-P1-18 | P1 | Profile "Save Profile" had no failure path (found in final docs review) | A failed upsert failed silently (uncaught coroutine exception, no copy) | Coordinator close-out: upsert wrapped in try/catch; failure sets "Couldn't save profile — try again." | Manual QA row | Fixed in source, NOT run |
| F-P2-* | P2 | 13 audit P2s (challenge `difficulty`/`duration` dropped on load; stale demand-pricing comment; Cleared duplicate price path; 364-cell heatmap; chip semantics; shimmer gate; swallowed `seriesId` write; etc.) | Minor / cosmetic / future work | NOT fixed in V31 except where a P1 fix touched the same code. Listed in `release/KNOWN_ISSUES.md` and §9 below | — | Open, separated from blockers |

Audit corrections to the prompt's premises (found by reading the code, not assumed): there was
NO direct battery-exemption intent in the post-B3 tree — the only battery path was Profile's
generic settings screen, while the manifest permission was unused (so B3 removed it); the streak
toggle IS wired (disable cancels `streak-check`); only an already-deferred streak ping survived
cancellation (fixed, F-P1-16). No TODO/FIXME, placeholder, fake-data or "OK"-only/stacked-dialog
problems were found beyond the items above; the one `TODO` grep hit is a comment stating a V2 TODO
is resolved. `PurchaseEngine`'s buy/exchange/season handling was already exemplary and untouched.

## 3. Files changed (vs LifeQuestV30-FIXED)

### Build / release
- Root `build.gradle.kts`: AGP 8.5.2 → **8.10.0** (minimum supporting compileSdk 36). One line.
- `gradle/wrapper/gradle-wrapper.properties`: Gradle 8.9 → **8.11** (AGP 8.10's minimum).
- `gradlew` + `gradlew.bat`: hand-written canonical-structure scripts (7,544 + 3,185 bytes, `sh -n`
  syntax OK). **No `gradle-wrapper.jar` exists** — it is NOT fabricated; it is a Mac owner step (§8).
- `app/build.gradle.kts`: compileSdk 35 → **36**, targetSdk 35 → **36**, minSdk stays **26**,
  versionCode 300 → **310**, versionName "30.0.0-v30" → **"31.0.0-v31"**; test deps + runner +
  KSP `room.schemaLocation` block (tests slice only). Everything else pinned: Kotlin 2.0.20,
  KSP 2.0.20-1.0.25, Compose BOM 2024.09.00, Room 2.6.1, Navigation 2.7.7, lifecycle 2.8.4,
  WorkManager 2.9.0, CameraX 1.3.4, core-splashscreen 1.0.1, Java 17.
- `app/src/main/AndroidManifest.xml`: `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` removed;
  `android:launchMode="singleTop"` on MainActivity; `allowBackup="false"` untouched.
- `tools/v31_icon_render.py`: the icon rasterisation script, preserved in-repo for reproducibility
  (Gradle ignores non-source-set files; it cannot affect the build).

### Architecture / engine / database (no schema change — DB stays v10, no migration)
- `core/engine/Engines.kt`: transactional idempotent `completeQuest` + typed `CompletionResult`.
- `core/engine/PurchaseEngine.kt`: mark-enjoyed DB re-read; new transactional `forgeShield`.
- `core/engine/StatusRefresh.kt`: guarded challenge assignment; transactional `completeChallenge`
  with ledger row; typed `ChallengeResult`.
- `core/engine/LedgerReconcile.kt` (NEW, pure, zero imports): `reconcileLedger` — sums COIN +
  SEASON kinds only; XP excluded; EXCHANGE excluded-and-counted (one EXCHANGE pair mixes a coin
  leg and an XP leg with no leg marker, so EXCHANGE amounts cannot be summed into a coin balance).
- `core/engine/Brain.kt`: coach-style parameter on all thought builders; time-range ordering in
  `smartQuestOptions`.
- `core/database/Daos.kt`: 3 new `@Query` methods ONLY — `QuestDao.count()`, `QuestDao.hasAnyQuest()`
  (`SELECT EXISTS(...)`), `PurchaseDao.getById(id)`. No entity/schema change.
- `core/database/LifeQuestDb.kt`: `exportSchema = false → true` ONLY (enables schema JSON export for
  the migration test; DB version still 10, entities unchanged, migration list unchanged).
- `core/ui/PersonalizationPrefs.kt` (NEW): `lifequest_v31_prefs` file, `CoachStyle`
  (SUPPORTIVE/DIRECT/MINIMAL), `TimeRange` (centres 10/22/45/75, VARIES=null), `ReminderWindow`
  (MORNING 7–12 / AFTERNOON 12–18 / EVENING 18–22 / ANYTIME / NONE) + `applyReminderWindow()`.
- `LifeQuestApp.kt`: `SeedState` (LOADING/READY/FAILED) + `retrySeed()` with job guard.
- `MainActivity.kt`: `GateState` (Loading/ShowOnboarding/ShowHome/ShowError); `resolveGate()` off the
  main thread (seed wait bounded 15 s → player + `hasAnyQuest()`); in-app error screen + Retry;
  splash held until gate resolves or errors; `camera/{questId}/{kind}` route added (child screen,
  bottom bar hidden, Back returns to quest detail). Deep-link flow untouched otherwise.
- `core/notifications/Reminders.kt`: cleanup worker (COMPLETED-only + stale `tmp_` sweep) +
  Mark-done +5 award + deferred-name cancellation coverage; scheduling builders untouched.
  `NotificationPrefs.kt` untouched (all setters the window mapping needs already existed).

### Feature / UI
- `feature/onboarding/OnboardingScreen.kt`: rewritten 4-step flow (see §6) with transactional save,
  `commit()` flag, per-step/global skip distinction, no permission request anywhere (grep-verified).
- `feature/camera/CameraScreen.kt` (NEW): in-app CameraX screen — Preview + ImageCapture bound via
  `ProcessCameraProvider`, explicit shutter + "Capturing…" feedback + review step, temp → rename,
  rotation via `targetRotation`, flash only if `hasFlashUnit()`, all failure states handled
  (unavailable, denied, permanently denied + Settings action + ON_RESUME re-check, low storage
  <1 MB, write failure, backgrounding, process death, cancellation with no mutation, retake,
  repeated taps blocked while capturing).
- `feature/questdetail/QuestDetailScreen.kt`: TakePicturePreview thumbnail launchers + bitmap-compress
  write path deleted; result via `savedStateHandle` (`CAMERA_RESULT`), file validated on disk before
  any mutation; finish in-flight guard; visible camera explainer block; quest-delete confirmation
  dialog; manual evidence delete extended to COMPLETED or DEAD.
- `feature/home/HomeScreen.kt`: activity toggle permission wiring; +5 in-flight + atomic mark-done
  guard; activity-delete confirmation; time-range suggestion ordering + coach-style wiring.
- `feature/profile/SettingsScreen.kt`: Personalization section (display name, fields cap 3, time
  range, coaching style, reminder window via `applyReminderWindow` + reschedule, all try-wrapped);
  per-quest cap removed; 11-step wipe with failure reporting + Retry; delete-settled-photos error
  copy + retry; About text updated to 31.0.0-v31; Privacy section text corrected (COMPLETED 30-day
  auto-delete vs DEAD never auto-deleted — the docs slice's minimal fix); coach-style wiring.
- `feature/profile/ProfileScreen.kt`: guarded "Send test alert"; battery button now opens ordinary
  battery settings with truthful copy; coach-style wiring; Save Profile failure copy (coordinator
  close-out, F-P1-18).
- `feature/goals/GoalsScreen.kt`: goal-delete confirmation dialog.
- `feature/store/StoreScreen.kt`: Forge wired to `PurchaseEngine.forgeShield`; coach-style wiring;
  LazyColumn + remembered lists + capped cascade intact (V26 perf fix preserved).
- `feature/lost/LostScreen.kt`: shield-rescue fresh-state guard; coach-style wiring.
- `feature/lost/ChallengesScreen.kt`: `ChallengeResult` → success/error message wiring.
- `feature/quest/CreateQuestScreen.kt`, `feature/progress/ProgressScreen.kt`,
  `feature/cleared/QuestClearedScreen.kt`: coach-style wiring only (one argument each).

### Assets
- `res/drawable/ic_launcher_foreground.xml`, `res/drawable/ic_launcher_monochrome.xml`,
  `res/mipmap-anydpi-v33/ic_launcher.xml` (comment only): refined mark — violet orbit + white
  ascending steps + gold star, symbol-only, no text; geometry fixed inside the 33 dp safe zone
  (old star tip at y=12 and ring at r=34 were mask-clipped; new ring outer r=31/inner r=24, star
  centre (54,40) floating inside the ring, steps merging into the ring's lower arc).
- All 10 launcher/round PNGs (mdpi 48, hdpi 72, xhdpi 96, xxhdpi 144, xxxhdpi 192) regenerated from
  the actual XML path data (arcs parametrised, Béziers de Casteljau 64 steps, 8× supersampling,
  LANCZOS downscale, uniform 20% rounded-square mask radius — normalising previously inconsistent
  radii). Verified: vector-vs-PNG bbox match, pixel probes (gold star, white steps, violet-pink
  ring, exact background), max opaque extent 32.02 viewport units (inside safe zone 33),
  cross-density mean abs diff 0.81/0.87 with 0.0% pixels differing by >30. v26 adaptive XMLs
  untouched (they reference the same drawables). `ic_notification.xml` verified correct as-is
  (single white monochrome bolt, all 4 builders) and left alone.

### Tests
- `app/src/test/...` (JVM, 66 total = 12 existing + 54 new): `FormulasTest.kt` (15),
  `LedgerReconcileTest.kt` (6), `CatalogueJsonTest.kt` (9, parses the REAL catalogue JSONs),
  `RecurringEngineTest.kt` (9, pure `nextScheduledStartFor` only), `BrainPersonalizationTest.kt` (15).
- `app/src/androidTest/...` (14 total = 13 UI + 1 migration): `TestSetup.kt` (helpers, 0 tests),
  `StoreUiTest.kt` (4), `AppFlowUiTest.kt` (9), `MigrationTest.kt` (1, BLOCKED — see §5).
- New test deps only: `org.json:json:20240303` (JVM test classpath only — android.jar org.json
  stubs throw on plain JVM; no hand-rolled parser), `room-testing:2.6.1` (matches Room),
  `ui-test-junit4` + `ui-test-manifest` (BOM-managed, no version), `androidx.test:runner:1.6.2`,
  `androidx.test.ext:junit:1.2.1`.

### Documentation
- `release/PRE_RELEASE_AUDIT.md` (finalized): 16-route inventory, toolchain table, findings with
  V31 dispositions, catalogue re-validation, test split.
- `release/RELEASE_CHECKLIST.md`, `release/PRIVACY_POLICY_DRAFT.md`,
  `release/PLAY_STORE_LISTING_DRAFT.md`, `release/DATA_SAFETY_ANSWER_SHEET.md`,
  `release/MANUAL_QA_MATRIX.md` (88 rows, all PENDING), `release/KNOWN_ISSUES.md` (non-empty),
  `release/IOS_READINESS_NOTE.md`.
- `README.md` + `ROADMAP.md` reconciled to V31 truth. Historical `WHATS_NEW_V*.md` files untouched.

## 4. Build evidence (exact commands, environment failures separated from code)

- Baseline (before any edit, each slice, and final coordinator check): from `LifeQuestV31`,
  `./gradlew :app:assembleDebug --offline` and `./gradlew :app:testDebugUnitTest --offline` both
  failed before any compilation with:
  `ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.`
  No Java installed, no `ANDROID_HOME`/`ANDROID_SDK_ROOT`, no SDK directory found, no `gradlew`
  runnable here. This is an environment failure, not a code verdict.
- Toolchain pairing (by version, NOT compile-verified): AGP 8.10.0 is the minimum supporting
  compileSdk 36; Gradle 8.11 is AGP 8.10's minimum; JDK 17 required. Kotlin/KSP/Room/Compose BOM/
  Navigation/lifecycle/WorkManager/CameraX pinned — nothing else upgraded.
- Static verification (coordinator re-ran, all files): string-aware brace/bracket/paren balance
  **0/0 across all 50 `.kt` files** (main + test + androidTest; checker strips comments, string,
  char and raw-string literals). Import sweep per file: every file using `Box` imports it; every
  WorkManager cancel is `cancelUniqueWork` (8 sites in `Reminders.kt`, incl. both deferred names).
  Greps on main source: `setExpedited` 0, `FastOutLinearEasing` 0, `cancelUniquePeriodicWork` 0,
  `TakePicturePreview` 0, gallery pickers (`GetContent`, `PickVisualMedia`, `ACTION_PICK`) 0,
  `fallbackToDestructiveMigration` 0, `allowMainThreadQueries` 0, direct battery-exemption
  references 0, `INTERNET` permission 0 (sole `INTERNET` mention is a `CameraScreen.kt` comment
  stating the app has none), `Log.` calls 0, `@Ignore` annotation 0 (one hit is a comment warning
  against adding it), `initialValue` only in `InfiniteTransition.animateFloat` (legal) — never in
  `animateFloatAsState`.
- `Models.kt` diff vs V30: **byte-identical** (formulas untouched). `Entities.kt` diff: identical.
  `Daos.kt` diff: only the 3 new `@Query` methods. `StoreEconomy.kt`: byte-identical to V29.
  Diff vs V30 is limited to the files listed in §3 (plus `release/`, `tools/`, `gradlew`,
  `gradlew.bat`, test/androidTest trees). V27–V30 features grep-confirmed present: `repeatRule`,
  `seriesStreak`, `DailyActivityPrefs`, `Routines`, `Follow Tomorrow`, `recommendActivitiesForPlayer`,
  `conciergePicks`, `UniformGridTile`, Store LazyColumn with 0 `verticalScroll` in StoreScreen,
  onboarding gate, `allowBackup=false`, all 16 routes reachable (home, quests, field detail,
  create, quest detail, cleared, lost, challenges, store, purchases, progress, goals, profile,
  settings, onboarding, camera).
- Test summaries: **none ran**. Counts are annotations, not results: 66 JVM `@Test` + 14
  instrumented `@Test` = 80 total. See §5 for the split and the first-failure risks.

## 5. Manual QA (honest: not run here; matrix in `release/`)

`release/MANUAL_QA_MATRIX.md` has 88 numbered rows, every row PENDING with Actual/Evidence blank
by design: clean install, skip/complete onboarding, force-stop/relaunch, populated update install,
API 26/13+/15/16, compact/large/foldable/tablet, portrait/landscape, font scaling 1.0–2.0,
TalkBack, full camera matrix (grant/deny/permanent-deny/cancel/retake/rotate/low-storage/no-camera/
background/process-death/cleanup), full quest lifecycle incl. DST/timezone/clock-change/restart/
double-taps, full Store/Wallet matrix, full notification matrix incl. channel-disabled/reboot/
force-stop/cold-warm links/privacy titles, offline/app-switcher/interruption/process-death/
storage-pressure/update.

UI-test implemented vs manual-only (tests slice, carried verbatim into the checklist):
- IMPLEMENTED (13 UI): (1) card→detail, no purchase on tap; (2) detail→confirm→purchase,
  UI + DB exactly-once (1000→990, 1 PurchaseEntity, 1 COIN ledger row of −10); (3) insufficient
  balance + level gate; (4) wallet Ready→Enjoyed/Expired; (7) onboarding persist/skip/returning-user;
  (9) back navigation incl. Purchases→Store→Home without duplication; (10) goal/quest/wipe-cancel
  dialogues; (5) quest creation only.
- MANUAL-ONLY with reasons: (5) start-proof/end-proof/completion/reveal — real CameraX hardware;
  (6) cancelled/denied/failed capture — system permission dialog + CameraX failure injection, not
  drivable by the Compose harness; (8) notification tap cold+warm + stale-link fallback — OS
  notification-shade interaction + PendingIntent delivery (needs UiAutomator, out of scope);
  (7) save-failure/"Retry saving" UI — forcing a Room/prefs failure would need a production test
  hook (verify by hand, e.g. storage-full device).
- Likeliest Mac-run first-failure points (unobserved, stated by the tests slice): the
  "Browse all (129)" label if catalogue size changes; bottom-bar/Tab taps if a Material component
  does not merge semantics as assumed (fallback: the `tapCard` ancestor matcher); Home's infinite
  anatomy animation vs test idle — tests use `waitUntil`, but if a run hangs on Home, run the
  emulator with animator scale 0.
- Migration test: `MigrationTest.migrate9To10_preservesAllDataAndReconciles` is written but
  **BLOCKED, not runnable yet** — `app/schemas/` and `androidTest/assets/` do not exist here, and
  no schema JSON was hand-written (a mismatch would fail Room validation and be fabrication).
  Unblock steps (also in the test header and checklist §5): (1) build this tree once
  (`./gradlew :app:assembleDebug`), confirm `ls app/schemas/com.lifequest.app.core.database.LifeQuestDb/`
  shows `10.json` (use whatever `ls app/schemas/` shows if the subfolder differs — do not guess);
  (2) from a pre-V27 tree only, set `exportSchema=true` + add
  `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`, build, then
  `cp <v9-tree>/app/schemas/com.lifequest.app.core.database.LifeQuestDb/9.json LifeQuestV31/app/schemas/com.lifequest.app.core.database.LifeQuestDb/9.json`
  — never hand-edit either JSON; (3) copy both JSONs into
  `app/src/androidTest/assets/com.lifequest.app.core.database.LifeQuestDb/` (fallback one-liner
  `androidTest.assets.srcDirs += files("$projectDir/schemas")` noted as NOT added by the tests
  slice — a one-line Mac-run follow-up if the copy is not picked up); (4) run only
  `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.lifequest.app.MigrationTest`
  (passes only with all integrity checks + `validateMigration=true`). If no pre-V27 tree exists on
  the Mac, the migration test stays blocked until one is reconstructed.

## 6. Data safety

- **No schema change, no migration, no wipe.** DB v10, as in V27–V30. The only database-adjacent
  change is `exportSchema=true` (compile-time JSON export, not a runtime change). New onboarding
  preferences live in SharedPreferences (`lifequest_v31_prefs`), NOT Room — so no migration is
  needed (the prompt says "with a migration where needed"; here it is not needed). Name/fields/goal
  reuse existing `PlayerEntity`/`GoalEntity` columns; no new columns.
- **Purchase/ledger invariants:** every coin mutation now writes a ledger row (buy, Exchange both
  directions, Forge, season claim, mark-enjoyed, challenge completion, daily +5 in-app and via
  notification action, rescue has no coin movement). `LedgerReconcile.kt` sums COIN + SEASON kinds;
  EXCHANGE is excluded-and-counted by design (mixed legs, no leg marker). Pre-existing anomaly
  note: shields forged before V31 lack a ledger row, so reconciliation honestly reports −150 per
  such shield; from V31 onward Forge writes its row.
- **Evidence privacy/retention:** in-app CameraX capture only, JPEG directly to private
  `filesDir/evidence/`, never gallery, never public media, never uploaded. COMPLETED quests:
  auto-deleted 30 days after `completedAt` by the daily `EvidenceCleanupWorker` (timestamps kept;
  user can delete settled photos anytime from detail or Settings). DEAD quests: **never
  auto-cleaned** — no settlement timestamp exists (`QuestEntity` has no `deadAt`/`settledAt`;
  deadline ≠ settlement time because the app may be closed for days after a quest dies; deriving
  one would be guessing, and schema is frozen). DEAD evidence is manually deletable from detail.
  Old thumbnails load from their stored paths (same directory, same naming scheme, same columns;
  viewer is format-agnostic). No `Log.` calls exist anywhere in main source.
- **Backup behaviour:** `allowBackup="false"` — the device-only promise is now true. A lost phone
  means lost data unless the user keeps their own device backup outside the app (stated in Settings
  Privacy text and the privacy draft).
- **Permission inventory (source manifest, merged manifest must be re-checked after a real build):**
  `CAMERA` (in-app evidence capture only), `POST_NOTIFICATIONS` (contextual reminders; denial
  never blocks quests), `RECEIVE_BOOT_COMPLETED` (local re-scheduling after reboot);
  `android.hardware.camera required=false`. **No `INTERNET`**, no location/contacts/microphone/
  storage/accounts/ads permissions. Exported: only MainActivity (MAIN/LAUNCHER); both receivers
  `exported=false`; no deep-link intent filters (routing is via `lq_route` extras); no foreground
  services; no native libraries/`.so` files (nothing to rebuild for 16 KB pages).
- **Dependencies:** all offline AndroidX/Kotlin (Compose BOM 2024.09.00, Navigation 2.7.7,
  Lifecycle 2.8.4, Room 2.6.1, DataStore 1.1.1, CameraX 1.3.4, WorkManager 2.9.0, coroutines 1.8.1,
  splashscreen 1.0.1). No analytics/ads SDK, no remote config, no dynamic code loading, no HTTP
  client. Test-only deps listed in §3. No "nothing ever leaves the device" claim is made beyond
  what this source-manifest + dependency audit supports; the merged manifest is an owner check.
- **Android 16 audit:** no `enableEdgeToEdge()` and no per-screen inset consumption, but the window
  is not edge-to-edge and the single Scaffold's padding is consumed at NavHost level, so no content
  is expected to be trapped under bars as shipped — device confirmation on API 36 left open.
  Predictive back safe (zero back-handler overrides; Navigation Compose handles it). Notification/
  permission behaviour unchanged except B3/B8 items above.

## 7. Release deliverables

- Delivery zip: `~/workspace/your_files/LifeQuest-Android-V31.zip` — full LifeQuestV31 project
  (project folder `LifeQuestV31/` at zip root, including `release/` docs, this file, `tools/`,
  tests and androidTest trees). Verified after zipping: byte size, file count, versionCode 310 /
  31.0.0-v31 inside the zip, `WHATS_NEW_V31.md` + `release/` present (see coordinator report).
- **AAB/APK: NOT generated here** — blocked (no SDK/Java/signing key). Owner action with exact
  steps in §8. No hashes invented.
- No signing material, keystore, password, machine path, test credential or demo content exists
  in this tree or the zip.

## 8. Owner actions (in order)

1. **Wrapper jar (verbatim):** on a Mac with JDK 17 installed, from inside `LifeQuestV31`, run
   `gradle wrapper --gradle-version 8.11` (generates the jar and regenerates/overwrites the wrapper
   scripts to official 8.11 versions, superseding the hand-written scripts), then
   `./gradlew --version` (must print Gradle 8.11). Only then can a real build be attempted there.
2. **Clean build:** `./gradlew :app:assembleDebug` (then `:app:assembleRelease` for the release
   variant). If the AGP "newer plugin for compileSdk 35"-style notice appears, it is a notice,
   not an error — do not upgrade to chase it. First compile-check items (flagged by reading, not
   by a failed build): local-function declarations inside the Settings Personalization section
   lambda, Home's local `setActivityEnabled`, Room `withTransaction` resolution, `popUpTo("home")`
   + `launchSingleTop` in the deep-link builder, Room `EXISTS → Boolean` mapping.
3. **Run the tests:** `./gradlew :app:testDebugUnitTest` (66 JVM tests), then
   `./gradlew :app:connectedDebugAndroidTest` on an emulator/device (13 UI tests + migration test
   after the §5 schema steps). If a UI run hangs on Home, run the emulator with animator scale 0.
4. **Verify Play Console version-code history before upload:** 310 assumes no higher code was ever
   uploaded. A public `1.0.0` name is an owner decision, not something to do blindly — the prompt
   conditions it on matching actual first-release/Play history, which is unknown here.
5. **Sign the bundle:** create/own the release keystore and sign the AAB (no keys in this tree).
6. **Host the privacy policy:** fill in the OWNER TODO fields in `release/PRIVACY_POLICY_DRAFT.md`
   (name, contact email, HTTPS URL) and publish it at that URL; do not ship the draft URL as live.
7. **Finish Play Console declarations:** Data safety answers (verify against the merged manifest
   after a real build — see `release/DATA_SAFETY_ANSWER_SHEET.md`), listing assets from
   `release/PLAY_STORE_LISTING_DRAFT.md` (8 real-capture screenshots, no staged fake data),
   content rating, and the mandatory closed test if applicable (12 testers / 14 days for new
   personal accounts — an owner/Console task).
8. **Run the 88-row manual QA matrix** (`release/MANUAL_QA_MATRIX.md`) on real hardware incl. a
   budget phone (the user's test device class) and API 26 / 33+ / 35 / 36, and record actuals.
9. **Optional, separate:** plan an iOS port if wanted (`release/IOS_READINESS_NOTE.md`) — no
   rewrite is started in V31.

## 9. Remaining P2 backlog (separated from blockers, never claimed done)

Weekly planning/calendar surface; full local export/import; home-screen widgets and notification
actions beyond Mark-done; broader decorative/celebration variants; dedicated routine overview
(V27 Routines filter covers the core need); challenge `difficulty`/`duration` fields silently
dropped on load; stale demand-pricing comment; Cleared duplicate price path; Progress year heatmap
composing all 364 day cells at once; chip semantics; shimmer gate; swallowed `seriesId` write.
