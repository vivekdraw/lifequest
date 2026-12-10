# LifeQuest V27 — What's New (27.0.0-v27, versionCode 270, DB v10)

Built on LifeQuestV26 (including the V26-FIXED Store performance fixes).
Nothing in V26 was removed: shields, Forge, radar, pause mode, persistent
favourites, overlay, scanner, cascade, neon bars, animated counter and
LifeQuestMotion transitions are all untouched. StoreScreen.kt is
byte-identical to V26. No new dependencies, no INTERNET permission, fully
offline. Package: com.lifequest.app.

## Verification (all confirmed before delivery)

1. **MIGRATION_9_10 SQL matches QuestEntity 1-for-1.** Entity fields and
   migration columns/defaults are identical: repeatRule TEXT NOT NULL
   DEFAULT 'NONE'; repeatDays TEXT NOT NULL DEFAULT ''; seriesId INTEGER
   NOT NULL DEFAULT 0; seriesStreak INTEGER NOT NULL DEFAULT 0; subtasks
   TEXT NOT NULL DEFAULT ''. Table name verified as `QuestEntity` in
   Entities.kt; migration pattern copied from the existing MIGRATION_8_9
   style and registered in `addMigrations`. DB version 9 → 10.
2. **Balance check 0/0.** A string/comment-aware brace/bracket/paren
   balance check (skips string/char literals and comments) reports OK on
   all 11 modified .kt files, zero mismatches, zero unclosed.
3. **Explicit imports everywhere.** Every new symbol has an explicit
   import in its file (LocalDate/LocalTime/ZoneId/DayOfWeek, org.json,
   Toast, LazyRow/items, AlertDialog/OutlinedTextField state, WorkManager
   worker classes, notification builder pieces). No extension function is
   called by fully-qualified path; no imports were appended at end of file.
4. **Forbidden-pattern greps, all clean:** zero `setExpedited`, zero
   `FastOutLinearEasing` (only the allowed `FastOutLinearInEasing` in
   Motion.kt), zero `initialValue` passed to `animateFloatAsState` in any
   modified file, zero `@Ignore` on computed functions (the one grep hit
   is the pre-existing comment in Entities.kt explaining why @Ignore must
   NOT be used). `lockAt()`, `isLocked()`, `endTime()` stay pure functions.
5. **Diff vs LifeQuestV26 is limited to intended files:** build.gradle.kts
   (version lines only), Entities.kt, LifeQuestDb.kt, Engines.kt,
   StatusRefresh.kt, Reminders.kt, MainActivity.kt (app-start scheduling
   only — see below), CreateQuestScreen.kt, HomeScreen.kt,
   QuestDetailScreen.kt, QuestBoardScreen.kt, Brain.kt, plus this file.
   StoreScreen.kt UNCHANGED (V26-FIXED LazyColumn performance intact).
6. **Not compiled here:** there is no Android SDK on this machine, so the
   project could not be built here. The user should build/install and
   confirm on their phone, as with V26.

## Version decision

The brief said versionCode 27, but V26 already uses versionCode 260.
versionCode 27 would be a downgrade and Android would refuse to install
V27 over V26. V27 therefore uses **versionCode 270, versionName
"27.0.0-v27"**, and nothing else in build.gradle.kts was changed.

## 1. Schema + migration

`core/database/Entities.kt` — QuestEntity gains, all with defaults so
every existing constructor call site keeps compiling:
- `repeatRule: String = "NONE"` ("NONE"/"DAILY"/"WEEKDAYS"/"WEEKENDS"/"CUSTOM")
- `repeatDays: String = ""` (comma-separated ISO day numbers, Mon=1..Sun=7)
- `seriesId: Long = 0L`, `seriesStreak: Int = 0`
- `subtasks: String = ""` (newline-separated "0|text" / "1|text")

`core/database/LifeQuestDb.kt` — version 10 + MIGRATION_9_10 (see §1 above).

## 2. Recurring engine

`core/engine/Engines.kt` — new `RecurringEngine` object:
- `nextScheduledStartFor(q)`: null when repeatRule is NONE; otherwise
  preserves the exact LocalTime of `scheduledStart` (system zone) and finds
  the next LocalDate after the quest's own date matching DAILY (tomorrow),
  WEEKDAYS (Mon–Fri), WEEKENDS (Sat–Sun) or CUSTOM (DayOfWeek value in
  repeatDays; java.time MONDAY=1..SUNDAY=7 matches the spec numbering).
- `spawnNext(db, ctx, q, completed)`: inserts the next occurrence with
  status UPCOMING, fresh (all-open) subtasks, seriesId = q.seriesId (or
  q.id when 0), seriesStreak = q.seriesStreak + 1 when completed else 0,
  and re-schedules reminders via `ReminderScheduler.schedule(...)` in
  try/catch. Dedup: an open (UPCOMING/ACTIVE/PENDING) quest with the same
  seriesId on the same local date blocks a second spawn — so a PENDING
  transition followed by a DEAD transition creates exactly one copy.
