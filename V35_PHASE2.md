# V35_PHASE2 — Life Intelligence Hub redesign: bento progressive disclosure + Life Pulse Orb + micro-copy

Phase 2 of V35 (same 35.0.0-v35 / 350, DB 13 — prefs only, NO migration, no version bump). Hub only. No reward logic, formula, price, streak/buff/shield, route, dock, nav, camera, completion, notification, worker, onboarding, intro, or documentation change. Zero feature deletion: every hub section, action, route target, and piece of content is preserved (see inventory).

## 1. Section inventory — before / after (identical)

Order before: (0) Back button `nav.popBackStack()`; (1) `QuarterHourglassArc` (Phase 1); (2) hero `GlassBentoCard` (title, date line, on-device copy, 3 mini-stats: planned min / done today / check-in streak); (3) error callout `hubError`; (4) loading state when `player == null` (early return); (5) capacity card "Today's plan vs available time" (formula, animated bar, caption); (6) "More tools" card → routes `forge`, `focus`, `reflection`; (7) "Tools" header; (8) 7 `HubToolCardRow` cards from `LifeIntelligence.hubToolCards` in feedback-sorted order; (9) single open-tool detail region; (10) disclaimer text.

The 7 tool cards (`id` / availability / routes): `check-in` (opt-in gated → `settings`, else `CheckInToolSection`); `ai-react` (opt-in gated → `settings`, else `ReactToolSection`); `workload` (always → `WorkloadToolSection`; fix previews → `quest/<id>`, `create`); `goal-planner` (needs ≥1 goal → `goals`, else `GoalPlannerSection`; "Create this" → `create`); `overload` (always → `OverloadToolSection`, dismiss persists fingerprints); `weekly-review` (always → `WeeklyReviewSection`; recommendation actions via `navigateCoachAction`); `focus-starter` (needs open quest today → `quest/<firstId>` or `create`). All card buttons, `onOpen` branching, section composables, dialogs/sheets, loading/error/back states preserved verbatim. Structural moves only: each tool's detail now renders inside its own tile instead of the single region below all cards (that block's stagger is gone; the detail inherits its tile's stagger); the capacity card's `LQFilledCard` and More-tools' `GlassBentoCard` wrappers were replaced by the tile shell (More-tools accent `ElectricViolet` kept); the capacity fraction is hoisted (`capacityFraction`) instead of recomputed locally (same value).

## 2. Bento tiles (10)

`HubBentoTile` (`feature/lifeintelligence/HubBentoTile.kt`, new): collapsed header = leading icon (all already used in the tree) + 2–3-word title + one `LQStatusBadge` metric pill + chevron; header tap toggles; compact "Deep Insight" chip on collapsed tiles expands (badge-style chip, not `LQFilledChip` — the shared chip enforces 48dp min height). Body in `AnimatedVisibility(expandVertically()+fadeIn() / shrinkVertically()+fadeOut())`, all with `label = ...`; under reduced motion enter/exit are `EnterTransition.None`/`ExitTransition.None` and the chevron snaps. Existing `staggeredEntrance` cascade unchanged (hero 0, plan 1, more-tools 2, Tools header 3, tool tiles 4+index, disclaimer 5+cards); no second stagger.

| ID | Title | Icon | Metric pill | Default |
|---|---|---|---|---|
| `plan` | Today's Plan | Schedule | capacity pill ("N% of day" / "No budget set") | expanded |
| `check-in` | Daily Check-in | CheckCircle | "Done today" / "Not done yet" | collapsed |
| `ai-react` | Companion Reactions | AutoAwesome | "$sent/$max today" | collapsed |
| `workload` | Workload Planner | Schedule | "$plannedToday min planned" | collapsed |
| `goal-planner` | Goal Planner | Flag | "N goals" | collapsed |
| `overload` | Overload Signal | WarningAmber | overload state label | collapsed |
| `weekly-review` | Weekly Review | TrendingUp | "N done · 7d" | collapsed |
| `focus-starter` | Help Me Start | PlayArrow | "N open today" | collapsed |
| `more-tools` | More Tools | Star | "3 tools" | collapsed |
| `disclaimer` | About This | WarningAmber | "On-device" | collapsed |

