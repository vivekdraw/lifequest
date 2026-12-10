# LifeQuest V49 — Streak, React, Forge (user-decided features)

- Version: **49.0.0-v49, versionCode 490** (version x 10 rule)
- Baseline: LifeQuestV48, verified byte-identical to
  `LifeQuest-Android-V48-FIXED.zip` (296 entries, `diff -r` = 0, correct
  `saveable` import at HolographicMascot.kt:50, BUILD_FIX_V48.md present)
  before copying. LifeQuestV48 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change (streak fields,
  `subtasks` field, and React prefs all already exist).
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build +
  phone checks required, including `./gradlew testDebugUnitTest` first
  (new streak tests included, unrun); do not call it passing.

## Decisions (user's own taps, 2026-10-31 — do not re-litigate)

1. **Streak rule = "Any quest finished"** — any quest completed (on-time
   OR recovery) marks the day active.
2. **React = "Hub + fixed count"** — notifications from the hub path ONLY,
   with the gate/count bug fixed. NO background trigger.
3. **Forge = "Let me pick first"** — show candidate subtasks, the user
   picks which ones attach. NOTHING attaches automatically.

## Slice 1 — Streak maintenance (closes audit F-04)

- `core/engine/Engines.kt` — the only production file touched.
  - Lines 31–45: new pure top-level `streakAfterCompletion(
    currentStreakDays, lastActiveDay, today, yesterday): Pair<Int,
    String>`, extracted pure so the date rules are JVM-testable without
    a database.
  - Lines 143–144: `todayString` now comes from
    `LifeIntelligence.dayString(now)` — literally the same call the
    StatusRefresh reset logic uses (was `completionDate.toString()`,
    value-identical, same instant, same system zone); plus
    `yesterdayString = LifeIntelligence.dayStringDaysAgo(now, 1)`.
  - Lines ~179–182: inside the transaction, after the already-COMPLETED
    guard and the DEAD guard, the transition is computed and folded
    into the SAME Player upsert that writes the award
    (`streakDays = streakDaysAfter, lastActiveDay = lastActiveDayAfter`).
    One upsert, no second write. The XP for this completion still uses
    the PRE-completion `player.streakDays` for `streakBonus`, unchanged.
- Transition table (as implemented, no `onTime` filter anywhere):

  | `lastActiveDay` vs today | Result |
  |---|---|
  | == today (2nd quest same day) | streak unchanged, day unchanged |
  | == yesterday | streak + 1, day = today |
  | blank, or any older day (whole day missed) | streak = 1, day = today |

- Only a fresh completion reaches the code: the already-COMPLETED replay
  returns stored awards before it, and a DEAD quest returns Failure with
  no write.
- **Paused (Sanctuary) users: nothing special needed.** Verified by
  reading: `isPaused` is checked only in `StatusRefresh.refreshAndAssign`
  (early return) and in UI screens. The completion path has no pause
  gate — a paused user can still finish a quest via the end camera, and
  the existing code comment already states completion-time recurrence
  spawning happens "regardless of Sanctuary pause (a user action, not a
  refresh)". A paused user who finishes a quest marks the day active
  like anyone else; the refresh's shield-spend/reset logic still runs on
  unpause exactly as before.
- **StatusRefresh reset/shield logic untouched** — it can now actually
  fire (a missed day spends a shield or resets to 0). **Formulas
  untouched** — `streakBonus` now goes live as a consequence of streaks
  existing; it was NOT retuned.
- **Displays read the live value already** (no UI redesign): Home HUD
  (`HomeScreen.kt:377`, `player?.streakDays ?: 0`), Progress header/ring,
  Coach lines, hub orb. The V25 streak-flame pulse
  (`Celebrations.kt:495–498`, `FlamePulse`, fires when the streak number
  changes) now triggers on growth because `streakDays` actually changes.
- Tests (written, UNRUN here — no JVM/Android SDK on this VM):
  - `app/src/test/.../core/engine/StreakMaintenanceTest.kt` (69 lines,
    7 cases, fixed dates Thu 2026-10-29 / Fri 2026-10-30 / Sat
    2026-10-31 — verified weekdays): fresh day blank → 1; stale → 1;
    0-with-yesterday → 1; same day → unchanged; next day → +1; 1 → 2;
    missed day → restarts at 1.
  - `app/src/androidTest/.../core/engine/StreakMaintenanceDbTest.kt`
    (120 lines, in-memory Room, `ctx = null` so no reminder/recurrence
    side effects): the live `completeQuest` path — streak lands in the
    same upsert as the award, second quest same day unchanged,
    already-completed replay awards nothing and touches nothing,
    recovery (late) completion still counts, DEAD quest refuses with no
    streak write.
  - Deviation: the brief asked for all five transitions as JVM tests,
    but the already-completed replay cannot run on plain JVM —
    `completeQuest` needs a real Room database and this project has no
    Robolectric (room-testing is `androidTestImplementation` only). The
    four date transitions are JVM tests of the pure function; the replay
    case is covered end-to-end in the androidTest — the same split the
    codebase already uses for `RecurringEngine`.

