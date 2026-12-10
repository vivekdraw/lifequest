# PHASE4_V34 — Offline heuristics (Phase 4, user-approved)

Same version **34.0.0-v34, versionCode 340, DB v12**. No migration.
No routes, no dock/onboarding changes. No INTERNET, no AI keys, no
new dependencies. Formulas, prices, penalties, unlock rules, and all
XP/coin amounts are untouched — nothing here changes any reward or
invents a new one.

Phase 4 is the spec's §4 "AI features" built ONLY as deterministic
offline heuristics, per the user's standing offline + realistic
decision. Live Gemini/OpenAI, Nemesis generator, rivals,
leaderboards, combo XP multipliers, and dynamic XP balancing were
declined (the last two would break the spec formulas, which are the
contract).

## A. Forge v2 — stemming (ForgeEngine.kt + ForgeEngineTest.kt)

`detectField` now stems both input tokens and keywords (keywords
stemmed once at init). One stemmer pass applies rules (1)–(7) in
order, and the pass repeats until stable (each changing pass strictly
shortens the word, so it terminates): (1) `ies`→`y` (len>4);
(2) `ing` dropped + doubled final consonant collapsed (len>5);
(3) `ied`→`y` (len>4); (4) `ed` dropped + doubled consonant
collapsed (len>4); (5) `es` dropped only after s/x/z/ch/sh (len>4);
(6) trailing `s` dropped except `ss` (len>3); (7) trailing `e`
dropped (len>2). Scoring (stem-hit counts), tie-break (Field.entries
order), OTHER fallback, and `splitSteps` (never rewords) are
unchanged. 30+ new base-form keywords added across all 9 fields; no
stem is shared between fields (verified). KDoc rewritten: the old
"no stemming" claim is gone. Remaining known gap, documented in the
KDoc: practice/practising s/c mismatch (`practic` vs `practi`).

Tests: file held 26 tests, not 27. 8 new black-box tests added
(34 total). One pre-existing test had to change: it asserted
`reading`/`workouts` → OTHER, which directly contradicts the
required stemming cases; it was renamed and its two assertions
replaced with equivalent non-matching words. All other 25 existing
tests untouched. Tests written, NOT run here (no JVM).

## B. Mascot lines (MascotLines.kt + MascotLinesTest.kt + 2 insertions)

Pure-Kotlin `MascotLines.pick(deadToday, pendingToday,
completedToday, totalToday, streakDays, hour, dayOfYear, tapIndex)`.
First-match-wins priority: lost-today (supportive, never shaming,
never mentions lost XP) → all-done → streak ≥ 7 → hour bucket
(morning 5–11 / afternoon 12–16 / evening 17–21 / night) → general.
59 unique lines (recovery 8, all-done 8, streak 7, each bucket 7,
general 8). Deterministic: `(dayOfYear + tapIndex + category salt)
mod category size`. No XP/coin words anywhere.

UI: one tappable centred line (bodySmall, SoftViolet) below the
health pill on Home and below the mascot-state card on Character
Sheet, each with its own tap counter cycling the line. Inputs reuse
already-observed data only (Home's `settledToday` is the completed
count — verified at HomeScreen.kt:243). No other Home/Character
changes. Tests cover determinism, non-empty categories, total ≥ 50,
and the XP/coin ban. Written, NOT run here.

## C. Best-time hints (CreateQuestScreen.kt + hub WorkloadToolSection)

Pure local history. Threshold ≥ 3 completed quests (with non-null
`completedAt`), else nothing renders. Buckets match Home's
bestHourBucket (morning/afternoon/evening/night); ties resolve to the
earliest bucket. Create: one line under the field chips, recomputed
on field change — "You usually finish {field} quests in the
{bucket}." Hub: one line under the Workload planner header — "Your
best finishing time is usually the {bucket}." (a clean spot existed,
so the hub hint was placed, not skipped). Both are pure insertions
(0 removed lines). No quest/economy change.

## D. Weekly Chronicle (LifeIntelligence.weeklyChronicle + card)