Prefs: existing `LifeIntelligencePrefs.kt` (pattern fit). Keys are literally `hub_tile_<id>` (not the file's `li_` prefix, per the key contract); `isHubTileExpanded(ctx, tileId, default)` / `setHubTileExpanded(ctx, tileId, expanded)`; `deleteLifeIntelligenceKeys()` enumerates all 10 ids (`HUB_TILE_IDS`) so the Settings wipe still covers them. No new prefs file.

## 3. Life Pulse Orb

`LifePulseOrb.kt` (new, one file): `@Composable fun LifePulseOrb(alignmentFraction: Float, quarter: DayQuarter, quarterRemainingFraction: Float, isFinalHour: Boolean, momentumRatio: Float, streakDays: Int, reducedMotion: Boolean, modifier: Modifier = Modifier)` — wired once in the hero with the exact signature, self-sized to 84dp minimum. Canvas: radial-gradient outer glow (quarter accent), ring fill = alignmentFraction, thin draining outer arc = quarterRemainingFraction, two sine waves (phase via `rememberInfiniteTransition`, label `"pulse-waves"`; wave height driven ONLY by momentumRatio, coerced 0..2), pulse scale/alpha intensified when isFinalHour. No text, no PNGs, no navigation, no data loading. Accent mapping is defined once in the Orb file (`pulseQuarterAccent`) with values identical to the arc/banner — the arc's `quarterAccent` is private to its file and could not be reused. Reduced motion: single transition created unconditionally (hook rules), animated values ignored — waves frozen at resting phases, pulse exactly 1f/1f, fully static. HONEST-STREAK NOTE: `streakDays` drives glow intensity ONLY and the Orb renders completely and calmly at 0 (glow alpha floor 0.16); no streak number or claim is rendered anywhere — streak maintenance does not exist yet in this app (pre-existing gap, unchanged).

Hub-scope computations (already-observed data only, no new DAO/query, no hub tick): `alignmentFraction` = completedToday/totalToday (0f when total 0); `xpToday` = sum of `xpAwarded` over today's COMPLETED quests; `xpDailyAverage` = completed-quest XP over the last 7 local days / 7.0 (0.0 when none); `momentumRatio` = xpToday/avg (or 1f if xpToday > 0 with no average, else 0f), coerced 0..2; quarter/remaining/isFinalHour from `ChronoQuarters.currentQuarter(nowMs)` reusing the hub's existing `nowMs`; `orbStreakDays = player?.streakDays ?: 0`.

## 4. Micro-copy changes (every changed string, old → new)

HubScreen strings: NONE changed. Tile titles are new header labels; every body string is byte-identical.

WeeklyReviewSection.kt (6):
1. `From quests and check-ins saved on this phone. Planned minutes are scheduled minutes, not time spent.` → `From quests and check-ins on this phone. Planned minutes are scheduled minutes, not time spent.`
2. `Units: quests completed. Date range: ${...} to ${...}.` → `Quests completed · Date range: ${...} to ${...}.`
3. `Nothing was completed in the selected date range, so there is no pattern to chart. Complete a quest and it will appear here.` → `Nothing completed in this range — no pattern to chart. Complete a quest and it appears here.`
4. `Chart from logged completions only. Days with no completions are shown as empty — never interpolated.` → `Logged completions only. Empty days are never interpolated.`
5. `No field was practised in this window — no completions were logged.` → `No field practised in this window — no completions logged.`
6. `Check-in trends — kept separate from quest numbers` → `Check-in trends — separate from quest numbers`

GoalPlannerSection.kt (12):
1. `Your own estimate and weekly budget, turned into milestones and a weekly figure — with the assumptions shown. No feasibility score, no automatic quest creation.` → `Your estimate and weekly budget, turned into milestones and a weekly figure, assumptions shown. No feasibility score, no automatic quest creation.`
2. `Start from a saved goal, or type a new outcome below.` → `Start from a saved goal, or type a new outcome.`
3. `No goal is saved yet. Type an outcome below to plan it — creating a goal itself happens on the Goals page.` → `No goal saved yet. Type an outcome to plan it — creating a goal happens on the Goals page.`
4. `Your rough estimate of the total minutes this needs` → `Your rough estimate — total minutes needed`
5. `Your estimate — the planner never invents this number` → `Your estimate — never invented by the planner`
6. `Weekly budget (minutes a week you can give this goal)` → `Weekly budget (minutes a week for this goal)`
7. `Underestimation allowance — a changeable assumption` → `Underestimation allowance (changeable)`
8. `Estimates usually run low. This percent is added to the weekly figure so the plan does not promise too little time. Change it any time.` → `Estimates usually run low, so this percent is added to the weekly figure — the plan won't promise too little time. Change it any time.`
9. `No plan is shown from guesses. Add your estimate above and the arithmetic appears here.` → `No plan from guesses. Add your estimate above and the arithmetic appears here.`
10. `Assumption range: without the ${...}% allowance the weekly figure would be ${...} min; with it, ${...} min. The true figure could be higher if the total estimate is low.` → `Assumption range: without the ${...}% allowance, ${...} min a week; with it, ${...} min. The true figure could be higher if the total estimate is low.`
11. `Nothing below is created until you choose it. Each “Create this” opens the blank Create form — enter the title and minutes shown, and confirm it yourself. No quest is created in bulk, and no existing quest is changed.` → `Nothing is created until you choose it. Each “Create this” opens the blank Create form — enter the title and minutes shown and confirm it yourself. No bulk creation, no existing quest changed.`
12. `No proposed quest is shown — the remaining proposals were hidden by your earlier feedback.` → `No proposed quest shown — the rest were hidden by your earlier feedback.`

CheckInSheet.kt (4):
1. `Three taps about today. This is self-reported — not a measurement and not a medical check. It is saved only on this phone, it is never sent anywhere, it never appears in a notification, and you can edit or delete any day's check-in. Answering is always optional.` → `Three taps about today. Self-reported — not a measurement, not a medical check. Saved only on this phone, never sent anywhere, never in a notification; you can edit or delete any day. Answering is always optional.`
2. `You already checked in today — saving replaces today's answers.` → `Already checked in today — saving replaces today's answers.`
3. `${...} check-in(s) in the last ${...} days. At least ${...} are needed before any trend is shown — no pattern is guessed from fewer.` → `${...} check-in(s) in the last ${...} days. At least ${...} are needed for a trend — no pattern is guessed from fewer.`
4. `Averages are of the 1–5 taps you entered, across ${...} check-in(s).` → `Averages of your 1–5 taps, across ${...} check-in(s).`

Deliberately unchanged: all number/condition/template strings, error strings, engine-supplied copy, already-short card titles, the chart accessibility description, field labels/placeholders carrying formats. No new XP/coin/buff/shield/streak claims anywhere.

## 5. Deliberately not built (Phases 3–4)

Intro/docs redesign, other screens, navigation-wide shared transitions, illustrations library, quarter skies/auras, recomposition isolation. The hub's other tools living inside HubScreen.kt (CheckIn/React/Workload/Overload sections) kept their strings per ownership (Slice A changed none).

## 6. Verification (coordinator, independent)

- Build-audit skill reread before verifying. Scanner `tools/v32_scanner.py`: 0/0 on 94 files.
- Diff vs the V35 zip: exactly 5 changed files (HubScreen, LifeIntelligencePrefs, WeeklyReviewSection, GoalPlannerSection, CheckInSheet) + 2 new files (HubBentoTile, LifePulseOrb). Version 350, DB 13, no migration files touched. LifeQuestV34 byte-identical to the FIXED-26 zip.
- Inventory greps: arc, hero, error, all 7 tool cards, all section composables (each called once inside its tile body), all routes (`forge`/`focus`/`reflection`/`settings`/`goals`/`create`/`quest/<id>`), back button, disclaimer text — all present. Removed-line diffs: HubScreen removals are only the old wrappers/stagger/separate detail block (per §1); section-file removals are string literals only; prefs removal is the old wipe doc/body.
- Orb wired exactly once with the exact signature; all 10 tiles present with icon + short title + pill; prefs keys + defaults (plan expanded, rest collapsed) + wipe enumeration verified; `getStateFlow` 0; 0 TODOs in changed/new files; no new INTERNET references (only a pre-existing KDoc comment noting its absence); labels + reduced-motion gating on all new animations; no FQN extension calls; `weight(1f)` inside RowScope only; all new-file imports audited present.
- ONE compile item needs the Mac build to confirm (no JDK/SDK here): `label = ...` params on `expandVertically`/`shrinkVertically` in HubBentoTile.kt (Compose 1.7 animation factories; no in-tree precedent uses labels on those two factories). `fadeIn`/`fadeOut` labels are standard in 1.7.
- Behavior note: collapsing a tile while a dialog/sheet from its section is open removes that section from composition and dismisses the dialog; nothing is saved until confirmed, so no data loss.

## 7. Phone proof spots (check order)

1. Open the hub: Orb renders in the hero above "Life Intelligence"; arc above it unchanged; hero stats/date/capacity unchanged.
2. Only "Today's Plan" is expanded; every other tile shows icon + short title + pill + "Deep Insight" chip. Tap a header to expand/collapse; tap "Deep Insight" to expand.
3. Expand each tile in turn and confirm its full content, actions, and routes work exactly as before (check-in, reactions, workload, goal planner, overload, weekly review, help-me-start, more tools, disclaimer).
4. Kill and reopen the app: expanded/collapsed states persist per tile.
5. Toggle reduced motion / animator off: tiles appear/disappear instantly, Orb is static, no stagger change.
6. With 0 streak: Orb shows a calm glow and no streak number anywhere.