## Slice 2 — React hub + fixed count

- **Gate fix — mechanism: post-increment state + strict `>` cap
  comparison** (no separate notify count, no new prefs keys, no
  migration). Root cause: every gate caller passes the state AFTER
  `recordReactionFired` already counted this firing —
  `shouldNotifyReaction`'s own KDoc says "pass the state returned by
  recordReactionFired so the count is exact" — but the comparison was
  `sentToday >= maxPerDay`, which treats the count *reaching* the cap
  as exceeding it.
  - `core/engine/LifeIntelligence.kt` — `shouldNotifyReaction`
    (~line 1180): `>=` → `>`, plus KDoc rewrite documenting the
    counting rule.
  - `core/notifications/Reminders.kt` — `ReactNotificationWorker.doWork`
    (~line 450): the worker's own explicit cap check `>=` → `>`, plus
    comment. This is the Reminders.kt edit the brief anticipated: the
    worker's re-check needed the same fix.
  - Before: maxPerDay=1 → 1st firing persists count=1, gate 1>=1 blocks
    → **0 notifications**. maxPerDay=3 → 3rd firing persists count=3,
    gate 3>=3 blocks → **only 2**.
  - After: count == maxPerDay is the last allowed firing.
    maxPerDay=1: firing 1 → count=1, 1>1 false → enqueue allowed,
    worker passes → posts. Firing 2 → hub's unchanged in-app guard
    (`sentToday >= maxPerDay`, pre-increment) blocks it → **exactly 1**.
    maxPerDay=3: firings 1/2/3 → counts 1/2/3, none > 3 → all three
    enqueue and post. Firing 4 → hub guard blocks → **exactly 3**.
  - Unchanged: dedup + cooldowns, opt-in (default false), maxPerDay
    clamped 1–3 (`coerceIn(1, 3)` on get and set), all reaction copy,
    `recordReactionFired`.
- **Enqueue call site — hub ONLY:**
  `feature/lifeintelligence/LifeIntelligenceHubScreen.kt:1123`,
  inside the existing positive-decision block, after the state is
  persisted (`setReactLastFired` / `setReactSentCounts`):
  `ReactNotificationScheduler.enqueueIfAllowed(ctx, event.eventKey(),
  today)` (import added at :60). `decideReaction` call sites still
  exactly 1 (hub:1112). NO background trigger, NO new worker, NO new
  periodic WorkManager work.
- **Worker re-check verified by reading:** `doWork` re-checks the gate
  twice against the same persisted post-increment state — the explicit
  cap check (now `>`) and the final `shouldNotifyReaction` call (now
  `>`). At fire time count=1/maxPerDay=1 and count=3/maxPerDay=3 both
  pass and the notification posts; the deferred-after-quiet-window
  re-fire re-reads state and re-checks the same `>` comparisons, so it
  also passes. Before this fix the worker would have dropped the
  maxPerDay-th notification even if it had been enqueued.
- **Check-in data: clean.** The worker posts only the engine's fixed
  strings — title `"LifeQuest"`, body `"A new suggestion is waiting in
  LifeQuest."` — via `reactNotificationTitle()` /
  `reactNotificationBody()`. It never reads the reaction object,
  check-ins, quest titles, or any event data; `eventKey` is used only
  for the unique-work name and notification id. The
  `LOW_ENERGY_HIGH_STRESS` reaction's check-in mention lives only in
  the in-app reaction text (its `whyDetail` states check-in answers are
  shown only inside the app, never in notification text) and never
  reaches the worker.
- Behaviour to note (not a deviation): if the hub fires during the quiet
  window, `enqueueIfAllowed` returns false because
  `shouldNotifyReaction` includes the quiet check — so no work is
  enqueued and the worker's defer-to-quiet-end path never runs for that
  firing. The in-app reaction still shows; only the notification is
  skipped. That is the pre-existing design of `enqueueIfAllowed`, called
  as-is per the brief.

