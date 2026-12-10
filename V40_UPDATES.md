# LifeQuest V40 — Slice C (final): Today removals, dark-only Today, quarter hero

Version 40.0.0-v40, versionCode 400, DB v13 unchanged. Slice C files
only: `HomeScreen.kt`, `ChronoQuarterBanner.kt`, `Components.kt`
(non-dock regions), and this note. No zip was produced (per brief).
**Not compiled or device-tested here** — see Test/build report.

Slice A (already landed, not redone): `LQNightColors` (89 vals, each
reading its `NightPalette` field verbatim) in Theme.kt;
`quarterWindowStartMs` + `quarterVerdict` in ChronoQuarters.kt with
unrun tests; version 400/40.0.0-v40. Slice B (already landed, not
touched): the dock rebuild in Components.kt — see Dock measurements.
No new dependencies, no new hexes, no new navigation destinations,
no business-rule changes. No banned verdict wording appears in
code or UI (grep-verified, including in comments).

## 1. Removals — Today only (HomeScreen.kt)

Deleted from HomeScreen.kt (line numbers are the pre-edit V40 file,
1697 lines; the file is 1501 lines after all Slice C edits). All
deleted blocks were Today-screen UI only. QuestBoard/Progress
counts and charts are NOT removed.

| Deleted block | Original lines | What it was |
|---|---|---|
| Glance computations | 273–310 | Comment + `urgentTodayCount`, `weekDays`, `weekQuestCounts`, `weekXpPoints`, `weekXpLabels` |
| "Today at a glance" block | 549–694 | `LQSectionHeader("Today at a glance")`, `LQProgressRing` summary row, two 2×2 `LQMetricTile` rows (Total/Done/Pending/Urgent), 7-day week strip Row + "Last 7 days · dots…" caption, trailing `Spacer(12.dp)` |
| "XP over the last 7 days" block | 857–892 | Comment + `LQChartShell`/`LQLineChart` block (peak/average text) and its partner `LQEmptyState` ("No XP earned in the last 7 days") |

Computations were deleted only after grep proved zero remaining
uses in the file: `urgentTodayCount` was used only by the glance
row/tiles; `weekDays`/`weekQuestCounts` only by the week strip;
`weekXpPoints`/`weekXpLabels` only by the chart block. Kept:
`progress`, `settledToday`, `todaysAll`, `todaysQuests` (mascot,
AnatomyStage, Today's list, Coach all still use them) and every
other computation still used by Today's list, Next-up, HUD,
mascot, capsule, or hub entries.

Imports removed from HomeScreen.kt only, each grep-proven unused
in that file after the deletions: `LQChartShell`, `LQLineChart`,
`LQMetricTile`, `LQProgressRing`, `LQSectionHeader`, Icons
`List`/`CheckCircle`/`Schedule`/`ShowChart`/`WarningAmber`, and
the `semantics`/`contentDescription` imports (only the week strip
used the semantics DSL). No shared symbol was deleted:
`LQProgressRing`, `LQMetricTile`, `LQLineChart`, `LQChartShell`
still exist in LQDesignSystem.kt/LQCharts.kt and are still used by
QuestBoard/Progress.

## 2. Dark-only Today

### Mechanism

Home renders dark in **both** theme settings; the theme toggle
keeps working everywhere else (palette switching, system bars,
and `LQColors` are untouched — Theme.kt was not edited).

- Home's root Box background is `LQNightColors.Canvas` (opaque,
  full size).
- Every Home-owned Text/Icon/background/border in HomeScreen.kt
  reads `LQNightColors.*` (60 code-line swaps, verified: zero
  `LQColors.` references remain in HomeScreen.kt code; the one
  remaining mention is a prose comment). This covers the
  greeting, date pill, HUD tiles, XP-bar text, Next-up card,
  Today's Quests header, quest rows (CompactQuestRow /
  SwipeableQuestRow), Goals / Next-treat / suggestion / Forge
  cards, Coach panel + facts, hub entry surroundings, the
  reckoning overlay, and the health pill.