- Hook verified, not invented: the real completion function is
  `ProgressionEngine.completeQuest(q, onTime)` in Engines.kt. It now takes
  an optional third parameter `ctx: Context? = null` (existing call sites
  unaffected); QuestDetail's end-camera flow passes its context, so
  completing a recurring quest spawns the next one. Spawning on user
  completion happens regardless of Sanctuary pause (a user action, not a
  refresh).

`core/engine/StatusRefresh.kt` — the existing Sanctuary pause guard
(paused → return early) is untouched, so no settling and no spawning
while paused. When a recurring quest settles to PENDING or DEAD, the
refresh now also calls `spawnNext(..., completed = false)`. The same
settle-spawn was added to QuestDetail's own deadline-transition effect
(also deduped), so a quest that slips while its detail page is open
behaves the same as one settled on app start.

## 3. Create screen

`feature/quest/CreateQuestScreen.kt` — note: the real file lives under
`feature/quest/`, not `feature/quest-create/`. Real state names used:
`title`, `minutesText`, `field`, `diff`.
- Top "1-Tap Routine Templates" LazyRow: built-ins 📚 Study Block 45m
  (ACADEMIC/MEDIUM), 💪 Workout 30m (FITNESS/MEDIUM), 🧹 Room Reset 15m
  (DISCIPLINE/EASY), 💻 Deep Work 60m (CAREER/HARD), plus the user's top
  4 most-completed quest titles from history (completed quests grouped
  by title, count desc, take 4; field/difficulty/minutes from the latest
  completed instance). Tapping a chip fills title/minutes/field/difficulty
  and sets repeatRule = "DAILY".
- Repeat picker inside the "When does it start?" card: Once (NONE) ·
  Every Day (DAILY) · Weekdays (WEEKDAYS) · Weekends (WEEKENDS) · Custom
  (CUSTOM). CUSTOM shows 7 circular M T W T F S S buttons toggling
  repeatDays entries, highlighted in `fieldColor(field)` when selected.
- Subtasks input inside the "Anything to add? (optional)" card: text
  field + "+ Add step" button appending to a checklist, each step with a
  ✕ to remove it. On save it serializes to the "0|text" newline format.
- seriesId approach (ONE consistent approach): after insert returns the
  id, a recurring quest is updated with `seriesId = id`, so the chain has
  a stable id and spawned copies inherit it via the spawn rule.

## 4. Home

`feature/home/HomeScreen.kt`:
- "⚡ Daily Activity Reminders" card directly ABOVE "Today's Quest".
  Compact neon rows + "+ Add" button opening a dialog (title, emoji,
  hour, minute). Tapping a row checks it off for today (✓ + "+5 🪙"
  feedback; the row uses the existing `bounceClick` spring scale — no
  heavy new animation). Each row also offers edit (✎, pre-filled dialog),
  enable/disable toggle, and delete (✕).
