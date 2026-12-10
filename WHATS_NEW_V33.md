# LifeQuest V33 — Life Intelligence: Local Rules Coach, Check-In, Capacity & Weekly Review (33.0.0-v33, versionCode 330)

**Honest verification status (read first): code complete but NOT build/device verified here.**
This VM has no Java and no Android SDK, so nothing in V33 was compiled, run, or
screenshot-tested in this environment. Nothing in this document is marked PASS
that was not actually run. What was actually run is static only: the bracket
scanner (`tools/v32_scanner.py`) over the whole tree, targeted greps, and
recounts from the catalogue JSONs — see §6. The Mac verification checklist in
§8 is the release gate. Historical `WHATS_NEW_V*.md` files were not touched.
Screenshots: none possible here — none are claimed or fabricated.

**Base:** LifeQuest V32-FIXED-2 (`32.0.0-v32`, versionCode 320, DB v10).
**V33:** `33.0.0-v33`, versionCode **330**, compile/target SDK 36, minSdk 26,
DB **v11 (one additive migration, MIGRATION_10_11 — see §3)**, toolchain
pinned (AGP 8.10.0, Gradle **8.11.1**, Kotlin 2.0.20, Room 2.6.1, Compose BOM
2024.09.00, WorkManager 2.9.0, CameraX 1.3.4). No new dependencies. One new
child route (`intelligence`); the bottom bar still has 5 destinations. No
gameplay, formula, ledger, pricing, or permission changes. No INTERNET
permission added; no account, cloud, or remote AI anywhere.

**What V33 is:** "Life Intelligence" — on-device rules/scoring over data
already on the phone (NOT an LLM, NOT a cloud service, NO freeform chat):
event-aware companion reactions, an optional daily check-in (stress / energy
/ focus self-report), a workload/capacity planner, a goal reality planner,
non-diagnostic overload guardrails, a weekly review with stated
denominators, focus/breakdown tools, and one shared anatomy health state.
All local, all optional where the brief says optional, all deletable where
data is stored. The baseline audit is `V33_AUDIT.md` (slice a, §§1–10) with
the V33 completion record appended (§14) by the final slice; this file is
the final record. Slice attribution in §2 is from the slice task summaries
and code markers, verified by reading the files — no V32 tree was present
here to diff against, so "byte-identical" claims from slice reports are
reported as reported, not independently re-verified.

**Research basis (honest counts):** the V33 benchmark refresh
(`~/workspace/research_notes/lifequest-v33-benchmark/RESEARCH_BENCHMARK_V33.md`,
2026-10-27) scanned **33 listings** and completed **15 deep reviews** from
public material only — no installs, no device testing, no account sign-ins.
The aspirational targets (500 listings / 30–50 deep reviews) were NOT
reached; reasons are recorded in that note. Do not cite larger numbers.
Its §6 health-declaration assessment (check-in plausibly triggers a Play
Health apps declaration) is an **owner-confirmation item, not a legal
determination** — see §7 item 9 and `release/` docs.

---

## 1. Screen-by-screen audit matrix — final state

Legend: **Check** = the device/Mac check that still owns the final word.

