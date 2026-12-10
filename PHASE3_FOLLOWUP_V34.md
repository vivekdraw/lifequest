# PHASE3_FOLLOWUP_V34 — Focus deep-link + hub redesign + Phase 3 entries

Same version **34.0.0-v34, versionCode 340, DB v12**. No migration.
No rules, formulas, prices, ledger, camera handoff, onboarding, or
dock changes. Follow-up to FIXED-21 (Phase 3), at the user's request:
the Focus Room must open from a started quest with that quest's timer,
the Life Intelligence hub needed a stronger design, and the Phase 3
screens needed to be reachable where the player actually uses them.

## 1. Focus Room opens from a quest, with that quest's time

Files: `MainActivity.kt`, `feature/focus/FocusRoomScreen.kt`,
`core/ui/Celebrations.kt` (FocusBattleRing only),
`feature/questdetail/QuestDetailScreen.kt` (focus wiring only).
`FocusStarterSheet.kt` untouched — it is a different sheet.

- New child route `focus/{questId}` (LongType, `?: 0L` fallback),
  added immediately after `composable("focus")`. `routeDepth`
  else→6 covers it; `BAR_ROUTES`/`DOCK_TABS` untouched. The old
  `composable("focus")` call site compiles unchanged:
  `FocusRoomScreen(db, nav, questId: Long? = null)`.
- Preset quest resolves from the already-observed quest list — no
  new DAO call. `questId` null/0, still loading, deleted, or
  COMPLETED/DEAD → exactly the standalone room (default chips,
  picker visible).
- Open quest (UPCOMING/ACTIVE/PENDING) → linked mode: the chip
  picker is hidden, the existing linked-quest card is reused
  (title + field · minutes · status + "Open quest →"), and the
  duration is preset ONCE per questId while the timer is IDLE
  (guard flag; never re-applies, never hijacks a running/paused
  timer):
  - ACTIVE → whole minutes left until `endTime()`, coerced to
    1..quest.minutes, frozen at first sight so the chip list
    cannot drift as the deadline approaches.
  - UPCOMING/PENDING → the quest's full minutes.
  - Chips become `(15, 25, 45, 60, 90 + preset).distinct().sorted()`
    with the preset selected. Standalone mode keeps the 5 chips.
- The timer still starts ONLY when the user taps Start in the
  Focus Room. Opening the room never auto-starts it. Deadline
  math, pause/resume/reset, finish-once, visit counter, and the
  no-writes/no-coins rules are unchanged.
- `FocusBattleRing` gained optional `onClick: (() -> Unit)? = null`.
  When supplied, the outer card carries the "Open Focus Room"
  semantics + clickable (Role.Button); the ring's own ticking,
  pulse, and inner Focus/Pause button are untouched, and the
  inner button still wins taps on itself. When null, the modifier
  chain is identical to before.
- Quest detail: the ring (ACTIVE/PENDING block) now navigates to
  `focus/{id}` on tap, and a full-width "Focus Room" button sits
  after "Help me start" (8.dp spacer) in the UPCOMING/ACTIVE/
  PENDING block. Camera, complete, and delete paths untouched.

Disclosed deviations from the plan: the linked-card detail line
(field · minutes · status) is unconditional on the one shared
card, so a manually linked quest shows it too; the "Link a quest
(optional)" header stays visible in linked mode; the
UPCOMING/PENDING preset is coerced to ≥1 minute (identical for
every valid quest); the guard flag is set on first linked
appearance even if the timer is not IDLE at that instant, so the
duration can never apply later and disturb a running timer.

## 2. Life Intelligence hub redesign (presentation only)

File: `feature/lifeintelligence/LifeIntelligenceHubScreen.kt` ONLY.
Every hub computation, every card action, every section
composable, error/loading/disclaimer text, and every route/target
is behaviour-identical — verified by diff: removed lines are only
the old title/explainer, the old plan-card shell, the old
More-tools rows, and the old `forEach` header.

- Hero: one `GlassBentoCard` (NeonPeriwinkle) with the SAME title
  and SAME explainer wording, plus a date line (existing
  `formatDayLabel(today)`) and three mini-stats from
  already-computed in-scope values, as plain Text: minutes
  planned, quests done today (inline count display only, no new
  state or data read), check-in streak days.
- Entrances: existing `staggeredEntrance(index)` (gates reduced
  motion internally) on hero 0, plan card 1, More tools 2, Tools
  header 3, each tool card 4+i (Box wrapper at the call site;
  `HubToolCardRow` signature untouched), open-tool section next,
  disclaimer last. Column spacing/paddings unchanged. Back
  button, error, and loading states were left unstaggered (they
  precede the hero).
