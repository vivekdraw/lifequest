# LifeQuest V53 — 30-Day Plan + Notifications That Actually Arrive

**Version:** 53.0.0-v53 (versionCode 530) — `app/build.gradle.kts:14-15`
**Database:** v13 → v14 (`LifeQuestDb.kt:371`, `MIGRATION_13_14` at `LifeQuestDb.kt:180`)
**Date:** 13 November 2026
**Base:** LifeQuest V52 (folder matches its zip exactly; V53 is additive)

> **Honest status first:** this build was written and statically verified on
> this machine, but **NOT compiled, NOT run, and NOT tested on a phone
> here** — there is no Android SDK / Java on this VM. The 67 tests in
> Slice F are written but unrun. The Mac build is required before
> anything below can be called verified (§9–§10).

## What the PDF asked for

The uploaded PDF (`30_day_personal_timetable_and_hobby_tracker_build_prompt.pdf`,
22 pages) is a 30-day personal timetable and execution plan,
**13 Nov–12 Dec 2026** (college Mon–Fri 9:00–17:15, Tuesday ends 14:30;
assignments Data Analytics practical file + DCN due 16 Nov; practicals
23–30 Nov; finals from 4 Dec; gym 5 days/week; communication 15 min
daily; GenAI 242h; DSA 100h; sleep target 23:00–06:30), plus a §10
build prompt: extend the existing app (inspect first, don't rebuild)
with sections Today / Calendar / Tasks / Subjects & Exams / Courses /
Habits / Review — and, from the user's message on top of the PDF,
**fix notifications** (they were not arriving properly), make their
wording creative like Zomato/Swiggy, and make them arrive even when
the app is closed, like all other apps.

V53 was built in slices A–C, E and F. **Slice D was refused by a safety
policy before doing any work and was NOT built — see §2.** Slice F is
this note plus the tests.

## 1. What was built, per slice

### Slice A — data (Room, phases, seed)

- **13 new Room entities** — `app/src/main/java/com/lifequest/app/core/database/PlanEntities.kt`
  (table name = class name for every entity):
  `PlanTaskEntity` (:19), `PlanSubtaskEntity` (:48), `SubjectEntity` (:57),
  `TopicEntity` (:68), `ExamEventEntity` (:81), `PracticalExperimentEntity` (:96),
  `CourseEntity` (:119), `HabitEntity` (:137), `HabitLogEntity` (:149),
  `FocusSessionEntity` (:160), `DailyReviewEntity` (:174),
  `WeeklyReviewEntity` (:186), `CalendarBlockEntity` (:203).
  All plan fields are plain Strings/Ints/Longs/Booleans — no new enum
  types, no converters needed.
- **PlanDao** — `app/src/main/java/com/lifequest/app/core/database/PlanDaos.kt:17`
  (`db.plan()` — `LifeQuestDb.kt:387`).
- **Migration v13→v14, CREATE TABLE only** — `LifeQuestDb.kt:180-368`
  (13 `CREATE TABLE` statements, one per entity, plus the unique
  `stableKey` indexes Room generates; the migration is registered in
  the chain at `LifeQuestDb.kt:392`). No schema JSON was hand-written;
  Room exports it at compile time.
- **Phases (pure Kotlin, Asia/Kolkata)** —
  `app/src/main/java/com/lifequest/app/core/engine/PlanPhases.kt`:
  `KOLKATA` (:17), `PlanPhase` enum (:20-28: BEFORE,
  ASSIGNMENT_COMPLETION, PRACTICAL_PREPARATION, PRACTICAL_EXAM_WINDOW,
  FINAL_EXAM_PREPARATION, FINAL_EXAM_PERIOD, AFTER), `phaseOf` (:30),
  `phaseLabel` (:43, the PDF's exact phase names), `phaseRange` (:55,
  e.g. `"13–16 Nov"`), `isCollegeDay` (:68), `todayKolkata` (:72),
  `dayStringKolkata` (:76). Phase windows: 13–16 Nov assignment
  completion, 17–22 Nov practical preparation, 23–30 Nov practical
  window, 1–3 Dec final-exam preparation, 4–12 Dec final-exam period.
- **Seed** — `app/src/main/java/com/lifequest/app/core/database/PlanSeed.kt:14-19`
  (`object PlanSeed`, `suspend fun seedIfNeeded(db, ctx)`).
  Idempotent two ways: a SharedPreferences flag
  (`"plan_seed_v53_done"`) short-circuits repeat runs, AND every insert
  is check-then-insert on its `stableKey`, so a second run — flag or no
  flag — creates nothing new. The flag is set only after ALL inserts
  succeed. See §5 for the seeded data.

### Slice B — Plan hub + Today tab

- **Plan hub** — `app/src/main/java/com/lifequest/app/feature/plan/PlanHubScreen.kt`:
  7-tab pill row (:60: Today, Calendar, Tasks, Subjects, Courses,
  Habits, Review). Calendar tab is a 30-day day-list (:204-225), not a
  month grid. Habits and Review are placeholders — see §2.
- **Route** — `app/src/main/java/com/lifequest/app/MainActivity.kt:613-615`:
  `composable("plan") { PlanHubScreen(db, nav) }` — a child route, not a
  bottom-bar destination (`DOCK_TABS` untouched, :120-125).
- **Home entry** — one "30-Day Plan" card at the end of the Home scroll:
  `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt:856-876`
  (`nav.navigate("plan")` at :874).
- **Today tab** — `app/src/main/java/com/lifequest/app/feature/plan/PlanTodayTab.kt`:
  max **3 MITs, never more** (:116-123, :277-291; ranking at :742-768 —
  overdue critical first, then due within 48h, then practical/exam
  prep, then scheduled subject work); next block, nearest deadline,
  class schedule, gym / recovery line (:454: "Gym planned today ·
  60–75 min" / "Recovery day — no gym planned"); communication habit
  as three fixed 5-minute ticks — Read aloud / Explain a concept /
  Review recording (:75-79, :461-484) writing to `HabitLog`;
  focus timer 50/75/90 min (:201-202, :506-511) writing a
  `FocusSession`; end-of-day check-in writing `DailyReview`
  (:129-134, :325); "Start next task" → Tasks tab; overload warning
  (:168-174, :234-238: planned minutes vs 990 free minutes
  06:30–23:00 after college); **missed tasks are never auto-rolled**
  (:176-178, :664-723) — each missed task offers four explicit
  choices: Reschedule (moves to tomorrow), Reduce, Defer, Discard.

### Slice C — Tasks / Subjects / Practical / Courses

- **Tasks** — `app/src/main/java/com/lifequest/app/feature/plan/PlanTasksScreen.kt`:
  grouped by status (:169); conflict check `findPlanTimeConflict`
  (:656) against real COLLEGE blocks + ExamEvents, with the PDF
  timetable (Mon–Fri 09:00–17:15, Tue 09:00–14:30) as fallback when
  no blocks exist; blank-title guard (:613); submitted / verified
  toggles (:596-603, saved at :406-407).
- **Subjects** — `app/src/main/java/com/lifequest/app/feature/plan/PlanSubjectsScreen.kt`:
  topics + readiness (counted from the topics you add — nothing
  pre-filled, :152); mock scores stored as `"Mock — "` lines in
  `SubjectEntity.notes` (:60-61, :83, :422); exam events add/edit
  (:209).
- **Practical & viva** — `app/src/main/java/com/lifequest/app/feature/plan/PlanPracticalScreen.kt`:
  experiments with aim / requirements / procedure / code / expected
  output / observations / errors / viva questions / confidence /
  last-practised / no-notes-attempt / status (:51-57); window banner
  23–30 Nov; viva-question editing in place (:358-397);
  no-notes-attempt switch (:431-434).
- **Courses** — `app/src/main/java/com/lifequest/app/feature/plan/PlanCoursesScreen.kt`:
  hours vs mastery kept separate (:51-56, :85: "Hours logged are not
  mastery — mastery is what you produced"); paused toggle
  (`CourseEntity.paused` is a manual flip only, :64); add-progress
  writes a `FocusSession` + notes line; DSA mastery checklist is
  `rememberSaveable` UI state keyed by course id (:116-122) — the
  durable record is the `FocusSession` row, not the checklist.

### Slice E — notifications (the fix for "not coming properly")

- **Exact alarms** — `app/src/main/java/com/lifequest/app/core/notifications/ExactAlarmScheduler.kt`:
  `canScheduleExact` (:81, `AlarmManager.canScheduleExactAlarms()` is
  the source of truth on API 34+, :86), `scheduleExact` (:122) via
  `setExactAndAllowWhileIdle` (`RTC_WAKEUP`, :127), `rearmAll` (:168)
  re-scheduling every pending exact alarm from the live DB
  (quests within 7 days, plan assignments due within 2 days, tasks
  planned today/tomorrow, exams within 7 days, bedtime, next task).
  `ExactAlarmReceiver` (:427-473) reloads the row fresh and rebuilds
  the copy before posting, gates on `shouldNotifyNow`, and defers
  (never drops) when the gate says no; `ExactAlarmActionReceiver`
  (:475+) provides "Start focus" / "Snooze 15 min" / "Done" — Done
  only on plan tasks/habits, **never on quests** (quest completion
  stays camera-only).
- **Plan reminders** — `app/src/main/java/com/lifequest/app/core/notifications/PlanNotify.kt`:
  assignment reminders due−1 day 20:00 + due day 08:00 (:96);
  exam reminders day-before 20:00 + exam morning 06:45 (:123);
  bedtime 22:45 daily (:146); next-task reminder 15 min before start
  (:175, :195). Every schedule goes exact-first, WorkManager one-shot
  fallback (`PlanReminderWorker`, tag `"plan-reminder"`, :224) —
  exactly one path per event.
- **Copy** — `app/src/main/java/com/lifequest/app/core/notifications/NotificationCopy.kt`
  (extended; the file already existed in V52): 8 new template
  functions, 6 templates each, rotated by day-of-year (`% 6`):
  `questStart` (:278), `questPreStart` (:282), `assignmentDue` (:286),
  `examReminder` (:290), `bedtime` (:296), `habitNudge` (:300),
  `streakWarm` (:304), `focusNudge` (:308), plus fixed
  `testReminder` (:312). No XP/coin/reward words in quest copy —
  worth stays hidden.
- **Routing** — `app/src/main/java/com/lifequest/app/core/notifications/Reminders.kt`:
  `ReminderScheduler.schedule` (:253) routes the 5-minute and
  at-start quest alerts through the exact path when allowed, else
  the existing WorkManager one-shots — exactly one path per event,
  and the stale WorkManager copy is cancelled when the exact alarm
  is used; the early (extra-minute) reminder stays WorkManager.
  `shouldNotifyNow` (:147) + `deferredUntilMillis` (:177) are the
  central gate (sleep 23:00–06:30, quiet window, college hours for
  PLAN; bedtime is always admitted). `BootReceiver` (:452) calls
  `rearmAll` FIRST on reboot, then the existing WorkManager
  re-schedulers. `LifeQuestApp.onCreate` calls `rearmAll` in
  try/catch (`LifeQuestApp.kt:38-41`).
- **Preferences** — `app/src/main/java/com/lifequest/app/core/notifications/NotificationPrefs.kt`:
  bedtime key `notif_bedtime` (:30), `bedtimeEnabled` default **true**
  (:54), quiet window default off (:57). Prefs-only for bedtime —
  see §2.
- **Manifest** — `app/src/main/AndroidManifest.xml`: `SCHEDULE_EXACT_ALARM` (:7)
  and `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (:8) added;
  `ExactAlarmReceiver`, `ExactAlarmActionReceiver`, `BootReceiver`
  registered with `exported=false` (:15-19). **No INTERNET
  permission** — the app stays fully offline.
- **Settings** — `app/src/main/java/com/lifequest/app/feature/profile/SettingsScreen.kt`:
  "Exact alarms & battery" section (:808+): exact-alarm status row
  (:817-837), battery-exemption row (:845-861), "Send a test
  reminder (exact alarm)" button (:873, fires in 10 seconds).
  Existing toggles unchanged. The pre-existing test row
  ("Send test notification") is untouched (:748-767).

### Slice F — tests + this note

- 5 new test files, 67 tests — see §9 and the "Tests" section at the end.
- This note (`V53_UPDATES.md`).

## 2. What was NOT built — read this before testing

- **Slice D entirely — NOT built, NOT to be retried by re-asking.**
  A safety policy refused it before any work was done. That means
  V53 has **no Habits screen** (no gym check-in, no sleep tracking
  UI), **no Weekly Review form**, **no Insights screen**, and **no
  import / export / backup code anywhere** (0 matches for
  import/export/backup in the plan files). The hub says so on the
  tin: `PlanHubScreen.kt:133-138` — Habits: "Habits, sleep tracking
  and gym check-ins are not in V53 yet." Review: "Weekly review,
  insights and import/export are not in V53 yet." The data tables
  for these (`HabitEntity`, `HabitLogEntity`, `WeeklyReviewEntity`)
  exist from Slice A and the Today tab writes `HabitLog` /
  `DailyReview` rows, but there is no screen to view or run them.
- **Bedtime toggle has no Settings UI row.** `NotificationPrefs.bedtimeEnabled`
  (`NotificationPrefs.kt:54`, default ON) is prefs-only. The 22:45
  bedtime nudge is scheduled by `rearmAll` whenever the pref is on,
  but there is no switch in Settings to turn it off — that needs a
  later slice (and a conscious product decision, since the plan's
  sleep target is part of the timetable).
- **Habit alarms are not auto-scheduled.** The copy and the Done
  action exist (`NotificationCopy.habitNudge`, `ExactAlarmScheduler`
  `"HABIT"` branch), but no scheduler emits habit alarms in V53 —
  no habit time was specified in the PDF (the communication habit
  goes through the task-start path as a plan task). Wiring a daily
  habit time is a product decision for a later slice, not invented
  here (`ExactAlarmScheduler.kt`, `ExactAlarmReceiver` note).
- **Pre-V53 workers were NOT moved to `shouldNotifyNow`.**
  Documented in the code at `Reminders.kt:219-230`:
  `QuestReminderWorker`, `StreakWorker`, `ReactNotificationWorker`,
  `CheckInReminderWorker` and `DailyActivityWorker` keep their
  existing quiet-window checks and deferrals byte-identical in
  behaviour — their checks live on each worker's own fire path (each
  with its own deferred-work name that other code cancels by name),
  and several predate the central gate's sleep/college rules, so
  swapping them would change what users already see (e.g. a quest
  that bypasses quiet would newly hit the sleep gate). Only the
  exact-alarm receiver and the new plan fallback worker call the
  central gate in V53.
- **PLAN_ROUTE discrepancy (found by Slice F, FIXED by the coordinator).**
  Slice E wrote `PlanNotify.kt:45` as `const val PLAN_ROUTE = "home"`,
  and its own comment said the Plan hub route was "not yet a registered
  NavHost route" — but Slice B DID register it:
  `composable("plan") { PlanHubScreen(db, nav) }` at
  `MainActivity.kt:615`. The coordinator changed `PLAN_ROUTE` to
  `"plan"` and corrected the comment (`PlanNotify.kt:35-38`), so
  plan/exam/bedtime notifications now open the Plan hub.
  (The `"home"` default inside `ExactAlarmReceiver` is a fallback for
  specs that carry no route at all — it is not part of this fix.)
- **Two stale sentences in Settings (found by Slice F, FIXED by the coordinator).**
  They described the pre-V53 all-WorkManager world; both are now reworded:
  `SettingsScreen.kt:573` — "Reminders are scheduled on this phone
  only (exact alarms, with WorkManager as a fallback); nothing is sent
  to a server." — and `SettingsScreen.kt:727` — "Quest start alerts
  and plan reminders use exact alarms when allowed, so they fire at
  their time; other reminders use WorkManager and may be a few minutes
  late."

## 3. Notifications: why they didn't arrive, and what changed

**Root cause (verified in the V52 tree).** Before V53, every
reminder was WorkManager, and the code itself said so — "WorkManager
is approximate". WorkManager does not promise a minute; with the app
closed — especially on a budget TECNO with aggressive battery saving —
its work is deferred or killed, so notifications never arrive. There
was no `AlarmManager` usage, no `SCHEDULE_EXACT_ALARM` permission,
and the battery-exemption permission had been removed in V31.
Channels existed (quest HIGH, daily DEFAULT, streak LOW, react LOW,
checkin LOW) and quiet-hours prefs existed (default off), but the
delivery path itself was the problem.

**The fix.** Time-critical reminders now go through
`AlarmManager.setExactAndAllowWhileIdle` (`RTC_WAKEUP`) —
`ExactAlarmScheduler.kt:122-127` — so they fire at their minute even
when LifeQuest is closed or the phone is dozing. WorkManager stays
only as the fallback where exact alarms are not allowed, and for the
non-time-critical paths that already used it. Exactly one delivery
path exists per event either way. Channel IDs and importance are
**unchanged** from V52 (`Reminders.kt:70-74` — verified identical
values in both trees), so existing channel settings on the phone
survive the update.

**How to enable it on the phone (plain words).**
1. Install V53 and open it once — opening the app re-arms every
   reminder (`LifeQuestApp.kt:41`).
2. Go to **Settings** (in LifeQuest) → **"Exact alarms & battery"**.
   The "Exact alarms" row should say **Allowed**. If it doesn't, tap
   it — it opens the system "Alarms & reminders" permission screen
   for LifeQuest — turn it on.
3. On the same screen, tap the **"Battery optimisation"** row if it
   says LifeQuest is not exempt — it opens the system battery screen —
   choose **"Don't optimise"** (allow it to run in the background).
   Without this, the phone can still pause LifeQuest when closed.
4. Tap **"Send a test reminder (exact alarm)"** — it should arrive
   in about 10 seconds, even with LifeQuest closed.
5. Also make sure the phone's own notification permission for
   LifeQuest is on (the pre-existing "Send test notification" row in
   Settings reports if it is not).

**If exact alarms are denied:** nothing goes silent. The scheduler
falls back to the existing WorkManager one-shots with the same
title/body (`PlanNotify.kt:69-93`, `Reminders.kt:253+`) — reminders
still fire, they may just be late, exactly as in V52. The Settings
rows show the real state, so a denied permission is visible rather
than mysterious. After a reboot, `BootReceiver` re-arms the exact
alarms first (`Reminders.kt:452-468`).

**Quiet / sleep rules (unchanged behaviour, centralised).**
`shouldNotifyNow` (`Reminders.kt:147-168`): sleep 23:00–06:30 blocks
everything except bedtime; the quiet window (off by default) defers
daily activities and the streak check, while quest start alerts
bypass it by default (user-toggleable); PLAN reminders are deferred
during college hours (09:00–17:15, Tue to 14:30). A deferred
reminder is **re-scheduled for the end of the window, never
dropped** — and re-checked then, so a quest finished meanwhile is
dropped, not posted late.

## 4. Clash resolutions (from the brief — scoped, not re-litigated)

- **PDF "no points / streaks / penalties" applies to the NEW plan
  habits only.** The existing quest streak / XP / coins from V49
  are untouched. Plan habits log `HabitLog` rows with no punitive
  streaks and no penalties (`PlanEntities.kt:137-147`).
- **"Avoid decorative gamification" applies to the calm Plan screens
  only.** The rest of the app keeps its existing look; no new hex
  colours were introduced anywhere in V53 (hex set verified
  identical to V52 — §9).
- **Drag-and-drop → edit-in-place.** The PDF allows it; tasks,
  topics, exams and experiments are all edited in place in their
  screens. No drag-and-drop was built.
- **Plan dates use Asia/Kolkata explicitly** (`PlanPhases.kt:17`,
  `ExactAlarmScheduler.KOLKATA`, `shouldNotifyNow` / `deferredUntilMillis`
  in `Reminders.kt:147-217`); the rest of the app keeps
  `systemDefault`.
- **F-22 and the 3 V51 DST findings are out of scope** for V53
  (F-22 refused 4× before; the DST items cannot fire in IST).
- **Focus Room untouched** — the Plan has its own inline 50/75/90
  timer in the Today tab (`PlanTodayTab.kt:506-511`); it does not
  touch the Focus Room.

## 5. Seed data (what a fresh Plan hub contains)

Seeded once, on first Plan hub open (`PlanSeed.kt:19`), idempotent
(flag + stableKey check-then-insert). Counts verified by reading
the seed and by the Slice F androidTest:

- **2 critical assignments, due 16 Nov, target ready 15 Nov:**
  "Data Analytics practical file" (7 checklist subtasks) and
  "Digital Communication & Networking assignment" (6 checklist
  subtasks). Both `CRITICAL`, `ASSIGNMENT`, `NOT_STARTED`.
- **8 subjects:** Data Structures & Algorithms; Data Analytics;
  Digital Communication & Networking; Optimization Techniques;
  Emerging Technologies; C++ / Programming for Problem Solving II;
  Java / PPS II; Communication Skills for Engineers II.
  No topics are pre-filled — readiness is counted from the topics
  you add.
- **2 courses, both paused:** Tute Dude GenAI — 242h total
  (14,520 min); Apna College DSA — 100h total (6,000 min). Both
  `completedMin = 0`, `paused = true` (independent targets paused
  23 Nov–12 Dec per the plan).
- **3 habits:** Communication practice — 15 min, daily; Gym —
  75 min, Mon/Tue/Thu/Fri/Sat; Sleep 23:00–06:30, daily.
- **2 exam events, and nothing else — no invented dates:**
  practical window 23 Nov (`"exam-practical-window"`) and finals
  start 4 Dec (`"exam-finals-start"`). Individual paper dates are
  added by the user when announced — see §6.
- **27 calendar blocks:** 5 college (Mon/Wed/Thu/Fri 09:00–17:15,
  Tue 09:00–14:30); 9 study windows (campus free periods, tentative
  and editable); 1 Tuesday deep-work block (15:15–16:45, inside the
  after-classes window); 5 gym blocks (Mon/Tue/Thu/Fri 17:45–19:00,
  Sat 15:30–16:45 — Wed + Sun are recovery); 7 morning-routine
  blocks (every day 06:30–08:45).

Deviations from the brief, as built (all deliberate, recorded here
so they are not "found" later as bugs): **13 entities, not 14** —
the brief enumerated 13, so no 14th was invented; `seedIfNeeded`
is `suspend`; the communication 5+5+5 breakdown has **no schema
field** — it is three fixed labels in the Today tab
(`PlanTodayTab.kt:75-79`); the stored task-type vocabulary is
`"CODING"`, not `"CODING_PRACTICE"` (`PlanEntities.kt:22`).

## 6. How to enter official exam dates

When the college announces a date, add it in the app — V53 never
invents one:

1. Open the **30-Day Plan** card on Home → **Subjects** tab.
2. Scroll to **Exam events** → add an event: pick the subject,
   the kind (PRACTICAL or FINAL), and the **exact date** (and start
   time if announced).
3. That exact event **overrides the generic preparation block** and
   becomes the next paper: it shows in the Subjects tab, it drives
   the exam reminders (day-before 20:00 + exam morning 06:45), and
   a study window placed over its start time is flagged as a
   conflict in the Tasks tab (`findPlanTimeConflict`,
   `PlanTasksScreen.kt:656`).

The two seeded rows (practical window 23 Nov, finals start 4 Dec)
stay as window markers; add the real per-subject dates alongside
them as they are announced.

## 7. Import / export / backup: NOT in V53

Saying this plainly, because it is easy to misread the PDF as a
promise: **import, export and backup/restore are not in V53.**
Slice D, which owned them (with the Habits screen, Weekly Review
form and Insights), was refused before any work was done, and there
is no import/export/backup code in the tree. Do not describe them
as available, and do not test for them — the hub's Review tab says
"import/export are not in V53 yet" (`PlanHubScreen.kt:138`).

## 8. The PDF's 12 acceptance criteria, mapped honestly

| # | Criterion (PDF §10) | V53 |
|---|---|---|
| 1 | Existing features still work | **UNVERIFIED here** — Mac build + phone check required. No existing feature was intentionally changed (see §9 for what was checked statically), but nothing was run. |
| 2 | Calendar covers 13 Nov–12 Dec | **YES** — `PLAN_START`/`PLAN_END` (`PlanPhases.kt:24-25`), 30-day day-list tab (`PlanHubScreen.kt:204-225`). |
| 3 | Two critical assignments due 16 Nov / ready 15 Nov | **YES** — seeded, §5; also covered by `PlanSeedIdempotencyTest`. |
| 4 | Practical window 23–30 Nov + finals start 4 Dec visible, no invented subject dates | **YES** — phase windows (`PlanPhases.kt:30-41`), seeded window markers only (§5, §6). |
| 5 | Tuesday early finish + free periods editable | **PARTIAL** — Tuesday college ends 14:30 in the seed and the conflict fallback; free periods are seeded `CalendarBlock`s shown in the Calendar day-list. But there is **no calendar-block editor UI in V53** (no `updateCalendarBlock` call site anywhere in `feature/plan`) — a study window's time changes by editing the task's planned time in the Tasks tab. |
| 6 | Gym five planned days + two recovery, exam-overridable | **PARTIAL** — 5 gym blocks seeded (Mon/Tue/Thu/Fri/Sat), Wed + Sun recovery, and the conflict rule lets an exam win over a gym slot (`PlanConflictTest`). But the **gym check-in UI was Slice D and is NOT built** — there is no way to tick a gym session done in V53. |
| 7 | Communication 5+5+5 | **YES** — three 5-minute ticks in the Today tab, each writing to `HabitLog` (`PlanTodayTab.kt:75-79, :461-484`). |
| 8 | GenAI/DSA hours separate from mastery | **YES** — hours tracked on `CourseEntity`, mastery via linked subject/topics + a UI-only DSA checklist (`PlanCoursesScreen.kt:51-56, :116-122`). |
| 9 | Max 3 MITs | **YES** — capped in ranking and in display (`PlanTodayTab.kt:116-123, :277-291`). |
| 10 | Missed tasks not auto-rolled | **YES** — missed tasks wait for an explicit Reschedule / Reduce / Defer / Discard (`PlanTodayTab.kt:176-178, :664-723`). |
| 11 | Backup / export works | **NO** — not built (Slice D refused). See §7. |
| 12 | Key flows pass tests | **NOT RUN here** — 67 tests written (Slice F), no SDK on this VM to run them. |

## 9. Verification (run by Slice F on this VM — static only)

- **Scanner** (`tools/v32_scanner.py`, string-aware balance check over
  the whole tree): **118 `.kt` files, 0 unbalanced** — 113 before Slice
  F's 5 new test files, 118 after. A balance check is not a compile;
  it only proves brackets close.
- **Version:** `versionCode = 530`, `versionName = "53.0.0-v53"`
  (`app/build.gradle.kts:14-15`).
- **DB:** `version = 14` (`LifeQuestDb.kt:371`), `MIGRATION_13_14`
  (`LifeQuestDb.kt:180`), 13 `CREATE TABLE` statements inside it —
  one per new entity; migration registered in the chain
  (`LifeQuestDb.kt:392`).
- **`getStateFlow`: 0** occurrences in main, test and androidTest
  sources (no re-introduction of the V34-FIXED-19 failure mode).
- **rememberSaveable:** every use site imports it from
  `androidx.compose.runtime.saveable`; **0 wrong-package imports**
  (`import androidx.compose.runtime.rememberSaveable` — the V47
  failure — appears nowhere).
- **No new hex values:** the set of `#RRGGBB` literals in
  `app/src/main/java` is **identical to V52** (diff of the sorted
  sets is empty); the Plan screens reuse the existing palette.
- **Mascot identical to V52:** md5 of every file in
  `app/src/main/res/drawable-nodpi/` matches V52 byte-for-byte
  (no differs, none missing).
- **Exact alarms present:** `setExactAndAllowWhileIdle` at
  `ExactAlarmScheduler.kt:127`; `canScheduleExactAlarms()` guard at
  `:86`; `SCHEDULE_EXACT_ALARM` in the manifest (`AndroidManifest.xml:7`);
  `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` at `:8`; receivers
  registered `exported=false` (`:15-19`); no `INTERNET` permission
  (only the pre-existing comment saying so).
- **Channel IDs unchanged:** `CHANNEL_QUEST = "quest_reminders"`,
  `CHANNEL_DAILY = "daily_activities"`, `CHANNEL_STREAK =
  "streak_evening"`, `CHANNEL_REACT = "ai_react_prompts"`,
  `CHANNEL_CHECKIN = "checkin_reminders"` — identical values in V52
  and V53 (`Reminders.kt:70-74`).
- **Dock still 5 tabs:** `DOCK_TABS` = home / quests / create /
  store / progress (`MainActivity.kt:120-125`); "plan" is a child
  route, not a tab.
- **Existing workers still present:** `QuestReminderWorker`,
  `StreakWorker`, `ReactNotificationWorker`, `CheckInReminderWorker`,
  `DailyActivityWorker`, `EvidenceCleanupWorker`
  (`Reminders.kt:383, :470, :589, :680, :916, :1014`) plus the new
  `PlanReminderWorker` (`PlanNotify.kt:224`).
- **No new test dependency:** `build.gradle.kts` test deps are
  unchanged (JUnit 4.13.2 + org.json for tests); no Robolectric was
  added — which is why the seed test is an androidTest (§Tests).
- **No compile-blocking error found by Slice F's reading** — but
  that is a reading, not a build. Nothing here was compiled.

## 10. Mac / phone proof spots (check in this order)

1. **Confirm the installed version is 53 first.** If a page below
   looks unchanged, suspect a stale install before suspecting the
   build — replace the folder, **do NOT uninstall** (data survives
   a replace; an uninstall wipes the Room database).
2. Open the **30-Day Plan** card on Home. The hub opens on Today
   with the current phase shown, the **2 seeded assignments due
   16 Nov**, **8 subjects**, **2 courses** (GenAI 242h, DSA 100h,
   both paused).
3. Today tab: **max 3 MITs** (never a 4th row), next block, nearest
   deadline, class schedule, gym/recovery line, communication
   5+5+5 ticks, focus timer (50/75/90).
4. Calendar tab: college blocks Mon–Fri (Tue ending 14:30), the
   practical window 23–30 Nov, **no invented subject dates** —
   only the two window markers.
5. Open the app on a test date (change the phone date, or wait):
   the phase changes at 13 / 17 / 23 Nov, 1 / 4 Dec, and after
   12 Dec the plan reads "Plan Complete".
6. In Tasks, add a plan task and set its time over a college block
   (e.g. Monday 10:00–11:00) → a **conflict is shown** and saving
   without acknowledging it is refused; a time after 17:15 saves
   cleanly.
7. Miss a plan task (leave one planned yesterday undone) → it is
   **NOT auto-moved**; the Missed section offers Reschedule /
   Reduce / Defer / Discard.
8. Tick a communication part → it is logged (no penalty, no
   streak talk); complete a focus session → a `FocusSession` row
   is written.
9. **Notifications, app CLOSED:** set a quest starting soon and a
   plan task due tomorrow; close LifeQuest completely; both
   reminders arrive **on time** (not late, not missing). Tap one —
   a quest opens the quest; a plan one opens the Plan hub.
10. **After a reboot**, reminders are re-armed (set a reminder,
    reboot, confirm it still fires).
11. Turn exact alarms **off** in Settings → the fallback still
    fires (possibly late, never silent); turn them back on.
12. Battery-exemption row shows the real state; "Send a test
    reminder (exact alarm)" arrives in ~10 seconds with the app closed.
13. Habits and Review tabs show the **"not in V53 yet"**
    placeholders — that is the expected, honest state, not a bug.
14. Data survives: upgrade over V52 (replace, do not uninstall)
    and confirm quests, store, streak and the seeded plan are all
    still there.

**What was NOT verified here:** the Mac build (compile), any test
run, and every proof spot above. If the build fails on the Mac,
fix by root cause and count — one wrong import can read as many
errors — do not re-guess.

## Tests (Slice F)

Five new files, **67 tests, written but UNRUN here** (no Java /
Android SDK on this VM — run on the Mac with
`./gradlew testDebugUnitTest` and
`./gradlew :app:connectedDebugAndroidTest --tests "com.lifequest.app.core.database.PlanSeedIdempotencyTest"`):

- `app/src/test/java/com/lifequest/app/core/engine/PlanPhasesTest.kt`
  (19 tests) — every phase boundary both sides (12 Nov → BEFORE …
  13 Dec → AFTER), labels/ranges, college weekdays, and the
  Asia/Kolkata midnight boundary (`dayStringKolkata` for
  2026-11-13T00:30+05:30 vs 2026-11-12T23:30+05:30 gives different days).
- `app/src/test/java/com/lifequest/app/core/engine/PlanRecommendTest.kt`
  (7 tests) — the MIT ranking order, pinned through the pure `phaseOf`
  helper. **Honest limit, recorded here:** `rankSuggestedMits` is a
  `private` function in `PlanTodayTab.kt:746`, so it has no direct
  unit test and none was invented — these tests pin the date-ordering
  premises each tier depends on (overdue-critical, due-within-48h,
  practical/exam windows, scheduled-today), and the "max 3" cap is
  likewise untested at unit level.
- `app/src/test/java/com/lifequest/app/feature/plan/PlanConflictTest.kt`
  (16 tests) — `findPlanTimeConflict` called directly (internal,
  same package): study over a college block flagged (incl. Tuesday's
  14:30 finish), touching boundaries not flagged, PDF-timetable
  fallback when no blocks exist, weekend clear, gym blocks never
  trigger a college conflict, a window covering an exam start
  flagged (exam overrides the slot), date-specific blocks, bad dates.
- `app/src/test/java/com/lifequest/app/core/notifications/PlanNotificationCopyTest.kt`
  (18 tests) — all 8 new template functions + `testReminder` render
  non-empty with real data; no XP/coin/reward words in any quest
  template or any new variant; rotation proven through the variant
  lists (all 6 titles differ per list — the public functions pick by
  today's day-of-year, which cannot be injected, so they are checked
  for same-day determinism instead); day-word ("today" / "tomorrow" /
  "in 5 days") and exam-kind ("final paper" / "practical") wording.
  The pre-V53 quest/streak wording stays covered by the existing
  `NotificationCopyTest` in the same package.
- `app/src/androidTest/java/com/lifequest/app/core/database/PlanSeedIdempotencyTest.kt`
  (7 tests) — **androidTest on purpose**: the project has no
  Robolectric, so Room cannot run on the JVM. In-memory Room +
  `ApplicationProvider` context, following the existing
  `StreakMaintenanceDbTest` pattern. Seeds twice with the flag set
  (short-circuit path) and twice with the flag cleared
  (check-then-insert path) — same row counts both ways (2 tasks,
  13 subtasks, 8 subjects, 2 courses, 3 habits, 2 exams, 27 blocks)
  — plus content checks: assignments due 16 Nov / ready 15 Nov,
  courses paused at 242h / 100h, college Mon 540–1035 / Tue 540–870,
  exactly 2 exam events (no invented dates).

**Deliberately NOT written:** `PlanImportDedupTest` — import does
not exist in V53 (Slice D refused), so there is nothing to test for
deduplication. Writing it would have invented the feature it claims
to cover.

## Files changed in V53 (by slice, for the Mac build)

- Slice A: `core/database/PlanEntities.kt` (new), `PlanDaos.kt` (new),
  `PlanSeed.kt` (new), `LifeQuestDb.kt` (v14 + migration),
  `core/engine/PlanPhases.kt` (new), `app/build.gradle.kts` (530).
- Slice B: `feature/plan/PlanHubScreen.kt` (new), `PlanTodayTab.kt`
  (new), `MainActivity.kt` (plan route), `feature/home/HomeScreen.kt`
  (one card).
- Slice C: `feature/plan/PlanTasksScreen.kt`, `PlanSubjectsScreen.kt`,
  `PlanPracticalScreen.kt`, `PlanCoursesScreen.kt` (all new).
- Slice E: `core/notifications/ExactAlarmScheduler.kt` (new),
  `PlanNotify.kt` (new), `NotificationCopy.kt` (extended),
  `Reminders.kt` (routing + gate + BootReceiver), `NotificationPrefs.kt`
  (bedtime key), `AndroidManifest.xml` (2 permissions + 3 receivers),
  `LifeQuestApp.kt` (rearmAll on start),
  `feature/profile/SettingsScreen.kt` (exact-alarm + battery rows).
- Slice F: 5 test files above + this note. Slice F edited **no**
  slice code and created **no zip**.