| # | Page / surface | Final state (source-verified) | Still needs a device/Mac check |
|---|---|---|---|
| 1 | Splash / gate / icons | Gate unchanged (bounded 15 s seed wait, EXISTS query, distinct DB-error + Retry). Icon family is the V33 crest artwork (slice a): adaptive foreground crest-only, legacy PNGs, monochrome vector, splash on black, separate notification icon; derivation script `tools/v33_icon_render.py`. | Launcher/themed/splash rendering on device/emulator; bitmap-wrapper adaptive icon must be confirmed on a real build. |
| 2 | Onboarding (7 steps) | 4 → 7 steps: welcome; fields; time per task; goal; coaching style; check-in opt-in (no answers collected on that step); review/edit. Save integrity preserved exactly (Room `withTransaction` → prefs → committed flag; failure keeps values + error + Retry; skip-without-saving distinct from skip). Reminder-window question dropped; its default is preserved. | Full 7-step flow on device; save-failure path; largest-font legibility. The old 4-step instrumented flow test is stale (see §7). |
| 3 | Home / Today | Anatomy now reads the single shared `AnatomyState` (5 states, TODAY counts only). Always-visible calm "Lost & recovery" card (entry to Lost). "Life Intelligence hub" entry button beside the coach panel. Kept-XP display uses the engine-exact `taskXp − penaltyXp`, not the "about two-thirds" coach approximation. | Anatomy states on small/budget phones; reduced-motion frame; TalkBack order. |
| 4 | Create Quest | Unchanged quest loop. No create-prefill route added (coach/hub bodies still describe it honestly). | Overlap warning + next-free-slot chip (carried). |
| 5 | Quest Board / History | Filter label "Dead" → "Lost" (status enum unchanged). Always-visible Lost & Recovery cards. | Filter counts + TalkBack on custom rows (carried). |
| 6 | Quest Detail | One new call site: `FocusStarterSheet` ("Help me start") for UPCOMING/ACTIVE/PENDING quests. Camera-only evidence unchanged. | Focus sheet flows on device; focus/timer stability. |
| 7 | Camera | Unchanged (CameraX, private `filesDir/evidence/`, no gallery). | Real-phone CameraX matrix (carried). |
| 8 | Quest Cleared | Unchanged. | Celebration under OFF/CALM (carried). |
| 9 | Store / Purchases | Unchanged economy. Forge now reconciles (see §4). Purchases feedback dialog still a raw `AlertDialog` (carried follow-up). | Store open time on budget phone (carried). |
| 10 | Progress | Weekly-review content lives in the hub; Progress links to the hub. V29 weekly-review helper unchanged. | Heatmap Canvas hit-testing (carried). |
| 11 | Goals | Goal insert now has a try/catch failure path (values kept, retry copy). +10% boost rule unchanged. | Save-failure copy on device. |
| 12 | Field Detail | Unchanged. | Empty-field action back-stack (carried). |
| 13 | Lost / Recovery | Rebuilt around 4 sections: Recover now (earliest deadline first, engine-exact kept XP), read-only Lost history, eligible-only recovery tools, recovery overview. Shield rescue unchanged in rules. | Shield-rescue double-tap / stale-state behaviour on device. |
| 14 | Challenges | Unchanged (shared display lookup for difficulty/duration). | Completion + ledger state on device (carried). |
| 15 | Profile | Biometric status now aligned to `AnatomyState` (same TODAY-counts mapping; no new thresholds). Save failure path unchanged. | Scanner frame legibility (carried). |
| 16 | Settings | New Life Intelligence section (budget chips, availability-windows field, AI React toggle + 1–3/day frequency, check-in toggle + reminder toggle, delete-check-in-history with 2 confirms, wipe steps incl. check-in purge + LI prefs clear). Quiet-hours bypass toggle (`notif_quest_bypass_quiet`, default true = shipped behaviour). About reads "LifeQuest 33.0.0-v33" with the crest brand image. | Permission-denied toggle behaviour; wipe + Retry end-to-end incl. new steps. |
| 17 | Life Intelligence hub (`intelligence`) | NEW child route (not a bottom-bar tab). 7 tool cards (see §3), capacity headline with formula, companion-reactions section, check-in section, weekly-review section. Entries from Home, Progress, and the Coach sheet. Hub cards route to Settings for opt-ins. | Every tool end-to-end on device; hub at largest font + 360dp; TalkBack. |
| 18 | Notifications | 2 new channels (`ai_react_prompts`, `checkin_reminders`, both LOW, generic text only). React + CheckIn schedulers/workers with quiet deferral. Final slice re-pointed both landings to `intelligence` (MainActivity honours the route; unknown routes still fall back to Today). | All notification rows incl. new channels, quiet deferral, reboot, channel-disabled. React enqueue gap: see §7 item 10. |
| 19 | Dialogs / sheets | CheckInSheet, GoalPlannerSection, WeeklyReviewSection, FocusStarterSheet added in the shared filled style. 3 raw `AlertDialog` spots remain (Store success, Purchases feedback, Create time picker) — behaviour unchanged. | Dialog order/spacing + TalkBack on device. |
| 20 | Navigation / system bars | **17 routes** (16 + `intelligence`); stable 5-destination bar unchanged; `popUpTo("home")` + `launchSingleTop` preserved; centred 720dp max-width content. | Edge-to-edge + gesture insets; deep-link fallback incl. the new `intelligence` landing on device. |

---

## 2. Files changed across the whole V33 effort

**Slice (a) — baseline audit + version bump + icon family** (per
`V33_AUDIT.md` §§11–13): `V33_AUDIT.md` (new, baseline §§1–10),
`app/build.gradle.kts` (versionCode 320→330, versionName
`32.0.0-v32`→`33.0.0-v33` only), `README.md`/`ROADMAP.md` (version strings
only), `tools/v33_icon_render.py` (new, deterministic crest derivation +
verification), `res/drawable/ic_launcher_foreground.xml` /
`ic_launcher_background.xml` (bitmap wrappers → new crest/gradient
rasters), `res/drawable-nodpi/ic_launcher_foreground_raster.png` /
`ic_launcher_background_raster.png` (new, 432×432), `res/drawable/ic_launcher_monochrome.xml`
(new vector), `res/drawable/ic_notification.xml` (new vector),
`res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` +
`ic_launcher_round.png` (regenerated composites), `res/values/themes.xml`
(comment only). Toolchain attempt `./gradlew --version` exit 1,
JAVA_HOME/java-not-found — environment failure, verbatim in the audit.