- Capacity bar: the plan-card fraction animates via
  `animateFloatAsState` (tween 600ms; fraction used directly
  under reduced motion) into the existing `LQProgressBar` call.
  Nothing else in the plan card changed.
- More tools: rebuilt as `GlassBentoCard` (ElectricViolet), SAME
  3 rows/routes/targets, 48dp targets, same navigation and
  chevron, plus a leading icon (only icons already used in the
  tree: AutoAwesome / Timer / MenuBook) and one-line subtitles:
  "Turn a goal into quests", "A quiet timer for focused work",
  "Private notes, saved on this phone".
- No new colours (LQColors only), no blur/RenderEffect, no new
  assets or dependencies.

## 3. Phase 3 screens where the player actually uses them

- Home (`HomeScreen.kt`, insertion only): after the suggestion
  card, a NEUTRAL `LQFilledCard` row — "Got a bigger goal? Forge
  it into quests →" — navigates to `forge`. Suggestion card,
  Coach, habitat, and quest rows untouched. (Note: the card uses
  `LQFilledCard`'s own onClick, like its neighbours, so it has no
  separate Role.Button semantics.)
- Create (`CreateQuestScreen.kt`, one line): under the subtitle,
  a TextButton — "Have a bigger goal? Let Forge split it into
  quests →" — navigates to `forge`. Templates, fields, gating,
  and save logic untouched.
- Progress (`ProgressScreen.kt`, insertion + one import):
  after the "Life Intelligence hub" button, one RAISED
  `LQFilledCard` titled "More" with Profile-style 48dp chevron
  rows: "My trophies" → `trophies`, "Reflection Journal" →
  `reflection`. Headline, coach thought, weekly review, hub
  button, and AnalyticsTab untouched.

## Verification

- String-aware scanner (`tools/v32_scanner.py`): 0/0 unbalanced
  on 81 files under `app/src` (same count as FIXED-21).
- Diff vs the FIXED-21 zip: exactly 8 files differ, all owned by
  this round (MainActivity, Celebrations, FocusRoomScreen,
  HomeScreen, HubScreen, ProgressScreen, CreateQuestScreen,
  QuestDetailScreen); no new files. `Models.kt`, `Engines.kt`,
  `Brain.kt`, `StoreEconomy.kt`, `PurchaseEngine.kt`, and
  `FocusStarterSheet.kt` untouched. Zero `getStateFlow` in the
  tree; zero TODOs added (the one hit is the pre-existing V28
  resolved-TODO comment); no INTERNET permission or new
  dependency (the one "INTERNET" hit is the pre-existing
  CameraScreen KDoc noting the app has none).
- Import/scope sweeps per the build-audit skill: every added
  symbol's import verified in its file (semantics/Role in
  Celebrations, field/status labels in Focus Room, icons +
  GlassBentoCard + staggeredEntrance + rememberReducedMotion in
  the hub, heightIn in Progress); `matchParentSize` /
  `awaitPointerEventScope` untouched; no `sizeTransform`.
- NOT compiled or device-tested here: no Android SDK / Java on
  this machine. Mac rebuild required.

## Honest limits

- The Focus Room timer does not auto-start on open and still
  resets on rotation or leaving the screen (unchanged from
  FIXED-21).
- Hub data still loads once on entry (no ticker; `nowMs` is
  remember-once) — the redesign is presentation only.
- The ring tap and the "Focus Room" button are the only new
  navigation paths into `focus/{questId}`; the hub's
  focus-starter card action is unchanged (it still goes to the
  quest detail).

## Proof spots (check on the phone)

1. Start a quest (or open an upcoming one) → tap the Focus
   Room button (or tap the ticking ring): the room opens with
   the quest linked, the picker hidden, and the timer preset to
   the remaining minutes (active) or the full minutes
   (upcoming) — timer idle until you tap Start.
2. Open `focus/{id}` for a finished/lost quest (e.g. via an old
   link): the room behaves exactly as the standalone room.
3. Hub: glass hero card with date + 3 mini-stats; cards cascade
   in on entry; the capacity bar fills smoothly; More-tools
   rows show icons + subtitles and go to the same 3 screens.
4. Home: Forge row right under the suggestion card. Create:
   Forge link under the subtitle. Progress: "More" card with
   Trophies + Journal rows.
