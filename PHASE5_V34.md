# PHASE5_V34 — Display-only Chrono-Quarters + animation polish (user-approved)

Same version 34.0.0-v34 / versionCode 340, DB v12. NO migration, NO new
route, NO new dependency, NO network. The user chose "display only, no
XP changes" over the pasted spec's reward-changing design; everything
below follows that choice.

## Governing decision

Quarters describe the time of day in plain words only. A quest's quarter
is DERIVED from its scheduledStart hour; a completion's quarter is
DERIVED from its completedAt hour. No stored tag, no QuestEntity change,
no new quest status. Formulas, prices, streak math, penalties, and
unlocks are untouched everywhere.

## What was built

### A. Chrono engine (new `core/engine/ChronoQuarters.kt` + `ChronoQuartersTest.kt`)
Pure Kotlin, no Android/Room/Compose. `DayQuarter { DAWN, ZENITH, DUSK,
NIGHT, ANYTIME }`; `ChronoQuarters` object: `quarterOfHour`,
`quarterOfEpochMilli`, `millisUntilNextQuarter`,
`quarterProgressFraction`, `quarterLabel`, `quarterPlainDescription`
(one short plain sentence each, no numbers, no XP/coin/buff claims),
`currentQuarter` returning `QuarterInfo(quarter, endsAtMs,
millisRemaining)`. Windows: DAWN 6..11, ZENITH 12..17, DUSK 18..21,
NIGHT 22..23 + 0..5 (wraps midnight; boundaries are local wall-clock
instants). Out-of-range hours use modulo 24 (documented + tested).
No StateFlow, no ticker, no manager — ticking lives in the banner.
23 JVM tests: all 9 boundaries, all 24 hours, progress fractions,
millis-until-next exact values, zone behaviour (UTC / New York /
Kolkata), forbidden-word assertions on labels/descriptions. UNRUN here.

### B. Home quarter banner (new `feature/home/ChronoQuarterBanner.kt` + one HomeScreen wiring)
Collapsible `GlassBentoCard` (quarter accent only — DAWN amber, ZENITH
green, DUSK violet, NIGHT periwinkle) directly under the HUD/Lost card
and above the mascot habitat; habitat/hero/HUD unmoved. Header: quarter
icon + title + plain description + chevron (default expanded).
Expanded: `LinearProgressIndicator` from `quarterProgressFraction`
(`animateFloatAsState`, label "quarter-progress") + "Next quarter in
H:MM" + tab row (All/Dawn/Zenith/Dusk/Night). Minute tick via a local
`LaunchedEffect` loop (60s). Quarter rollover while composed: one-line
"\<Quarter\> has begun" note (clears on next tick) + one subtle
`TextHandleMove` haptic. Reduced motion: instant progress, haptic
suppressed. The tab filters ONLY the "Today's Quest" list
(`displayedQuests`, derived from `todaysQuests` by scheduledStart
quarter; All = unfiltered). Hero, Coach, habitat, HUD tiles, suggestion
card never change with the filter. A filtered-empty state shows "No
quests in this part of the day" + "Show all" action (the settled copy
would have been false under a filter). No mascot/health changes.

### C. Store animation polish (`StoreScreen.kt` + `RewardDetail.kt`, additive)
- Press scale on `StoreTileCore`: 0.94f → 1.0f, bouncy/low-stiffness
  spring, label "store-tile-press", non-consuming press observation
  (TactileCard has lip-slide only, no scale; its InteractionSource is
  internal). Reduced motion snaps.
- Coin ticker: SKIPPED — the pinned header already animates via
  `AnimatedOdometerText`. No second ticker added.
- Grid purchase burst: SKIPPED — the sheet's `CoinBurstParticles`
  (16 dots) + flip + fly-to-badge + odometer already cover it; a grid
  burst needed new nonce plumbing + a second particle system.
- Insufficient-funds shake: BUILT on the detail sheet. The Buy button
  stays tappable when unaffordable (muted colours); an unaffordable tap
  only bumps a nonce — `onBuy` is NEVER called — playing the keyframes
  offsetX shake (-12, 12, -8, 8, 0 over 350ms) + crimson price flash +
  LongPress haptic. Affordable path and atomic `PurchaseEngine`
  untouched; STATIC pricing untouched.