## Slice 3 — Forge pick-first subtasks

- `feature/forge/ForgeScreen.kt` ONLY. `ForgeEngine.kt` untouched (no
  bug forced a change), no other screen/engine/DB file touched, no
  migration, no new routes.
- **Candidates** (line 362): per row,
  `ForgeEngine.splitSteps(row.title).distinct()` recomputed on every
  composition, so editing the title re-derives the picker live. The
  picker renders only when `!added && candidates.size >= 2` (line 396)
  — a single-step title *is* the quest, not a sub-step, so no picker
  shows.
- **Expandable picker** (lines 396–447): a `TextButton` toggles between
  "Add steps" / "Add steps (N picked)" / "Hide steps". When open, each
  candidate is a clickable row using the established QuestDetail ☑/☐
  glyph pattern (green ☑ when picked, grey ☐ when not) — no new
  Material3 Checkbox, no new imports beyond
  `androidx.compose.foundation.clickable` (line 4) and
  `com.lifequest.app.core.engine.Subtasks` (line 42).
- **Nothing attaches without a tick**: `picked` starts empty for every
  new row; unticked candidates are never serialized.
- **Cap 5**: toggle refuses a 6th pick (`row.picked.size < 5`);
  `pickedSubtasksFor` also `.take(5)` (line 184). The splitSteps cap of
  5 makes this belt-and-braces.
- **Stale-pick pruning**: title `onValueChange` drops picks no longer in
  the live candidates (lines ~375–382); `pickedSubtasksFor` (lines
  182–186) re-filters picks against live candidates as the final guard
  at insert time.
- **How Add and Add-all pass picked steps:**
  `insertForgeRow(title, subtasks = "")` (line 153) — new parameter
  defaults to `""`, passed as `subtasks = subtasks` into `QuestEntity`
  (line 165). `pickedSubtasksFor(row)` builds the value via the
  established format: `Subtasks.serialize(picked.map { false to it })`
  → `"0|text"` lines, all open — the same format CreateQuestScreen
  writes. Single Add: `addRowAt` calls
  `insertForgeRow(row.title.trim(), pickedSubtasksFor(row))` (line 193).
  Add-all: `addAllRows` re-reads each row fresh inside the launch and
  calls `insertForgeRow(title, pickedSubtasksFor(row))` per row (line
  211), so each quest gets only its own row's picks. No XP/coin preview
  added anywhere.
- **Rotation survival:** `ForgeRow` gained `picked: List<String> =
  emptyList()` and `stepsOpen: Boolean = false` with defaults (lines
  501–505), so existing `ForgeRow(title, null)` call sites in
  `forgeQuests()` compile unchanged. `ForgeRowsSaver` (lines 97–112)
  now saves 4 elements per row — title, addedId (−1L = none), picked as
  one `"\n"`-joined String, stepsOpen — restored via `chunked(4)`. The
  `"\n"` join is lossless by construction: `splitSteps` splits on lines
  first, so a step can never contain `"\n"`. The whole `rows` list stays
  under the existing `rememberSaveable(stateSaver = ForgeRowsSaver)`
  (line 126). `rememberSaveable` import is the correct
  `androidx.compose.runtime.saveable.rememberSaveable` (line 30); no
  local `get()`/`set()` accessors — all updates are plain derived vals
  + `rows = rows.mapIndexed { … r.copy(…) }` id assignments, per the
  V48-FIXED lessons.
- Deviations from the brief (with evidence):
  1. Screen-side `.distinct()` on candidates (lines 362, 379):
     `splitSteps` does not dedupe ("run and run" → two identical
     steps), which would make ticking ambiguous. Fixed at the call site;
     `ForgeEngine` splitting logic untouched.
  2. `stepsOpen` also persisted in the saver: the brief required only
     picked-steps survival; the open/closed state rides in the same
     4-element saver entry at zero extra cost.
  3. No spec conflict: `PHASE3_V34.md` (§1, lines 22–46) describes
     Forge generally and prescribes no subtask-picker mechanism, so the
     brief's mechanism was followed as written.

## Deliberately NOT changed (V49 scope)

- F-22 (refused 4 times, still open, LOW — ChallengeCatalog.load still
  on Main at StatusRefresh.kt:119, byte-identical).
- Any streak-shield redesign (reset logic untouched); React background
  trigger (none exists); Forge auto-attach (nothing attaches without a
  tick); any engine change beyond the streak-in-completeQuest update and
  the React gate fix; any DB migration; any palette/motion/dock-geometry
  change; shared-element; hidden-worth and camera-only completion rules.