- Shared components used on Home: explicit dark colours at the
  Home call site via existing colour params where they exist;
  otherwise an optional `dark: Boolean = false` param added to
  the component in Components.kt (default = current behaviour,
  other screens unchanged). No default was changed.
- `homeQuarterAccent()` (Home-local helper) now reads
  `LQNightColors` quarter accents, so the today-row hairline and
  the reckoning accent read on the dark canvas.
- Field colours on Home read a new Home-local helper
  `nightFieldColor()` (`LQNightColors.Field*`); `fieldColor()`
  in Icons.kt is untouched for every other screen.
- Reckoning scrim: `LQNightColors.Canvas.copy(alpha = 0.55f)`.
  The previous `TextPrimary` scrim would be a light veil in the
  night palette and would brighten instead of dimming over the
  dark canvas.
- Mascot PNGs are never tinted. The pre-coloured
  mascot_red/mascot_yellow layering (AnatomyStage,
  StaticAnatomyFrame) is unchanged.

### Per-component audit table

| Component | File | Dark handling on Home |
|---|---|---|
| `LQFilledCard` | Components.kt | NEW `dark` param. Home passes `dark = true` at all 6 call sites (Next-up, Goals, Next-treat, suggestion, Forge, StaticAnatomyFrame). Fill + border read night tokens. |
| `LQStatusBadge` | Components.kt | NO CHANGE. Fills are `darkenFill()` semantic colours + white text (NEUTRAL = overlay fill + primary text); self-contrasting in both palettes and on the dark canvas. |
| `LQSectionHeader` | Components.kt | NO CHANGE. No longer used anywhere on Home after the glance removal (the banner builds its own header row per Task 3 row order), so no dark variant was added. |
| `LQEmptyState` | Components.kt | NEW `dark` param (icon fill/tint, title/body night tokens; passes `dark` to its `LQPrimaryButton`). Home passes `dark = true` at all 3 remaining call sites. |
| `LQPrimaryButton` | Components.kt | NEW `dark` param. Only the disabled colours + container token switch (violet fill + white text are contrast-safe in both palettes). Home passes `dark = true` ("Add it", via empty states). |
| `LQSecondaryButton` | Components.kt | NEW `dark` param (container/content/disabled night tokens). Home passes `dark = true` at all 4 call sites. |
| `LQCoachPanel` | Components.kt | NEW `dark` param (shell/border/text night tokens; passes `dark` to its action button). Home passes `dark = true`. |
| `LifeIntelligenceHubEntry` | Components.kt | NO CHANGE. Deep violet gradient + white text + periwinkle border is self-contrasting on the dark canvas in both palettes. |
| `UniformStatTile` | Components.kt | NO CHANGE NEEDED. Existing `fill` param: Home passes `LQNightColors.Surface`; accent + odometer colours passed as night tokens at the call site. |
| `GhostXpBar` | Celebrations.kt | NO CHANGE (file outside Slice C scope). Track = `BorderSubtle` hairline, fill = violet, crest = white: reads on the dark canvas in both themes; the Day-palette light track is visible on dark, the Night-palette track is subtle with the fill visible. |
| `ScreenHeadline` | Components.kt | NO CHANGE NEEDED. Existing `color` param: Home passes `LQNightColors.TextPrimary`. |
| `LQProgressBar` | Components.kt | NEW `dark` param (track only; caller owns the fill). Home passes `dark = true` at all 3 call sites. |
| `MascotHabitat` | MascotHabitat.kt | NO CHANGE (file outside Slice C scope; no colour params exist). Kept as-is: its glass card + low-alpha clock skybox are contained art inside the card, not a full-screen wash; the black mascot still reads against the light skybox and the floating dots stay visible. A `dark` param here is a follow-up item (see Known limitations). |
| `AnatomyStage` | Components.kt | NEW `dark` param. Scene glow/particles/ring/progress/ridge colours switch to night tokens via locals; field-node colours use a new `darkFieldColor()` helper (night field tokens). Default false: the only caller is Home. Mascot PNGs untouched. |
| `MascotAuraPedestal` | LifeQuestIllustrations.kt | NO CHANGE (file outside Slice C scope). Kept: its daylight radial wash (`ShopFill` → `QuestFill` → `Canvas`) is a contained radial behind the figure only, and helps the black mascot read on dark in the Day theme; the accent glow/rings/particles come from the theme-independent `AnatomyState.color`. A `dark` param here is a follow-up item. |
| `QuarterSky` | LifeQuestIllustrations.kt | KEPT, audited. With `drawBaseGradient = false` it paints NO opaque base — only celestial body, stars, bands and mountain silhouettes layer over the dark canvas. Its light pastel fills (Day palette) read as light art on dark; no text sits on it. No change needed. |
| `ReactiveAmbientBackground` | AmbientBackground.kt | **OMITTED on Home only** (deviation, see §5). It paints an opaque `LQColors.Canvas` rect + mood washes, which in the Day theme setting would cover the dark root. Home now shows dark canvas + QuarterSky art only. Other screens still call it unchanged. |
| `CriticalVignette` | HomeScreen.kt (local) | Switched to `LQNightColors.CrimsonDanger` (same hue family, night value). |
| `GlassBentoCard` | GlassBentoCard.kt | NOT USED by the rebuilt banner (see §5). Its file is outside Slice C scope and it has no dark variant; the banner shell replicates its geometry with night tokens. GlassBentoCard itself is untouched for its other call sites. |