**Slice (b) — Lost/Recovery + anatomy:** `core/ui/AnatomyState.kt` (new),
`feature/lost/LostScreen.kt` (4 sections, kept-XP display), `feature/home/HomeScreen.kt`
(shared state + always-visible Lost card), `feature/questboard/QuestBoardScreen.kt`
("Lost" filter label + cards), `feature/profile/ProfileScreen.kt`
(BiometricStatus alignment — shared with slice e's verification),
`app/src/test/.../AnatomyStateTest.kt` (new, 21 tests). Fixes in this slice:
stale-status-on-Lost refresh, colour-equality red default, kept-XP display.

**Slice (c) — engine + schema:** `core/engine/LifeIntelligence.kt` (new,
pure engine), `core/database/Entities.kt` (`CheckInEntity`),
`core/database/Daos.kt` (`CheckInDao`), `core/database/LifeQuestDb.kt`
(DB v11 + `MIGRATION_10_11` registered), `core/database/CheckInStore.kt`
(new, incl. `purgeAllCheckIns`), `core/ui/LifeIntelligencePrefs.kt` (new,
`li_` keys in `lifequest_v31_prefs`), `app/src/test/.../LifeIntelligenceTest.kt`
(new, 87 tests) + `MigrationTest.kt` (v10→v11 test added, BLOCKED on schema
JSONs). Slice (c) reports `Models.kt` / `StoreEconomy.kt` /
`PurchaseEngine.kt` byte-identical — no V32 tree was present here to
re-diff, so this is reported as the slice's claim, not re-verified.

**Slice (d) — hub/UI + onboarding:** `feature/lifeintelligence/` (new:
`LifeIntelligenceHubScreen.kt`, `CheckInSheet.kt`,
`GoalPlannerSection.kt`, `WeeklyReviewSection.kt`), `MainActivity.kt`
(new `intelligence` composable), `feature/onboarding/OnboardingScreen.kt`
(4→7 steps), `feature/quest/FocusStarterSheet.kt` (new) +
`feature/questdetail/QuestDetailScreen.kt` (one call site),
`feature/home/HomeScreen.kt` + `feature/progress/ProgressScreen.kt` +
`feature/coach/CoachSheet.kt` (hub entries). Flags from this slice, all
still open or fixed in §4: weekly-review "last 7 days" hardcode (FIXED by
the final slice, §4); hub cards route to Settings for opt-ins (by design).

**Slice (e) — pages/motion/notifications:** `core/ui/Icons.kt` (label
helpers `difficultyLabel`/`statusLabel`/`rarityLabel`), `feature/profile/SettingsScreen.kt`
(Life Intelligence section, bypass toggle, About literal + brand image),
`core/notifications/Reminders.kt` (2 channels, React/CheckIn schedulers +
workers, generic text, quiet deferral), `core/notifications/NotificationPrefs.kt`
(bypass pref), `feature/goals/GoalsScreen.kt` (insert try/catch),
`feature/profile/ProfileScreen.kt` (BiometricStatus alignment), copy
alignment ("Dead"→"Lost" labels, pretty labels, engine-exact kept XP on
Home/Lost). Flags from this slice: notification landings pointed at
"home" (FIXED by the final slice, §4); 5 "about 70%" strings (FIXED, §4);
stale comments (FIXED, §4); check-in reminder 9:00 default is a proposal
(still a proposal — see §7); cold-start scheduling gap (still open, §7).

**Final slice (f) — reconciliations + gap tests + docs (this pass):**
`MainActivity.kt` (pending-route handler honours `intelligence`),
`core/notifications/Reminders.kt` (React + CheckIn landings →
`intelligence`; header/comment wording), `core/engine/Brain.kt` /
`CoachEngine.kt` / `LifeIntelligence.kt` (display copy: "about
two-thirds", "lost quests" — zero formula/logic change),
`LifeIntelligence.kt` (weekly-review window threaded into recommendation
text), `core/engine/LedgerReconcile.kt` / `core/model/Models.kt` /
`core/database/RewardSeed.kt` / `core/engine/StoreEconomy.kt` /
`core/engine/PurchaseEngine.kt` (stale comments only),
`feature/home/HomeScreen.kt` + `feature/lost/LostScreen.kt` (stale
"70%" comments only), `CoachEngineTest.kt` (one assertion updated to the
new copy — no test weakened), `app/src/test/.../IconsLabelTest.kt` (new),
`LifeIntelligenceTest.kt` (2 window tests added),
`app/src/androidTest/.../RouteSmokeTest.kt` (new),
`app/src/androidTest/.../QuietBypassDefaultTest.kt` (new),
`TestSetup.kt` + `AppFlowUiTest.kt` (mechanical "Step 1 of 4"→"Step 1 of 7"
strings + staleness note on the 4-step flow test — see §7),
`WHATS_NEW_V33.md` (new, this file), `V33_AUDIT.md` (§14 completion
appendix), `release/` docs (see §5), `README.md`/`ROADMAP.md` (V33 truth
only). No zip was created.

**Verified unchanged in V33** (no V33 markers, and the final slice's
greps confirm the invariants): catalogue JSONs, anatomy PNGs, manifest
permissions, build dependencies (see §6), game formulas in `Models.kt`
(display comments only), `PurchaseEngine` behaviour (comment only),
`StoreEconomy` behaviour (comment only). No file outside
`~/workspace/lifequest/LifeQuestV33` was touched by any slice except
ephemeral previews in `/tmp` and reads of the (read-only) icon artwork
source.

---

## 3. Engine, schema, coach & check-in behaviours implemented

**LifeIntelligence engine (pure Kotlin, no Android/Compose/network).**
AI React: dedup scopes + cooldowns per event kind, opt-in + quiet gate,
generic notification text only, fixed fact/why/step shape with real
actions. Check-in: validation (1–5 ranges, fixed factor set), trends
only with ≥3 entries in a 7-day window (no trend manufactured below the
minimum), separate check-in section in the weekly review, never merged
into quest numbers. Workload/capacity: formula-as-data (planned vs
available, assumption stated), overload flags with named contributing
inputs, 4 plain overload states, dismissal fingerprints. Goal planner:
user-supplied total effort + adjustable underestimation allowance
(default 20%), milestones, no feasibility percentage verdict. Weekly
review: completion/on-time rates with defined denominators (settled =
COMPLETED + DEAD in window; open quests excluded), planned minutes
labelled as scheduled-not-spent, field balance + neglected fields,
recovery counts, check-in section separate. Focus starter: granularity
(SMALLER/STANDARD/BIGGER), starter blocks, subtask suggestions as plain
editable data (never inserted), first-physical-action naming. Barrier
classifier: small fixed keyword set with a clarifying fallback for
unmatched text — it never claims to understand arbitrary input. Hub
contract: `hubToolCards` (7 cards) + `lifeIntelligenceHub` facade;
feedback hides/sorts cards; no card invents a route.

**Hub tools (7 cards, existing routes only):** Daily check-in,
Companion reactions, Workload planner, Goal reality planner, Overload
signals, Weekly review, Help me start. Availability rules are engine
rules (e.g. a tool is unavailable with a stated reason when its inputs
do not exist); unavailable cards never invent data. The hub is a child
route, not a tab; Back returns to the previous screen.

**Schema (DB v11, one additive migration).** `CheckInEntity` (id, day,
stress, energy, focus, factor, createdAt; unique index on `day`, one row
per day via REPLACE upsert). `MIGRATION_10_11` creates the table + index
only — no existing table is touched, every existing row is preserved.
Registered in `LifeQuestDb` alongside migrations 1→10; no destructive
fallback anywhere (grep §6). Check-in rows are never read by the
economy, never change XP/coins, never appear in notification text.
`CheckInStore` is the single storage boundary (save/get/purge);
`purgeAllCheckIns` deletes check-in rows only and is the wipe + Settings
delete-history integration point. `LifeIntelligencePrefs` holds all
`li_` keys in the existing `lifequest_v31_prefs` file (budget, windows,
AI React opt-in/cap/fired state/sent counts, overload dismissals,
starter duration/granularity, goal allowance, check-in opt-ins);
`deleteLifeIntelligenceKeys` clears exactly those keys.

**Coach behaviours (carried + extended).** The V32 coach contract is
unchanged (8 quick-choice intents, structured responses + real actions,
feedback in `lifequest_v31_prefs`, NO freeform chat, NO LLM/cloud
claims). V33 adds: in-app companion reactions on the hub (decide once
per event snapshot, fired state persisted before display, cap 1–3/day),
and the hub entry from the Coach sheet. Coach bodies that propose a
quest still describe the create-prefill gap honestly (no prefill route,
no reward deep-link — by design, unchanged).

**Onboarding (7 steps, save integrity preserved).** Steps: welcome,
fields, time per task, goal, coaching style, check-in opt-in, review.
One Room `withTransaction` (player + goal), then prefs, then the
`onboarding_done` flag via `commit()` after Room success; failure keeps
values + error + Retry, flag untouched; skip marks complete without
saving (distinct from save failure). The reminder-window question is
gone; its default mapping is preserved. The check-in opt-in step
collects no answers — it only asks whether check-ins should be offered.

**Notifications (5 channels).** Quest (HIGH), daily (DEFAULT), streak
(LOW) unchanged; new `ai_react_prompts` (LOW) and `checkin_reminders`
(LOW), each independently disableable, generic text only, quiet
deferral. Quest alerts bypass the quiet window by default
(`notif_quest_bypass_quiet = true`, the shipped V30 behaviour); the
Settings toggle turns the exception off, in which case quest alerts
defer to the window end like daily/streak. The check-in reminder fires
at 9:00 local time by default (a fixed default, documented as a
proposal — no engine time preference exists for check-ins; see §7).
React notifications are capped 1–3/day and deduped per event key. The
streak/daily/test builders still honour hide-titles.

**Anatomy + Lost/Recovery.** One shared `AnatomyState` enum (HEALTHY /
CAUTION / AT_RISK / LOST / PAUSED) derived from TODAY counts only
(pause → any lost today → no pending → pending share ≤ 0.5 → at risk),
with explicit colour/fill/label/accessible-label per state; the
animated stage and the reduced-motion static frame read the same
values, and static overlay layers are pre-coloured (red/yellow) via
`clipRect` — never tinted. LostScreen: Recover now (earliest deadline
first, kept XP = `taskXp − penaltyXp` per quest, before streak/goal
bonus), Lost history (read-only, no recover action for DEAD quests),
Recovery tools (only actions the real rules support, only when
eligible), Recovery overview (plain-language counts). The Quest Board
filter and all user-facing copy say "Lost", never "Dead"; the `DEAD`
enum value is unchanged as the storage key.

---

## 4. Reconciliations & fixes in the final slice

- **Notification landings (A1).** React + CheckIn workers now land on
  `intelligence`; `MainActivity`'s pending-route handler honours that
  plain route (`launchSingleTop` + `popUpTo("home")`, so Back returns to
  Today) and still falls back to Today for any unrecognised route or a
  missing quest. Streak/daily/test notifications still land on Today,
  as before. The mechanism needed the MainActivity branch — the
  Reminders-only change alone would have been swallowed by the old
  catch-all fallback.
- **Engine copy alignment (A2, display only).** All 5 "about 70%"
  strings → "about two-thirds" (`Brain.kt` ×3, `CoachEngine.kt` ×1,
  `LifeIntelligence.kt` ×1), consistent with the engine-exact kept-XP
  display on Home/Lost (`taskXp − penaltyXp`, penalty = `taskXp/3`).
  `Brain.kt` "dead quests" coach copy → "lost quests". Zero formula or
  decision-logic change. One existing test assertion updated to the new
  wording (`CoachEngineTest` recover-urgent test); no test was weakened
  or deleted.
- **Stale comments (A3, comment only).** `LedgerReconcile.kt` (Forge gap
  closed — StoreScreen calls `PurchaseEngine.forgeShield`, which writes
  the ledger row; −150 survives only for pre-fix forges),
  `Models.kt` (pricing comment now states the static reality: every
  caller passes demand 0), `RewardSeed.kt` (`seedIfEmpty` name is
  historical; behaviour is top-up + purge), `StoreEconomy.kt`
  ("Outings" is a real 9-reward catalogue category, so the branch is
  live), `PurchaseEngine.kt` (Forge NOTE corrected), Home/LostScreen
  "70%" comments aligned. All verified by reading the wiring first;
  zero behaviour change.
- **Weekly-review window wording (A4).** `buildReviewRecommendations`
  now takes `windowDays` from the report input, so the 30-day view's
  recommendations say "last 30 days" instead of hardcoding "last 7
  days". Single call site, updated consistently; the 7-day default
  wording is unchanged (existing test still asserts it).

---

## 5. Tests added / kept (counts verified by counting, not copied)

- **JVM unit tests: 242 `@Test` functions counted** across 10 files:
  pre-V33 **214** (`BrainPersonalizationTest` 15, `CatalogueJsonTest` 9,
  `CoachEngineTest` 40, `FormulasTest` 15, `LedgerReconcileTest` 6,
  `LifeIntelligenceTest` 87, `RecurringEngineTest` 9,
  `StoreEconomyTest` 12, `AnatomyStateTest` 21) **plus 28 new in the
  final slice**: `IconsLabelTest` 26 (every enum value for the 4 label
  helpers, DEAD→"Lost", PENDING→"In recovery", PERSONAL_GROWTH→"Growth",
  plus an exhaustiveness/distinctness test) and 2 weekly-review window
  tests in `LifeIntelligenceTest` (30-day neglected + recovery
  recommendations state "last 30 days"). Quiet-window pure logic needed
  NO new unit tests: `shouldNotifyReaction` + both `isInQuietWindow`
  implementations are already covered (see §7 for what was left and
  why). The Lost/Recovery sorting + kept-XP helpers live inside a
  composable and were NOT refactored to be testable — documented as a
  gap in §7, not papered over.
- **Instrumented tests: 33 `@Test` functions counted** across 6 files:
  `AppFlowUiTest` 9, `MigrationTest` 2 (9→10 AND 10→11 — both BLOCKED,
  see below), `StoreUiTest` 4, `QuietBypassDefaultTest` 1 (new:
  bypass-pref default true + round-trip, instrumented because it needs
  a Context — no Robolectric pattern exists in-tree), `RouteSmokeTest`
  17 (new: 16 of 17 routes reached via UI/intent; `cleared/{questId}`
  has no test — see §7), `TestSetup` 0 (helpers only).
- **None of the 242 + 33 tests was run here** (no Java/SDK). Counts are
  static counts of `@Test` annotations only.
- **Migration tests BLOCKED (unchanged in kind, extended in scope):**
  `app/schemas/` and `androidTest/assets/` do not exist in this tree.
  The 9→10 test needs real 9.json + 10.json; the 10→11 test needs real
  10.json + 11.json. Never hand-write them. Unblock steps are in
  `release/RELEASE_CHECKLIST.md` §5 (updated for V33 in this pass).
- **Pre-existing instrumented staleness found by the final slice:**
  `TestSetup.launchFresh` waited for "Step 1 of 4" (onboarding is now
  7 steps) — fixed mechanically to "Step 1 of 7", as was the matching
  assertion in `AppFlowUiTest`. The 4-step onboarding *flow* test
  (`onboarding_answersPersistAndWindowMapsToQuietComplement`) still
  describes the old step order/texts and the dropped reminder-window
  question; it is left as written with a staleness note in the file and
  is expected to fail until rewritten against the 7-step flow on the
  Mac (see §7). No test was weakened to hide this.

---

## 6. Full static verification results (this VM — no Java/SDK)

Run by the final slice after every edited file, and once over the whole
tree at the end. The scanner proves bracket balance only; it does not
prove compilation.

| Check | Result |
|---|---|
| `tools/v32_scanner.py` (whole tree: `app/src/main` + `app/src/test` + `app/src/androidTest`) | **68 files, 0 unbalanced, totals `()=0 {}=0 []=0`, exit 0.** (52 main + 10 JVM test + 6 instrumented `.kt` files.) |
| `INTERNET` in code | **0 permissions.** Only 2 comment hits: the manifest comment and a `CameraScreen.kt` comment stating the app has no INTERNET permission. Manifest permissions: CAMERA, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED only. |
| `Log.` calls in main source | **0.** `setExpedited` **0.** `cancelUniquePeriodicWork` **0.** `fallbackToDestructiveMigration` **0.** Gallery pickers (`GetContent`/`PickVisualMedia`/`TakePicturePreview`/pick intents) **0.** `screenGlow` **0.** |
| Routes | **17 `composable(...)` destinations, all present:** `onboarding`, `home`, `quests`, `field/{fieldName}`, `create`, `quest/{questId}`, `camera/{questId}/{kind}`, `cleared/{questId}`, `lost`, `challenges`, `store`, `purchases`, `progress`, `goals`, `profile`, `settings`, `intelligence`. Bottom bar still 5 destinations (home/quests/create/store/progress; bar visible on 6 routes incl. profile). |
| Channels | **5 channel ids created in one place:** `quest_reminders` (HIGH), `daily_activities` (DEFAULT), `streak_evening` (LOW), `ai_react_prompts` (LOW), `checkin_reminders` (LOW). No channel id removed or renamed. |
| DB / migration | DB `version = 11`; `MIGRATION_10_11` defined and registered with migrations 1→10; `CheckInEntity` + unique `day` index in both the entity and the migration SQL. |
| Catalogue recount (from the JSONs, not copied) | **129 rewards / 16 categories / 14 blank descriptions / 50 challenges / 0 duplicate ids.** Blank ids match V30 exactly: `e006, e013, e017, e018, e019, e025, e026, e027, e028, e030, e031, e032, e033, e034`. Challenge difficulties: 7×1, 34×2, 9×3; every challenge row carries a duration. JSONs untouched (mtimes + edit record; no VCS exists in this tree to diff against). |
| Version / dependencies | `versionCode = 330`, `versionName = "33.0.0-v33"`, compile/target SDK 36, minSdk 26. Dependency list is the V31/V32 set (AGP 8.10.0, Kotlin 2.0.20, Room 2.6.1, BOM 2024.09.00, WorkManager 2.9.0, CameraX 1.3.4, test-only `org.json` + `room-testing` + UI-test runners) — no new dependency; `build.gradle.kts` files untouched except the V33 version bump by slice (a). |
| "70%" / "last 7 days" in main source | **0** "70%" strings remain in display copy (comments aligned too). "last 7 days" remains only where it is true: the fixed 7-day V29 review line in `ProgressScreen` and the WeeklyReviewSection doc comment describing the default window. |
| Historical files | No historical `WHATS_NEW_V*.md`, no `BUILD_FIX_*.md`, and no JSON file was edited in V33 (verified by edit record + file mtimes — all predate this slice's work; no VCS exists here). `V33_AUDIT.md` baseline sections (§§1–13) were appended to, never rewritten. |
| Stale comments / dead APIs | The §4 comment fixes close the known stale comments. `CascadeEntrance` (zero call sites) and `holographicShimmer` (zero call sites, gated) remain as dead/gated APIs, kept deliberately. |

**Compile-risk review (read, not compiled — §7 lists what remains):**
the final slice's edits are minimal and mechanical (two string literals
in workers, one `else if` branch reusing the existing navigate options,
display strings, comments, one added `windowDays` parameter with one
call site). Standing compile lessons were re-checked: no new imports
were needed (all symbols already imported in the edited files); no
`weight()`/padding/extension-property changes; no qualified top-level
class references. The V33 compile-risk candidates carried from V32 §7/§10
plus the V33 bitmap-wrapper icon check remain open for the Mac build.
**New in this pass:** `IconsLabelTest` calls label helpers from a file
that imports Compose icon types — the helpers touch no Compose runtime,
but the first Mac JVM run decides whether that file's class loads
cleanly on the JVM test classpath (see the test header); `RouteSmokeTest`
relies on UI entry points read from source (avatar `tapCard("P")`,
Profile tools rows, Home hub button) that the Mac run must confirm.

---

## 7. Unresolved issues + known gaps + Mac compile-check candidates

1. **No build, test, or device run anywhere in V33.** The single biggest
   open item. Everything in §6 is static. The Mac checklist in §8 is the
   gate; do not ship on this document alone.
2. **Migration tests blocked.** No `app/schemas/` and no
   `androidTest/assets/` exist. The owner must build this tree (for
   `11.json`) and v10/v9-era trees (for `10.json`/`9.json`) and copy the
   real JSONs in, per `release/RELEASE_CHECKLIST.md` §5. Never hand-write
   them. Play Console version-code history for **310, 320, and 330**
   unchecked; privacy-policy URL/owner details missing; closed-test
   requirement if applicable — all owner/Console actions.
3. **Price-path duplication remains (carried).** Same value today, drift
   risk only: `HomeScreen` + `QuestClearedScreen` call
   `Formulas.rewardPrice(..., 0)` directly; `BrainEngine.priceOfReward`
   (private) duplicates the same computation. Fix shape: route all
   through `StoreEconomy.priceOf()` — deliberately NOT done (no compile
   need, no user-visible difference today).
4. **Coach route gaps (by design, documented).** No create-prefill route
   and no reward deep-link. Coach/hub bodies describe both honestly.
   Adding either is a product/navigation decision for a later version.
5. **Chip/semantics + accessibility verification outstanding (carried,
   partly).** Shared chips carry semantics; custom clickable boxes
   remain elsewhere; `semantics`-before-`clickable` ordering unverified
   without TalkBack. Contrast never measured. New V33 surfaces (hub,
   check-in sheet, planner, weekly review) add TalkBack/largest-font
   surface — see the appended QA rows.
6. **Raw enum names remain in some composite meta lines (carried,
   narrowed).** V33 added shared helpers for difficulty/status/rarity;
   composite "field · difficulty · minutes" lines and
   content-descriptions embedding `.name` remain in places. Follow-up:
   route the remaining lines through the helpers, or accept.
7. **Goals 2-per-row clipping — measured, not device-verified
   (carried).** Arithmetic only; device check in the QA matrix.
8. **Release docs refreshed in this pass for V33; Console-side items
   still open.** Checklist/checklist-adjacent staleness fixed (version,
   counts, Gradle 8.11.1, migration scope); privacy/listing/data-safety
   drafts updated for check-in data + Health TODO. Owner items (hosting,
   Console history, declarations, screenshots) remain owner actions.
9. **Health apps declaration — OWNER CONFIRMATION REQUIRED.** Per the
   V33 research note §6 (policy page read 2026-10-27, declaration form
   and linked guidance NOT opened): the optional stress/energy/focus
   check-in plausibly triggers a Play Health apps declaration, and a
   "not a medical device" disclaimer must not be assumed to substitute
   for it. No legal claim is made here. Owner must open the form in
   Play Console, answer it for V33 *with the check-in included*, record
   the determination, and — if it applies — complete the declaration,
   cover check-in data comprehensively in the hosted privacy policy,
   add the exact disclaimer to the store description, and add the
   consult-a-healthcare-professional reminder in-app. V33 adds NO Health
   Connect, sensors, or wearable access; do not add any without a fresh
   policy check. Keep all V33 copy non-diagnostic.
10. **React notification worker is never enqueued (found by the final
    slice, grep-verified).** `ReactNotificationScheduler.enqueueIfAllowed`
    has no production call site: the hub computes reactions in-app and
    persists fired state, but nothing calls the scheduler, and
    `BootReceiver` does not re-arm it either. The channel, worker,
    gate, and (now) `intelligence` landing all exist — but no reaction
    notification can fire until an enqueue call site is added (the
    scheduler's own doc comment says to call it AFTER `decideReaction`
    fires in-app and its state is persisted). This is a wiring gap, not
    a gate bug; adding the call site is a follow-up slice decision, not
    a one-line fix to improvise unrun. Check-in reminders do NOT have
    this gap (Settings toggle + BootReceiver + worker self-reschedule).
11. **Check-in reminder 9:00 default is a proposal, not a user choice.**
    No engine time preference exists for check-ins; the 9:00 time is a
    fixed default in `CheckInReminderScheduler`. If the owner wants a
    user-settable time, that is a Settings + scheduler change for a
    later version. Cold-start scheduling for check-ins is boot/toggle
    only (no cold-start re-arm on ordinary launch beyond the worker's
    self-reschedule).
12. **Route smoke gap: `cleared/{questId}` has no instrumented test.**
    It is reachable only after a quest completes with camera evidence
    (real CameraX hardware). Manual QA only; no fake assertion was
    written. The 4-step onboarding flow test is stale (see §5) and must
    be rewritten for 7 steps on the Mac. Lost/Recovery sorting +
    kept-XP helpers are untested pure-adjacent logic inside a
    composable (no refactor was done to make them testable). The
    quiet-bypass *deferral* decision inside `QuestReminderWorker`
    needs a Context and has no pure function to unit-test; the pure
    quiet-window/gate logic is covered, and the stored default is
    covered instrumented.
13. **First compile-check candidates for the Mac (from reading, not
    errors):** all V32 candidates carried forward (see `WHATS_NEW_V32.md`
    §7 item 10) + the V33 bitmap-wrapper adaptive icon + the new
    `CheckInEntity`/`MIGRATION_10_11` Room validation + the
    `LifeIntelligence`/`CheckInStore`/`LifeIntelligencePrefs` call sites
    + the `intelligence` pending-route branch + `IconsLabelTest` JVM
    class loading (see §6). A missing import can masquerade as many
    errors — count root causes, not error lines.
14. **Carried-forward V31/V32 known issues** (unchanged by V33, see
    `release/KNOWN_ISSUES.md` for the full current list): no full
    export/import; `allowBackup=false` (lost phone = lost data without
    the user's own device backup); DEAD-quest evidence never
    auto-deleted (by design, privacy copy states it); notification
    timing/quiet-window/reboot behaviour, camera flows, API-36
    edge-to-edge, R8/minify safety, and splash handoff are all
    device-unverified; the QA matrix (88 baseline rows + V33 appendix)
    is all PENDING/NOT RUN.

---

## 8. Mac verification checklist (exact — owner actions, in order)

Environment: MacBook Air M4. Android Studio (Apple Silicon). **JVM: use
JDK 21** — in Android Studio, Gradle settings → "Use JVM 21" (any JDK
≤23 works; **Java 25 breaks Gradle 8.11.x sync**). SDK 36 must be
installed.

1. From inside `LifeQuestV33`, run `gradle wrapper --gradle-version
   8.11.1` (generates the missing `gradle-wrapper.jar`; do NOT use
   `release/RELEASE_CHECKLIST.md` §2.1's literal `8.11` — the tree
   declares 8.11.1), then `./gradlew --version` — must print Gradle
   **8.11.1**.
2. Clean build: `./gradlew clean assembleDebug` (fix compile errors
   starting from §7 item 13; count root causes, not error lines).
   Confirm the bitmap-wrapper adaptive icon builds and renders
   (launcher, themed icon, splash, onboarding brand image).
3. Run JVM tests: `./gradlew :app:testDebugUnitTest` — expect the 242
   counted tests; record failures verbatim, do not edit tests to pass.
   Pay attention to `IconsLabelTest` class loading (see §6) and to the
   2 new weekly-review window tests.
4. Migration tests (blocked until schema JSONs exist): build this tree
   for `11.json`, capture `10.json` from a v10-era (V32) build and
   `9.json` from a pre-V27 build, copy the real JSONs into
   `androidTest/assets/` per `release/RELEASE_CHECKLIST.md` §5, then
   run the instrumented suite (33 tests) on a device/emulator —
   including the 2 migration tests and the 17 route smoke tests. Do
   not hand-write schema JSONs. Rewrite the stale 4-step onboarding
   flow test against the 7-step flow before relying on its result.
5. Verify Play Console version-code history for **310, 320, and 330**
   on every track before any upload. Do NOT rename to `1.0.0` without
   checking. Open the **Health apps declaration form** in Play Console
   and answer it for V33 with the check-in included; record the
   determination (§7 item 9).
6. Sign the bundle (no keys in this tree); fill + host the privacy
   policy (updated draft covers check-in data — owner fields still
   TODO); finish Console declarations (Data safety vs the merged
   manifest after a real build, listing assets incl. the V33 crest
   feature graphic + monochrome check, content rating, Health
   declaration outcome, 12-tester/14-day closed test if applicable).
7. Run the **88-row manual QA matrix + V33 appendix**
   (`release/MANUAL_QA_MATRIX.md`) on real hardware: API 26, API 33+,
   API 35, API 36, **plus a budget phone**. Include TalkBack pass over
   chips/dialogs/hub/check-in sheet, largest-font + 360dp-width checks
   (Goals chips, sheet CTAs, chart labels, hub cards), contrast checks
   for small labels on filled surfaces, the new notification channels
   + quiet-bypass toggle, the 7-step onboarding, anatomy 5-state
   transitions, Lost/Recovery flows, hub tools A–G, check-in flows
   incl. delete-history, and the v10→v11 upgrade data-preservation
   check on a populated install.
8. Screenshot-check every page at compact width + largest font scale
   against the brief (true-black canvas, filled components, one primary
   action per page, no clipping/overflow) before any release claim.
   Screenshots must be real captures of the release build.

**P2 backlog (unchanged by V33, plus V33 follow-ups):** weekly
planning/calendar, full export/import, widgets, extra notification
actions, decorative variants, routine overview; React notification
enqueue call site (§7 item 10); user-settable check-in reminder time
(§7 item 11); remaining raw-`AlertDialog` unification; remaining
composite meta-line pretty labels; price-path unification. Challenge
difficulty/duration in stored data still needs a schema change — not
V33 (DB v11 adds only the check-in table).

---

## 9. Invariants preserved (verified by reading/grep, not by running)

Offline-first (no `INTERNET` permission, no remote AI/accounts/analytics/
ads/cloud, no uploads); DB v11 with one additive migration and no
destructive operation; quest state transitions, edit/lock window,
evidence requirements, task XP/coin formulas, penalties, recovery,
level progression, recurring quests, goal bonuses, reward prices,
reward gates, voucher expiry, store refresh, and transaction-ledger
semantics untouched; hidden worth before completion (only the
documented Home suggestion-card coin preview exception); every
purchase/completion via the existing transactional engines with
idempotency checks; detail-first buying (no first tap can purchase);
camera-only evidence in private storage, no gallery; all 16 prior
routes preserved + 1 new child route; catalogue JSONs and PNGs
untouched; anatomy field-node geometry and pre-coloured PNGs untouched;
real rewards only; check-in data never touches the economy; overload
copy stays non-diagnostic; accessibility + reduced-motion handling
preserved (shared state, gated motion, labelled states). No zip was
created, per the brief.