- Rarity glow: BUILT alongside `affordableGlow` — Epic/Legendary tiles
  that are not affordable-glowing get the existing
  `holographicShimmer` tinted with the rarity colour. No new helper.
- Shared transitions: SKIPPED — `RewardDetailSheet` is a
  `ModalBottomSheet` in a separate window; cross-window shared
  elements cannot morph. The sheet was not restructured to force it.

### D. History quarter analytics (`QuestBoardScreen.kt` + new `QuarterBreakdownChart.kt`)
- Quarter Breakdown header item (scrolls with the list, after the week
  recap, before the date strip): Canvas segmented bar in the four
  accent colours + per-quarter counts ("1 quest" / "N quests", no
  percentages) + a plain-words most-productive line. Animates from 0
  (`animateFloatAsState`, FastOutSlowInEasing, 900ms, label
  "quarter-share"; instant under reduced motion). Counts come from
  `completedQuarterCounts()`: COMPLETED quests only, quarter from
  `completedAt`; untimestamped completions skipped. Empty state: "No
  completed quests yet", no chart, no division. The chart is GLOBAL
  (all history, like the other header summaries); the chips below are
  the selection-scoped view.
- Quarter filter chips (second LazyRow, existing status chips
  untouched): All/Dawn/Zenith/Dusk/Night/Missed (Missed = DEAD), an
  independent AND dimension. Rule: completed quests filter by
  `completedAt` quarter, others by `scheduledStart` quarter;
  untimestamped completions match All only. Existing empty-state
  actions now also reset the quarter filter. No `animateItem` added
  (rows already stagger); stable quest-id keys kept.
- Expandable rows: the card body toggles an `AnimatedVisibility`
  drawer (expandVertically+fadeIn / shrinkVertically+fadeOut) with
  formatted completion timestamp, quarter finished in, and the
  RECORDED `xpAwarded`/`coinsAwarded` only — no invented base/bonus/
  multiplier breakdown. Navigation moved to a dedicated "View quest
  details →" button inside the drawer (no nested click handlers);
  the Lost & recovery link is unchanged. Non-completed rows show
  "Not finished yet".

### E. Stability audit (no edits; findings + recommendations)
Audited by reading + grep; `MainActivity.kt` left byte-identical.
- Video: release-on-dispose EXISTS (`HolographicMascot.kt`
  `onSurfaceTextureDestroyed` stops/releases). Pause-on-ON_PAUSE does
  NOT exist anywhere in the video path — bounded gap (≤12s background
  audio per fresh launch). NOT FIXED in this round: the player is a
  private var inside `HolographicMascot.kt`, which no slice owned, and
  the path is historically fragile — see R1 below. Do not fix it from
  MainActivity (it has no player handle; dismissing on pause would
  change once-per-launch semantics).
- Disk I/O: no change needed. All DAO methods suspend/Flow, no
  `allowMainThreadQueries`, seed on `Dispatchers.IO`, prefs use
  `apply()` except R2; deletes/copies on IO. One exception: see R2.
- Time math: no change needed. New quarter code is java.time-only;
  streak/midnight logic untouched; pre-existing epoch day-constants
  elsewhere left alone deliberately.
- Recomposition: no change needed. `QuarterInfo` needs no
  `@Stable`/`@Immutable` (enum + Long fields, file is Compose-free by
  design); zero such annotations exist in the tree; affordability
  shelves already use keyed `remember`.
- Double-click guards: verified at engine + UI (transactional
  idempotent `completeQuest` + `finishing` flag; atomic `buyVoucher`
  + `purchaseBusy` / `clearedBusy`). No bare unguarded button found.

RECOMMENDATIONS (not applied; need an explicit follow-up round):
- R1: in `HolographicMascot.kt` `MascotIntroVideo`, hoist the
  MediaPlayer ref, add `DisposableEffect` + `LifecycleEventObserver`
  pausing on ON_PAUSE and resuming on ON_RESUME only if it was
  playing; preserve centring, skip, 12s timeout, once-only finish.