No light-on-light or dark-on-dark text remains on Today in
either theme setting, by construction: every text colour on the
screen is either a night token, a self-contrasting badge/button
fill, or a field/status colour that reads on dark (night field
tokens / hardcoded `AnatomyState` status colours / white).

## 3. Quarter hero block (ChronoQuarterBanner.kt, rebuilt)

Placement: hero directly after the HUD + Next-up card (when
Next-up exists; else directly after the HUD), ALWAYS before the
mascot, in normal Column flow. Old call site below the mascot
deleted. The banner is called only from Home (grep-verified).

Layout (flow-based, Column `spacedBy(12.dp)`, card padding 16.dp,
radius 24.dp, border 1.dp — 2.dp in the final hour, shadow 6.dp —
10.dp in the final hour), in row order:

- (a) Header row: quarter name via `quarterLabel()`, window
  text, countdown HH:MM:SS (`QuarterCountdownText`, the existing
  isolated 1-second tick; no new ticker).
- (b) Segment bar row: plain Row of 4 clickable segment Boxes,
  height 64.dp, radius 50. Each segment: fill gradient, icon
  (16.dp), label (11.sp) in a Column. Past = full fill + check;
  current = elapsed fill share over the muted fill; future =
  muted. Selected = bold label + full-strength icon/label colour
  (never an outline). Taps keep the Today's-list filter;
  "Show all" (48.dp-min pill, in flow under the bar) clears it.
- (c) Centre percentage row: 200.dp ring (Canvas, 10.dp stroke)
  drawn BEHIND a centred Column ("% text" at **52.sp** +
  "through" at 12.sp, Column horizontal padding 12.dp). Ring and
  percentage carry NO clickable.
- (d) Completions line: "N quests done this quarter", always
  shown, honestly including 0 ("0 quests done this quarter").
- (e) Verdict line: icon + text from `quarterVerdict` (never
  colour alone).
- (f) Life Intelligence link row: real 48.dp
  `LQSecondaryButton` (dark) labelled "See Life Intelligence",
  navigating to the existing route `"intelligence"` via a
  callback owned by Home (`nav.navigate("intelligence")`). Route
  re-verified by grep in MainActivity.kt: `composable("intelligence")`
  (line 621; also the dock/tab handling at lines 419/425). The
  hub itself is UNTOUCHED.
- (g) Description + next-quarter text + transition note, as
  before (inner Column, 4.dp gaps).

NOTHING overlaps — explicit verification item: no marker dot, no
selected-outline overlay, no shimmer overlay (`QuarterProgressShimmer`
deleted), no centre badge inside the segment bar. The only
layered drawing is the current segment's own elapsed fill share
and the ring behind the percentage text; both are sized in flow
with padding and neither intercepts taps.

