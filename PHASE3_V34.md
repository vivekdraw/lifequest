# PHASE3_V34 — Offline + realistic additive screens

Same version **34.0.0-v34, versionCode 340**. DB **v11 → v12** via a
real Room migration (see below). No new dependencies, no INTERNET
permission, no network code, no AI keys. No changes to formulas,
prices, the ledger, camera evidence, onboarding, the dock (5 tabs),
or any of the existing 17 routes.

Phase 3 is the "new screens" phase of the RPG overhaul proposal,
built ONLY in the form the user approved on 2026-10-28: offline +
realistic, additive screens alongside the existing app. The
fictional/live-AI parts of the proposal were declined and are listed
at the bottom of this note. Nothing was replaced; nothing was wiped.

## What shipped (5 new child routes)

All five are child routes: the dock stays hidden on them (they are
not in `BAR_ROUTES`), `routeDepth`'s else branch returns 6 so the
directional transitions cover them with no `routeDepth` change, and
Back returns to the page that opened them.

### 1. Quest Forge — route `"forge"`
`feature/forge/ForgeScreen.kt` + `core/engine/ForgeEngine.kt`
(pure Kotlin, no Android imports) + `ForgeEngineTest.kt` (27 tests,
unrun — no JVM here).

The user types or pastes a goal or a list. `ForgeEngine` detects the
field by whole-word keyword scoring (study/learn/exam → Academic,
run/gym/yoga → Fitness, money/budget → Financial, code/meeting →
Career, call/friend → Social, meditate/journal/sleep → Personal
Growth, clean/plan/routine → Discipline, art/music/write → Creativity,
else Other; highest score wins, ties break by `Field` enum order)
and splits the text into steps (newlines, then commas, then word-
boundary "and"; leading numbering stripped; empties dropped; cap 5;
first letter capitalised only, content never reworded). The detected
field is shown as a chip and is user-overridable; minutes 15/30/45/
60/90 (default 30); the difficulty selector shows ONLY difficulties
passing `Formulas.isDifficultyUnlocked` with the live DAO counts
(same gating as Create). "Forge quests" produces up to 5 editable
rows. Each row's Add inserts through the exact Home "Add it" pattern
(start = now + 1h, goal via `suggestedGoalFor`, reminder scheduled
in try/catch so a reminder failure never blocks the save), then
shows "Added ✓" and tapping the row opens `quest/{id}`. "Add all"
adds every un-added row. A link opens the full Create screen.

No XP/coin preview anywhere in Forge — quest worth stays hidden,
exactly as the spec requires for created quests.

Known behaviour trade-off (documented in code + tests): matching is
whole-word only, with no stemming — "studying" or "running" alone
falls through to Other unless another keyword hits.

### 2. Focus Room — route `"focus"`
`feature/focus/FocusRoomScreen.kt` only. A plain local timer.

Duration chips 15/25/45/60/90. Optional quest link: chips for
today's UPCOMING/ACTIVE quests (max 5, by start time) + "No quest";
a linked quest shows its title and "Open quest →" and is never
modified. Countdown from a deadline, ticking every 250ms; pause /
resume / reset keep the remaining time exact. Progress is a Canvas
arc ring (NeonPeriwinkle track, ElectricViolet progress, 12dp
stroke, no blur). On finish: a calm done card + a
sessions-finished-this-visit counter (memory only).

No coins, no XP, no persistence, no notifications, no streak
changes. The `VICTORY_HYPE` mascot state was deliberately NOT used:
it draws floating "+XP" holograms, which would put XP visuals on a
screen that must award nothing. The timer runs only while the
screen is open (rotation or leaving resets it — documented in the
file header); there is no end notification.

### 3. Character Sheet — route `"character"`
`feature/character/CharacterSheetScreen.kt` only. Read-only.

Header (name, Level derived via `Formulas.levelForXp`, XP to next
level with a `max(0, …)` guard, progress bar); mascot-state card
reusing Profile's static mascot-image pattern with
`AnatomyState.fromTodayCounts` from TODAY's counts only (paused
reads as "Rest", never critical); Level/Coins/Streak tiles via
`UniformStatTile` + `RollingOdometer`, mirroring Home exactly;
all-time totals (completed, on-time, lost); `AbilityRadarPolygon`
plus one row per field (existing icon/colour helpers only, missing
ability = 0); link to full Progress.

No fictional stats: no HP/MP/mana, no skill points, no editing,
no writes.

### 4. Reflection Journal — route `"reflection"`
`feature/reflection/ReflectionScreen.kt` + `ReflectionEntity` /
`ReflectionDao` + DB migration (below).

Composer (multi-line text, mood 1–5, default 3, blank text cannot
save) and a newest-first list. Tap an entry to edit it inline
(text + mood only; the original day is kept). Delete is two-tap
confirm ("Delete" → "Tap again to delete"). Multiple entries per
day are allowed. Entries earn nothing and touch no economy.

### 5. My Trophies — route `"trophies"`
`feature/trophies/TrophiesScreen.kt` only. Computed live from the
quests list + player row + challenges — no new DAO, no new table,
no writes.