- CompactQuestRow upgrades (verified: CompactQuestRow is Home-private,
  so the "↪ Tomorrow" chip is Home-only): repeat badge "🔁 Daily" /
  "🔁 Weekdays" / "🔁 Weekends" / "🔁 Custom" when repeatRule != "NONE",
  plus " · 🔥 N" when seriesStreak > 0; mini counter "☑ done/total" when
  subtasks are present. Quick "↪ Tomorrow" chip on UPCOMING quests moves
  scheduledStart +86_400_000L, keeps status UPCOMING, re-schedules
  reminders (try/catch), and shows a Toast confirmation ("Moved to
  tomorrow at [time] — reminder updated.").

## 5. Quest detail

`feature/questdetail/QuestDetailScreen.kt` — real action callbacks used:
`startCam` / `endCam` launchers and the existing `message` state for
confirmations (the file's own confirmation mechanism).
- Subtasks card (only when subtasks are non-blank): tappable checkbox
  rows + a done/total progress bar. Checking writes the updated subtasks
  to Room immediately (copy+update).
- Rollover & snooze bar, ONLY when status == UPCOMING: "↪ Follow
  Tomorrow" (scheduledStart +86_400_000L, status stays UPCOMING,
  reschedule, confirmation message) + "⏰ +30m" and "⏰ +1h" pills (shift
  scheduledStart, re-arm reminder, confirmation message).
- Series control, ONLY when repeatRule != "NONE": pill "🔁 Repeats
  {rule lowercase} · Streak {seriesStreak}" + "Stop repeating" text
  button setting repeatRule = "NONE" (and clearing repeatDays) on that
  quest only.

**Stop-repeating semantics:** stopping turns that one quest back into a
one-time quest. It does NOT delete already-spawned future occurrences —
they are their own quests and are kept.

## 6. Quest board

`feature/questboard/QuestBoardScreen.kt` — verified the real filter
implementation (string filter state: "ALL"/"DONE"/"NOT_DONE"/"DEAD" with a
LazyRow of FilterChips). Added a 5th chip "🔁 Routines" ("ROUTINES"):
when selected, only quests with repeatRule != "NONE" are listed. All
other filters are unchanged.

## 7. Daily activity reminders — data + scheduling

ONE home: `core/notifications/Reminders.kt` (DailyActivityPrefs,
DailyActivityScheduler, DailyActivityWorker, next to the quest reminders
they mirror — not split across Motion.kt).
- `DailyActivityPrefs` on its own SharedPreferences file
  ("lifequest_daily_activities", separate from CelebrationPrefs'
  "lifequest_prefs" — no key collisions). Stores id, title, emoji, hour,
  minute, enabled, lastDoneEpochDay as JSON via org.json, so titles
  containing commas or newlines are safe.
- Seeds 4 defaults on first run ONLY (when no list was ever stored):
  💧 "Drink water & hydrate" 09:00, 🧘 "5-min posture & stretch break"
  14:00, 📖 "15-min reading / review" 18:00, 📝 "Plan tomorrow's top
  quest" 21:00.
- Scheduling follows the file's existing worker/notification patterns
  (same channel, PendingIntent style, unique-work naming
  "daily-activity-<id>", REPLACE policy). Each enabled activity gets a
  daily ping at its hour:minute (next occurrence if today's time passed,
  else today); the worker shows the notification and re-schedules the
  next day's ping. NEVER any `setExpedited` on delayed work.
- Boot: the codebase already has a BootReceiver pattern for quest
  reminders (registered in AndroidManifest with RECEIVE_BOOT_COMPLETED),
  so it was extended to also re-schedule activities. App start: activities
  are also re-scheduled in MainActivity next to the existing
  `StatusRefresh.refreshAndAssign` call.
- Check-off (Home card tap): if not already done today
  (lastDoneEpochDay != today's epoch day), sets lastDoneEpochDay = today,
  awards +5 coins (player copy+upsert) and logs to TransactionEntity
  using the exact existing ledger pattern (verified against the Store
  buy flow: `TransactionEntity(kind = "COIN", amount = ..., reason =
  ...)`) with reason "Daily activity: [title]". Tapping an already-done
  activity does nothing — no double award.
- Midnight reset is automatic: done state derives from
  lastDoneEpochDay == LocalDate.now().toEpochDay(); no worker needed.

## 8. Coach

`core/engine/Brain.kt` — verified the real function names: `createThought`
and `questThought` exist as briefed. Where a thought is about a specific
quest, `questThought` now prepends a habit-chain acknowledgement for
recurring quests: "Making this a daily routine is how you stop relying
on motivation — set it once, then just show up." Tone-label-free per the
V24 Coach v3 rule (no motherlike/fatherlike/teacherlike/harsh/soft labels
anywhere in UI) and gentle language only.

## 9. Subtask helpers

ONE place: `Subtasks` object in `core/engine/Engines.kt`, used from
Create (serialize), Detail (parse/serialize) and the Home counter
(count). Parses "0|text\n1|text" into (checked, text) pairs, serializes
back, counts done/total, and resets all to open. Blank lines are dropped;
items without a "|" are treated as open text.

## Adaptations forced by the real code (brief vs reality)

- Create screen path is `feature/quest/CreateQuestScreen.kt`, not
  `feature/quest-create/` (brief path did not exist).
- Completion function verified as `ProgressionEngine.completeQuest(q,
  onTime)` — hooked there with an optional `ctx` parameter rather than
  inventing a second completion path; QuestDetail passes its context.
- TransactionEntity fields verified as kind/amount/reason/refId/at; the
  ledger pattern was copied from the Store buy flow.
- Daily-activity home chosen as Reminders.kt (not Motion.kt), since the
  worker/scheduler/channel patterns all live there.
- Boot receiver already existed, so it was extended rather than a new
  receiver invented. App-start scheduling added in MainActivity next to
  the existing refresh call (hence MainActivity.kt in the diff).
- Home confirmations use Toast for the row-level "↪ Tomorrow" chip
  (HomeScreen has no per-row message state to reuse); QuestDetail uses
  its existing `message` state, as the brief's check-first rule required.
- `DayOfWeek.values()` is used instead of `.entries` (Java enum safety).
- The brief's "via the real completion path" spawn also covers the
  detail page's own deadline transition, deduped against the refresh
  spawn, so behaviour is identical whichever path settles a quest first.
- One known interaction, by design per the brief's dedup rule: if a
  recurring quest settles to PENDING first (spawning the next occurrence
  with streak 0) and is then completed late, the completion spawn finds
  the already-spawned copy and does not create a second one — so that
  copy keeps streak 0 rather than the completed streak. No duplicates
  are ever created.

## Strict-rule compliance

- WorkManager: no `setExpedited` anywhere; every
  `ReminderScheduler.schedule(...)` call wrapped in try/catch.
- Compose: only `FastOutLinearInEasing` (via existing Motion tokens);
  no `initialValue` passed to `animateFloatAsState`; no Brush+Color mix
  in any conditional background (both branches Color); only allowed
  `padding()` overloads; `weight()` only inside RowScope; local vals
  declared before use; shared vals hoisted out of nested lambdas; no
  extension called by fully-qualified path; imports inserted beside the
  existing import blocks.
- StoreScreen.kt untouched; no V26 feature removed; recomposition
  scopes kept light and particle counts unchanged (60fps on TECNO LJ7
  goal preserved — no new particles or heavy animations added).