### Measured layout numbers + 320dp fit check

- Card: padding 16.dp, radius 24.dp, border 1.dp (2.dp final
  hour), shadow 6.dp (10.dp final hour).
- Segment bar: height 64.dp; at 320.dp screen, inner card width
  is 256.dp, so each segment is 64.dp wide (74.dp at 360.dp);
  11.sp quarter labels ("Alpha"/"Beta"/"Gamma"/"Delta") fit.
- Ring/badge: 200.dp diameter, 10.dp stroke. % font size 52.sp.
- Gaps: 12.dp between all hero rows; 4.dp inside the (g) group
  and between warning icon and text; segment icon→label 4.dp.
- 320dp fit arithmetic (content width = 320 − 32 page padding =
  288.dp; card inner width = 288 − 32 card padding = 256.dp):
  "100%" ≈ 2.598em wide (Roboto-style bold digits ≈ 0.556em × 3
  + "%" ≈ 0.93em) ≈ 135.dp at 52.sp / 1.0× font scale, ≈ 176.dp
  at 1.3× font scale. Ring 200.dp leaves 32.dp of inset per side
  at 1.0× and 12.dp per side at 1.3×, and fits the 256.dp inner
  width with 28.dp to spare per side. At 360.dp (inner 296.dp)
  the ring has 48.dp per side. Bound stated: fit holds through
  1.3× font scale; beyond that the single-line % text may clip
  against the ring (no auto-shrink in this Compose version).
- 52.sp was kept (not reduced): it fits at 320.dp including the
  1.3× font scale by the arithmetic above.

### Motion thresholds

- Minute tick for progress (existing); countdown tick isolated
  (existing). No whole-list recomposition.
- Final hour: `millisRemaining <= 3_600_000L` (existing rule) —
  alarming: red %, red border/glow, warning icon, "Act fast"
  line, heartbeat pulse on % + ring (existing 1400ms double-thump
  keyframe pattern: scale 1 + beat×0.06, alpha 1 − beat×0.15).
- Final 15 minutes: `millisRemaining <= 900_000L` — stronger
  escalation: faster 700ms pulse (same keyframe shape, every
  time scaled ×700/1400) + "Final minutes" wording.
- Reduced motion: static alarming red + warning icon + countdown
  still ticks; no pulse, no shimmer (shimmer deleted outright).

### Verdict rule + examples + LI route

Rule (`ChronoQuarters.quarterVerdict`, pure, already landed):
done ≥ 1 → PRODUCTIVE; done == 0 && activePending ≥ 1 →
IN_PROGRESS; done == 0 && none && millisRemaining ≤ 3_600_000L
→ QUIET_ENDING; else QUIET_SO_FAR. Wiring in the banner, from
its own tick `nowMs`: `windowStart = quarterWindowStartMs(nowMs)`;
done = quests with status COMPLETED && `completedAt` in
`[windowStart, endsAt)`; activePending = quests ACTIVE/PENDING
with `quarterOfEpochMilli(scheduledStart)` == current quarter
(the same rule the QuestBoard filter uses — QuestBoard's
`displayQuarterOf` groups non-completed quests by
`quarterOfEpochMilli(scheduledStart)`). No business logic in the
composable beyond this counting + the pure helper.

| Example | Verdict |
|---|---|
| done=0, active=1, 5h left | IN_PROGRESS — "In progress — quarter still open" |
| done=2 (any active, any time left) | PRODUCTIVE — "Productive quarter" + "2 quests done this quarter" |
| done=0, active=0, 30 min left | QUIET_ENDING — "Quiet quarter — time is nearly up" |
| done=0, active=0, 5h left | QUIET_SO_FAR — "Quiet so far" |

Delta cross-midnight check: at 02:00 the Delta window start is
22:00 the previous local day and the window ends 06:00. A quest
completed at 01:00 today counts (inside [22:00 prev, 06:00));
a quest completed at 23:00 the previous day counts (same
window); a quest completed at 21:00 the previous day does not
(before the window start).

