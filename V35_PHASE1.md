# V35_PHASE1 — Deadline engine + buffs (V35 Phase 1, user-approved)

V35 Phase 1 of the approved V35 plan ("Build it all, buffs included",
2026-10-28 23:00 IST override of the former display-only /
formula-contract rules). New version folder: 35.0.0-v35, versionCode
350, DB v12 → v13. All work in `LifeQuestV35`; `LifeQuestV34`
(FIXED-26) untouched and verified byte-identical to its zip.

## Buff rules (exact, as approved — no other numbers exist)

Quarters reuse the Phase 5 `ChronoQuarters` windows (local time,
`ZoneId.systemDefault()`): DAWN 06:00–11:59, ZENITH 12:00–17:59,
DUSK 18:00–21:59, NIGHT 22:00–05:59. The completion quarter is
derived from the completion timestamp (`completedAt`), never stored.

| Rule | Condition | Effect |
| :--- | :--- | :--- |
| First-Light | DAWN + HARD/BOSS/GOD | XP ×1.30, coins ×1.30 |
| Momentum Chain | ZENITH, same-day Q2 completions in order | 1st ×1.00, 2nd ×1.20, 3rd ×1.50, 4th+ ×2.00 (XP and coins) |
| Time-Anchor Shield | DUSK + PERSONAL_GROWTH | +1 shield, max 3 held |
| Dawnbreaker | NIGHT + PERSONAL_GROWTH | Sets Dawnbreaker for the next 06:00's local day; that day's Q1 completions earn XP ×1.15 (coins unchanged) |
| Night Restorative | NIGHT + any other field | XP ×0.50 (coins unchanged, full spec worth) |

Stacking: only First-Light × Dawnbreaker co-occur (1.30 × 1.15 =
1.495 XP, 1.30 coins). Chain never co-occurs with First-Light /
Dawnbreaker; Night never co-occurs with any boost. Recovery/late
completions: buffs apply to the recovery worth too; the chain index
counts only Q2 completions in order, and a recovery completion in Q2
still consumes the next chain slot (it is a Q2 completion).
Penalties are computed from the BASE spec worth (pre-buff), exactly
as before — buffs never change penalty XP. Rounding: base worth
first (existing Formulas/rounding), then multiply, then
`roundToLong` per award. `xpAwarded`/`coinsAwarded` store FINAL
totals; `xpBonus`/`coinsBonus` store the delta (final − base, may be
negative for Night); `buffLabels` is the stable label string joined
by `+` (e.g. `First-Light`, `Momentum x1.5`, `Dawnbreaker`,
`Night`, `First-Light+Dawnbreaker`, `` when none). "Drifted" is a
display label only — no new quest status, no state-machine change,
no recovery/expiry change, nothing hard-locked at night.

## Migration (DB 12 → 13, MIGRATION_12_13)

`QuestEntity`: `xpBonus INTEGER NOT NULL DEFAULT 0`,
`coinsBonus INTEGER NOT NULL DEFAULT 0`,
`buffLabels TEXT NOT NULL DEFAULT ''`. `PlayerEntity`:
`dawnbreakerDay TEXT NOT NULL DEFAULT ''`,
`timeAnchorShields INTEGER NOT NULL DEFAULT 0`. Add-column only,
defaults match the entity defaults 1-for-1, all prior migrations
retained in order. `app/schemas/` does not exist (as before); schema
JSONs are exported at compile time, so the migration test remains
blocked until a Mac build captures them — no JSONs hand-written.

## What was built, per slice

- **A — Tree/version/migration:** `LifeQuestV34` → `LifeQuestV35`
  copy (verified byte-identical first), version 350 / 35.0.0-v35,
  entities + migration above.
- **B — QuarterEngine** (`core/engine/QuarterEngine.kt`, pure
  Kotlin, no Android/Room/Compose): `evaluate(quarter, difficulty,
  field, chainIndex, dawnbreakerActive)` implementing every rule
  above; KDoc + 3 worked examples; 22 hand-traced JVM tests in
  `QuarterEngineTest.kt` (unrun — no SDK here). Negative chainIndex
  is defensively treated as 0.