13 milestones, each with an existing Material icon, plain-words
rule, progress "n / target", and a gold earned state (gold token,
check, "Earned", gold ring): 1 / 10 / 100 quests completed; 10
on-time; first recovery (completed, not on-time); streak ≥ 7 / ≥ 30;
8 Hard completed; 1 Boss; 1 God; Level ≥ 10; 5000 lifetime XP;
5 challenges completed (counted exactly as `ChallengesScreen`
defines done: `status == "DONE"`). No dates, no points, no
leaderboard, no sharing. Header shows "X / 13 earned".

## Entry points

- Life Intelligence hub: one new "More tools" card (after the
  "Today's plan" card) with Quest Forge, Focus Room, Reflection
  Journal rows.
- Profile Tools card: "Character sheet" and "My trophies" rows
  (after "History (Quests)").
- Forge also links to the full Create screen; Focus Room links to
  the linked quest's detail screen; Character Sheet links to
  Progress.

## Database migration (v11 → v12)

`MIGRATION_11_12` creates the `ReflectionEntity` table only
(Room's default table name, the entity class name, matching
`MIGRATION_10_11`'s convention — NOT the literal `reflections`
name in the original slice brief). No existing table is touched,
no unique index (multiple entries per day allowed), no
destructive migration anywhere in the tree. The Settings wipe
gained one step (`db.reflections().deleteAll()`) because wipe is
per-table and journal rows would otherwise survive a full wipe.

Known blocked item (honest, unchanged from V33): the migration
test is still blocked on schema JSONs — `app/schemas/` does not
exist in this tree and nothing was compiled here, so the v11/v12
JSONs Room exports at compile time were not captured and none
were hand-written. Unblock on the Mac: build once with
`exportSchema = true`, capture 11.json/12.json into the test
assets, run `MigrationTest`. `ForgeEngineTest` (27 tests) is
likewise written but unrun.

## Spec mapping (proposal → shipped form → declined)

| Proposal item | Shipped realistic form | Declined |
|---|---|---|
| AI Quest Forge & Oracle (chat + live AI) | Quest Forge: offline keyword rules, no chat, no keys | Live Gemini/OpenAI repo, NLP chat, rival/boss generators |
| Focus Dungeon & Boss Raid Arena | Focus Room: plain local timer | Boss battles, hit-shake, dungeon fiction |
| Character Sheet / 5-axis radar | Character Sheet + existing 9-axis radar, real data | Skill-tree constellation, skill points, HP/MP |
| Grand Bazaar / Loot Shop / Inventory | Already exists: Store + Purchases (My Fun Library) | Loot boxes/gacha, fictional inventory |
| Daily Tavern & Campfire Reflection | Reflection Journal: private local notes | Tavern fiction, AI Bard Chronicle |
| Hall of Legends | My Trophies: own milestones only | Leaderboards, rival simulation, sharing |
| Splash / class wizard / RPG home | Already exist: intro video, 7-step onboarding, Home | Class selection (Vanguard/Scholar/…) |
| 20 animations (Phase 2) | Shipped in FIXED-15/20 | Boss shake, loot-chest game, skill tree (fictional) |
| 12 AI features | Offline local-rules versions already in Life Intelligence hub | Any live/cloud AI, notification copywriter keys |

## Verification performed

- String-aware scanner (`tools/v32_scanner.py`): 0/0 unbalanced
  over `app/src` (see coordinator report for the exact file count).
- Grep-verified: 5 new routes present; version still 340 /
  34.0.0-v34; DB version 12 with `MIGRATION_11_12` chained;
  zero `getStateFlow` added; zero new INTERNET references (the
  manifest still carries only the "No INTERNET permission" note);
  no TODO/placeholder added (the one pre-existing "TODO" grep hit
  is a comment in `Engines.kt` stating a V28 TODO is resolved);
  `Models.kt`, `Engines.kt`, `Brain.kt`, `StoreEconomy.kt`,
  `PurchaseEngine.kt` contain no Phase 3 references (untouched);
  `DOCK_TABS` / `BAR_ROUTES` unchanged; no new dependency in
  `build.gradle.kts`.
- NOT compiled or device-tested here: no Android SDK / Java on
  this machine. Mac build + `./gradlew testDebugUnitTest`
  required. If the build reports errors, send the expanded log.

## Phone proof spots

1. Hub → More tools → Quest Forge: paste "study for exam, gym,
   call mom" → 3 rows in 3 fields → Add → quests appear in
   Today's list starting in 1 hour; no XP/coin numbers shown.
2. Hub → Focus Room: 25 min, Start → ring drains, Pause/Resume
   keeps the time, finish shows the done card and counter +1.
   No coins anywhere.
3. Profile → Character sheet: level, radar, and mascot state
   match Home today; losing a quest today turns the state red.
4. Hub → Reflection Journal: write + mood 4 + Save → entry at
   top; tap to edit; two-tap delete removes it.
5. Profile → My trophies: earned count and progress numbers
   match real history (e.g. completed count in Progress).
6. Back from any new screen returns to the page that opened it;
   the dock stays hidden on all five screens.