LI route: `"intelligence"` — re-verified from MainActivity.kt
by grep (do not invent; `composable("intelligence")` at line
621). The banner receives an `onSeeLifeIntelligence` callback;
Home owns the navigation call.

## 4. Dock measurements (Slice B handoff — copied verbatim)

Slice B rebuilt the dock (Components.kt, `LifeQuestDock` /
`DockTabItem` / `DockTab` and their constants). Slice C did NOT
touch that region: in the V39→V40 Components.kt diff, all Slice C
hunks end before the dock code (dock starts at V40 line 2417);
the dock-region hunks are Slice B's. Constants verified present
in the current file:

| Item | Value |
|---|---|
| Slot weights (5 tabs) | 1 / 1 / 1.4 / 1 / 1 (total 5.4) |
| Dock height | 116.dp |
| Bar height | 72.dp, bottom-aligned |
| Centre circle | min(68.dp, centreSlot − 4.dp); 66.52.dp at 320.dp; 68.dp at 360/412.dp |
| Centre glyph | 36.dp |
| Protrusion above bar | 28.dp (bar top 44.dp below dock top) |
| Rest headroom | 16.dp; ~10.8.dp at pop peak (pop 1.12 × breathing 1.03 = 1.1536) |
| Neighbour slot width at 320.dp | 50.37.dp (≥ 48.dp tap target) |
| Centre-tab lip / shadow / border | 5.dp lip, 10.dp shadow, 1.5.dp Surface border |
| Pill + spotlight | skipped only on the centre (Create) tab |

## 5. Deviations

1. **ReactiveAmbientBackground omitted on Home.** Its file is
   outside Slice C's files and it has no `dark` param; it paints
   an opaque light canvas rect in the Day theme, which defeats
   the dark root. The omission is Home-call-site-only (commented
   in HomeScreen.kt); the mood wash is lost on Home until a
   follow-up slice adds a `dark` param to AmbientBackground.kt.
   This was the only way to meet "dark in both theme settings"
   without editing a shared file outside scope.
2. **GlassBentoCard not used in the new banner.** Same reason:
   no dark variant, file outside scope. The banner shell
   replicates its geometry (24.dp radius, 16.dp padding, 6.dp
   shadow) with `LQNightColors` tokens in the banner file.
3. **No `dark` param added to MascotHabitat, MascotAuraPedestal,
   QuarterSky, or GhostXpBar** — all live outside Slice C's
   files. They are kept with the behaviour documented in the
   audit table; the habitat card and pedestal daylight wash stay
   light in the Day theme (contained art behind the figure).
4. **LQSectionHeader got no dark param** (considered, then
   reverted): it is no longer used on Home at all, so adding API
   surface for no call site would be dead code.
5. **Banner navigation via callback**, not a NavController
   parameter: `onSeeLifeIntelligence` keeps the banner
   navigation-free; Home owns the verified route string.
6. **Reckoning scrim uses the night canvas colour**, not the
   night text colour (see §2) — a deliberate contrast fix, not
   a token-for-token swap.

Nothing was half-built: every part above is either fully done
or explicitly kept intact and flagged here.

## 6. Test/build report

Commands attempted and actual results:

- `python3 tools/v32_scanner.py app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt app/src/main/java/com/lifequest/app/core/ui/Components.kt`
  → OK, 0/0 on all 3 files. Re-run after every span edit; final
  full run: `python3 tools/v32_scanner.py app/src/main/java` →
  SUMMARY files=78, unbalanced_files=0, total ()=0 {}=0 []=0.
- `diff -rq LifeQuestV39 LifeQuestV40` → only the Slice A/B
  files (build.gradle.kts, ChronoQuarters.kt, Components.kt,
  Theme.kt, SettingsScreen.kt, ChronoQuartersTest.kt) plus the
  two Slice C files (HomeScreen.kt, ChronoQuarterBanner.kt).
  Nothing unexpected; no other file differs. V40_UPDATES.md is
  the one new file.