Pure function taking ONLY a `WeeklyReviewReport` — no new
computation, no new reads, no division. 3–5 plain sentences: window
completion counts; on-time share only when a denominator exists;
strongest/neglected fields only when the report carries them;
planned-vs-capacity only when availability is known; forward
sentence from the report's own first recommendation title, else a
generic fresh-window line. No XP/coin/level/score/diagnosis wording.
Card "Your week, in words" at the top of WeeklyReviewSection; all
existing cards byte-identical (0 removed lines). 5 tests added to
the existing LifeIntelligenceTest.kt (empty week, on-time omission,
no rewards wording, capacity gating, field/next-step sourcing).
Written, NOT run here.

## E. Reminder copy (NotificationCopy.kt + Reminders.kt + test)

Pure-Kotlin `NotificationCopy`: `questReminder(kind, questTitle,
timeText, extraMin, streakDays)` and `streakReminder(streakDays)`.
18 supportive variants: 3 per quest kind (early / 5min-soon /
starting-now) chosen deterministically by quest title + kind hash,
and 3 per streak tier (1 / 2–6 / 7+). Early wording keeps today's
extraMin hour/minutes phrasing; titles quote the quest; timeText
used as today. No variant contains XP/coin/penalty/lost/fail
(case-insensitive, verified). Check-in data never appears.

Wiring: QuestReminderWorker and StreakWorker non-hidden branches
only. Hidden branches byte-identical ("Reminder" / "Open the app…").
Quiet-window deferral, channels, priorities, pending intents, and
scheduling untouched. React/CheckIn/test-alert/DailyActivity
workers untouched. Note: the quest worker has no player input, so it
passes `streakDays = 0` and quest copy never mentions streaks (no
new inputData keys added). 14 tests written, NOT run here.

## F. Forge auto-subtasks — NOT DONE (refused, not retried)

Slice F (attaching `starterPlan` subtasks to Forge-added quests in
ForgeScreen.kt) was refused by a safety policy during its attempt.
Per that refusal it was NOT retried, rephrased, or routed around.
`ForgeScreen.kt` is byte-identical to FIXED-22 — verified by diff.
This feature is absent from this round; it needs the user's word in
a later turn if they want it attempted again. Nothing else was
changed to compensate.

## Verification (coordinator, independent of slice reports)

- Build-audit skill re-read before verifying.
- String-aware scanner (`tools/v32_scanner.py`): 0/0 unbalanced on
  85 files under `app/src` (81 before + 4 new files).
- Diff vs FIXED-22 zip: exactly the files above differ, plus 4 new
  files (MascotLines.kt, NotificationCopy.kt, MascotLinesTest.kt,
  NotificationCopyTest.kt). `Models.kt`, `Engines.kt` (except the
  chronicle function inside `LifeIntelligence.kt`, which is pure
  insertion — 0 removed lines), `StoreEconomy.kt`,
  `PurchaseEngine.kt`, camera, completion, `FocusStarterSheet.kt`,
  React/CheckIn/DailyActivity workers, routes, dock, onboarding
  untouched. No `getStateFlow` added. No new INTERNET references
  (manifest unchanged). Zero TODOs added (only pre-existing V28
  resolved-TODO comment in Engines.kt).
- Version 340 / DB 12 confirmed. No migration in this round.
- NOT compiled, NOT unit-tested, NOT device-tested here: no
  Android SDK/Java on this machine. Mac build + `./gradlew
  testDebugUnitTest` required before calling anything passing.

## Proof spots (check on the phone)

1. Forge: type "studying and running" — field detects Academic for
   studying / Fitness for running; "organising" finds Discipline.
2. Home + Character Sheet: tap the violet line under the mascot —
   it cycles to a new supportive line; lose a quest today and the
   line turns to recovery wording (no shaming, no XP mention).
3. Create: pick a field with 3+ finished quests — the best-time
   hint appears under the field chips; with fewer, nothing shows.
4. Hub workload planner: the best-finishing-time line sits under
   the section header.
5. Weekly review: "Your week, in words" card on top, plain
   sentences, no scores.
6. Reminders: quest/streak notifications read warmer and vary by
   quest; hidden (quiet) reminders still show the plain text.