- R2: in `OnboardingScreen.kt` `finishSaving`, wrap the single
  synchronous prefs `commit()` in `withContext(Dispatchers.IO)`
  (the skip path already does this). One-shot per install; keep the
  `commit()` + return-value check.

## Display-only mapping table (spec asked → built / not built)

| Spec asked | Built | Deliberately not built (why) |
|---|---|---|
| DayQuarter enum + StateFlow manager | Enum + pure functions; tick local to banner | No StateFlow/manager — screens take (db, nav), no ViewModels |
| +25% XP / +15% gold (Q1) | Quarter label + plain description only | User chose display-only; formulas are the contract |
| 1.2x→1.5x combo multiplier (Q2) | Not built | Same — would change XP math |
| Streak Freeze Fragments / Streak Shield, 15% store discount (Q3) | Not built | Fictional currency + STATIC pricing are settled |
| 50% XP cut / Well-Rested +10% buff (Q4) | Not built | Same — would change XP math |
| OVERDUE_QUARTER status | Not built | No new quest status; lifecycle unchanged |
| Quarter HUD banner + filter tabs | Built (Home, Today's list only) | — |
| Quarter transition banner + haptic | Built (in-banner note + one subtle haptic) | No notification/worker |
| Shared transitions (Store) | Not built | Detail sheet is a separate-window ModalBottomSheet; cannot morph |
| Press physics / coin ticker / burst / shake / shimmer | Press + shake + shimmer built; ticker + grid burst skipped | Already existed (odometer, sheet burst) — no duplicates |
| History stagger + keys | Kept existing stagger + id keys | No animateItem — would double-animate |
| Quarter breakdown chart | Built (global, counts only) | No percentages-as-rewards; no XP breakdown |
| Expandable history cards | Built (recorded awards only) | No base/bonus/multiplier invention |
| Filter chip morphing | Quarter chips alongside existing filters | — |
| Video lifecycle / IO / recomposition / guards | Audited; R1 + R2 recommended, not applied | See §E |
| ChronoQuarterManager / dayQuarter field / migration | Not built | Derived quarters, no stored tag, DB stays v12 |

## Honest limits

- NOT compiled, NOT unit-tested, NOT device-tested here (no Android
  SDK/Java on this VM). The Mac rebuild + `./gradlew
  testDebugUnitTest` (ChronoQuartersTest 23 tests; ForgeEngine,
  MascotLines, NotificationCopy, LifeIntelligence tests from earlier
  rounds also unrun) are still required before calling anything
  passing. `WbTwilight`/`WbSunny`/`KeyboardArrowUp`/`Down` icon
  resolution and the `LinearProgressIndicator` lambda-progress form
  need the Mac build to confirm.
- Banner tick is local to Home (no worker/ticker elsewhere); the
  quarter shown on other screens comes from each screen's own
  derivation at composition time.
- The chart's global scope is a judgement call (see §D); scoping it
  to the current selection is a one-line change if wanted.
- R1/R2 (above) remain open by design in this round.

## Phone proof spots (check order)

1. Home, morning/afternoon/evening/night: banner shows the right
   quarter name + plain line; collapse/expand works; progress bar
   moves; "Next quarter in H:MM" is sensible.
2. Home quarter tabs: Dawn tab shows only today's quests starting
   06:00–11:59; All restores everything; hero/Coach/habitat unchanged.
3. Store: press a tile (slight squash); Epic/Legendary unaffordable
   tiles shimmer; tap Buy without enough coins (shake + red price,
   no purchase, no dialog); affordable Buy unchanged.
4. Quest History: breakdown bar + counts match completed quests;
   quarter chips filter; tap a row (drawer opens with timestamp,
   quarter, recorded XP/coins); "View quest details" still navigates.
5. Leave the app open across a quarter boundary (or change clock):
   one-line "begun" note + one soft haptic, no notification.

## Parent verification fix (2026-10-28, before zipping)
- `ChronoQuarterBanner.kt:176` used the lambda form `LinearProgressIndicator(progress = { animatedProgress })`. That overload does not exist in Material3 1.3.0 (Compose BOM 2024.09.00); it would fail the Mac build. Changed to the Float form `progress = animatedProgress` (same animated value, `by animateFloatAsState`). No other lambda-progress call exists in the new/changed files.