## Files changed (6 + 2 new tests + note)

`app/build.gradle.kts` (490 / 49.0.0-v49),
`app/src/main/java/com/lifequest/app/core/engine/Engines.kt`,
`app/src/main/java/com/lifequest/app/core/engine/LifeIntelligence.kt`,
`app/src/main/java/com/lifequest/app/core/notifications/Reminders.kt`,
`app/src/main/java/com/lifequest/app/feature/forge/ForgeScreen.kt`,
`app/src/main/java/com/lifequest/app/feature/lifeintelligence/LifeIntelligenceHubScreen.kt`,
`app/src/test/java/com/lifequest/app/core/engine/StreakMaintenanceTest.kt` (new),
`app/src/androidTest/java/com/lifequest/app/core/engine/StreakMaintenanceDbTest.kt` (new),
plus this note (`V49_UPDATES.md`, added). No other files differ from the
V48-FIXED zip. LifeQuestV48 still diffs 0 against its zip; nothing
outside LifeQuestV49 was edited.

## Verification (coordinator, after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the
  whole LifeQuestV49 tree: **101 files, 0 unbalanced** (`()=0 {}=0
  []=0`). (Two slices reported 78 files each — their own scoped runs;
  the coordinator's full-tree run is 101: the 99 V48 files + 2 new test
  files.)
- `versionCode = 490`, `versionName = "49.0.0-v49"` in
  `app/build.gradle.kts`; DB `version = 13`.
- Streak writes: only inside `completeQuest` (Engines.kt:182, the award
  upsert) plus the pre-existing StatusRefresh reset (lines 78, 80,
  untouched). One grep hit in `Reminders.kt:283` is a hardcoded
  `streakDays = 0` argument to the notification-copy function, not a
  Player write.
- `enqueueIfAllowed` call sites tree-wide: **exactly 1** —
  `LifeIntelligenceHubScreen.kt:1123` (the other hit is the definition
  in Reminders.kt:412). `decideReaction` call sites still exactly 1.
- `getStateFlow`: 0 tree-wide. Wrong-package
  `import androidx.compose.runtime.rememberSaveable`: 0. No new local
  `get()`/`set()` accessors in changed files (the one `get()` hit,
  LifeIntelligence.kt:119, is pre-existing and identical in V48 — a
  member-property getter, legal). `ViewModel`: 0 (none introduced).
- Hex set comparison (all .kt/.xml): V48 and V49 both 107 values, none
  new, none removed.
- Mascot PNG md5 identical to V48: home
  `bd8968ec5f09eddf70a131ead1d3b46e`, red
  `ad99508025ccae396bb55cd29feb8923`, yellow
  `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- `diff -r` vs the V48-FIXED zip: exactly the 6 files + 2 new test
  files listed above. LifeQuestV48 still diffs 0 against its zip.
- Coordinator read the Engines streak block, both gate diffs, the hub
  call-site diff, the Forge picker/saver/Add sections, and both test
  files directly — composition is as specified (streak after the
  already-COMPLETED and DEAD guards, inside the transaction, same
  upsert; XP still from pre-completion streak; hub state persisted
  before enqueue; `today` defined at hub:131, before the call site).
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First
  Mac step: `./gradlew testDebugUnitTest`, then install and check the
  proof spots below. Do not call this build passing until then. The
  streak tests are UNRUN; the androidTest needs a device/emulator.

## Mac / phone proof spots (check in this order)

1. Complete a quest — streak becomes 1; the Home HUD pill, Progress
   header, and streak ring show 1 (was 0 before this version).
2. Complete a second quest the same day — streak stays 1.
3. Next day, complete another quest — streak becomes 2. (A missed day
   restarts at 1 on the next completion.)
4. Complete a quest late (recovery) — it still counts toward the streak.
5. In the hub, with React opt-in ON and maxPerDay=1, trigger a reaction
   — exactly one notification arrives. With maxPerDay=3, three arrive
   and a fourth does not. React never notifies outside the hub (no
   background trigger exists).
6. Forge: type a goal with "and" or commas (e.g. "run and stretch, read
   10 pages"), open the step picker, tick some steps, Add the quest —
   only the ticked steps appear as its subtasks; unticked steps attach
   nowhere. A single-step title shows no picker.
7. Rotate Forge mid-pick — picks (and the open picker) stay.
8. Data survives: replace the folder and rebuild — do NOT uninstall.
   Quests, coins, XP, purchases, and settings from V48 must still be
   there (DB v13, no migration).