- **C — Completion integration** (`Engines.kt` `completeQuest` path,
  `StatusRefresh.kt` hook, one new DAO query): base worth untouched;
  quarter from the completion timestamp; chain index from
  `completedInWindow` (new bounded COUNT query over today's
  [12:00, 18:00) window — `completedSince` returns only an Int and
  cannot exclude post-18:00 completions); finals/deltas/labels
  written in the same transaction; shield grant (cap 3) and
  Dawnbreaker grant (next-06:00 date rule: hour < 6 → today, else
  tomorrow) in the same Player upsert; `CompletionResult` extended
  with defaulted trailing fields only; FIXED-19 camera behaviour
  preserved. Shield consumption: no streak-reset site existed in
  the tree, so the hook IS the new evaluation in
  `StatusRefresh.refreshAndAssign` (after the Sanctuary-pause early
  return): streak alive + lastActiveDay neither today nor yesterday
  → spend 1 shield and move lastActiveDay to yesterday, else reset
  streakDays to 0. Zero test expectations changed (no test exercises
  `completeQuest`).
- **Coordinator fix:** `RecurringEngine.spawnNext` now also resets
  `xpBonus`/`coinsBonus`/`buffLabels` on spawned quests (Slice C
  flagged it; without this a recurring quest inherited its
  predecessor's buff values).
- **D — Hourglass arc + reckoning overlay + hairline** (display
  only): `QuarterHourglassArc` (Canvas 4-segment arc + depleting
  gauge + HH:MM:SS monospace countdown + final-60-minutes heartbeat,
  reduced-motion static) inserted above the hub hero; reckoning
  overlay hosted on Home only (3-second auto-dismiss, tap dismiss,
  once per rollover, exact copy pattern with completions-in-quarter
  count and new-quarter hours; no haptic added — the banner already
  pulses on rollover); 2dp quarter-remaining hairline on Home
  today's-quest rows whose derived quarter is the current quarter.
  Arc is a pure function of `nowMs`; the minute tick is local to
  Home (banner pattern reused). Accent hexes repeat the banner's
  (its `quarterAccent` is private) with a comment saying so.
- **E — Cleared breakdown** (`QuestClearedScreen.kt`, +61 lines, 0
  removed): renders only when a buff applied, from stored values
  only (base = total − bonus per currency; label chips from
  `buffLabels` split on `+`; `Night — half XP` line for Night).
  Unbuffed/pre-V35 completions look exactly as today. One known
  cosmetic limit: chips sit in a single non-wrapping Row.

## Deliberately NOT built (Phases 2–4)

Hub bento grid + Life Pulse Orb, micro-copy compression,
`LifeQuestIllustrations.kt` / sky canvases / mascot auras,
navigation-wide shared transitions, documentation story cards,
recomposition isolation pass. Nothing in this round deletes or
reorganises any existing feature.

## Honest limits / open follow-ups

- NOT compiled, NOT unit-tested, NOT device-tested here (no Android
  SDK/Java). Mac build + `./gradlew testDebugUnitTest` required
  (23 Phase 5 ChronoQuarters tests + 22 new QuarterEngine tests +
  all earlier suites still unrun; migration test blocked on schema
  JSONs).
- **Streak maintenance does not exist.** Grep-verified: nothing in
  the tree ever increments `streakDays` or sets `lastActiveDay`
  (the only writes are the new shield hook itself). Shields can be
  granted and the hook is correct, but it cannot fire until some
  other work maintains streaks. Needs a product decision/owner —
  NOT invented here.
- Chain counts DB completions including Q2 recovery completions,
  per spec. At the 06:00 rollover, NIGHT completions from before
  midnight are excluded from the reckoning count by the literal
  "same local day" rule.
- Overlay is Home-hosted only (not app-wide); the hub arc has no
  tick of its own (entry-time `nowMs`).

## Phone proof spots (check order)

1. Complete a HARD quest in the morning → Cleared shows base +
   bonus = total with a `First-Light` chip; quest row/history show
   the boosted total.
2. Complete 3 quests in the afternoon → 2nd shows `Momentum x1.2`,
   3rd shows `Momentum x1.5` on Cleared.
3. Complete a Personal Growth quest in the evening → shield count
   appears where streak/shield displays exist (Profile/Character
   Sheet); complete one at night → tomorrow morning shows the
   Dawnbreaker ×1.15 stacked with First-Light.
4. Complete a non-growth quest at night → Cleared shows the Night
   reduction plainly, coins unchanged.
5. Hub arc + Home reckoning overlay at a quarter boundary; Home
   hairline on current-quarter rows only.
6. Existing data survives the update (DB v13 migration); a
   recurring quest spawned from a buffed completion starts clean.

## Parent verification fix (2026-10-28, before zipping)
- `QuarterHourglassArc` took `nowMs` as a pure input and the hub passes a
  once-remembered timestamp, so the HH:MM:SS countdown would have stayed
  frozen. Added a 1-second tick inside the arc composable alone (only the
  arc recomposes; the rest of the hub is untouched) and corrected the
  KDoc, which wrongly claimed the caller recomputes `nowMs`.