- Grep audits: `getStateFlow` = 0 in Slice C files;
  banned-verdict-word grep (case-insensitive) = 0 in Slice C files;
  `LQColors.` = 0 in HomeScreen.kt code and 0 in
  ChronoQuarterBanner.kt; no new hex literals in the banner;
  mascot PNG md5s identical V39↔V40 (home bd8968ec…,
  red ad995080…, yellow eb4d3ae5…).
- Hidden-worth grep: the two pre-existing `Formulas.taskXp` /
  `taskCoins` sites in HomeScreen.kt are unchanged in purpose —
  line ~774 `taskCoins` = the suggestion-preview paired-treat
  estimate (preview only, quest does not exist yet); line ~876
  `taskXp` = the Coach kept-XP computation. Neither is a
  Cleared-screen display; QuestClearedScreen is untouched.
- Toolchain block: **no Java/SDK on this VM** — `command -v
  java javac kotlinc gradle` returned nothing; `ANDROID_HOME` /
  `ANDROID_SDK_ROOT` unset. `./gradlew` was NOT run; unit tests
  (including the new `quarterVerdict` tests) are UNRUN. No
  build is claimed to pass and no screenshots exist.

## 7. Known limitations

- Not compiled, not device-tested here. First Mac step:
  `./gradlew testDebugUnitTest`, then a device build.
- Dark-Today is unproven visually: night-token reads are
  correct by construction, but contrast of the habitat card,
  pedestal wash, field-node labels, and QuarterSky art on the
  dark canvas needs the phone checks below (notably the
  habitat/pedestal light art in the Day theme setting).
- The mood-reactive ambient wash is absent on Home (see §5.1);
  a follow-up slice may add a `dark` param to
  AmbientBackground.kt (and optionally MascotHabitat.kt /
  LifeQuestIllustrations.kt) to restore it.
- % fit holds through 1.3× font scale (see §3 arithmetic);
  beyond that the single-line % may clip against the ring.
- Pre-existing gaps carried forward unchanged: streak
  maintenance (streak displays read 0), React worker never
  enqueued, Forge auto-subtasks, Phase 4 R1/R2, stored pre-V38
  buff labels verbatim, combat-text plumbing with no producer.
- `progress` (today completion share) is still computed on
  Home for the mascot arc / static frame; the glance ring that
  also displayed it is gone.

## 8. Proof spots (check in this order)

1. Dark Today in BOTH theme settings: toggle Day → Today is
   dark throughout (canvas, cards, text, rows, Coach, hero);
   toggle Night → Today is still dark and identical in
   structure; every other screen still follows the toggle.
2. No glance blocks anywhere on Today: no "Today at a
   glance", no ring/tiles/week strip, no "XP over the last
   7 days" chart or empty state. QuestBoard/Progress charts
   still present on their own screens.
3. Dock + whole at 3 widths (320/360/412dp) + press/pop:
   centre circle never clipped, headroom visible, pill glides,
   no label overlap.
4. Quarter hero placement: directly after HUD + Next-up,
   before the mascot; % at 52.sp inside the 200.dp ring with
   clearance at 320.dp; segment taps filter Today's list and
   "Show all" clears; nothing overlaps at any row.
5. Final-hour + final-15-min alarm: red %, red border/glow,
   warning icon, "Act fast" line; in the final 15 minutes the
   pulse visibly quickens and the wording becomes
   "Final minutes". Reduced motion: static red + warning icon,
   countdown still ticks, no pulse.
6. Verdict + count for 0/1/2+ completions incl. Delta after
   midnight: 0 done + open quest → "In progress"; 1–2 done →
   "Productive quarter" with the honest count (including 0);
   0 done + nothing open + final hour → quiet-ending wording.
7. LI link navigates: "See Life Intelligence" opens the
   Life Intelligence hub; hub itself unchanged.
8. Today's list/filter still work: quarter segments filter,
   swipe rows open quests, empty states read correctly,
   suggestion/Forge/Coach/goals/next-treat all present.
9. Data survives: replace the folder and rebuild — do NOT
   uninstall (player/quests/ledger data must persist).
