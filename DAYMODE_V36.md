# LifeQuest V36 — Day Mode Conversion (36.0.0-v36, versionCode 360, DB v13)

**Status: WRITTEN, NOT BUILT OR TESTED HERE.** No Android SDK / Java exists on
the writing machine, so nothing in this version has been compiled or run on a
phone. The Mac build + phone checks in §9 are still required. Do not call this
version finished until they pass.

**Base:** a copy of `LifeQuestV35` in its FIXED-5 state
(`LifeQuest-Android-V35-FIXED-5.zip`, 276 entries), copied before any edit.
Work was done ONLY in `LifeQuestV36`. `LifeQuestV35` and `LifeQuestV34` were
verified byte-identical to their delivered zips after the work (§8).
**Version:** 36.0.0-v36 / versionCode 360 (version × 10 rule).
**Database:** v13, unchanged. All 12 migration objects (1→13) untouched, no
schema change, no migration added. No new permission, no INTERNET, no new
dependency, no new route, no logic change (no formulas, prices, rewards,
streak/buff/penalty, quest lifecycle, notification scheduling, worker, or
navigation behaviour change). Every engine, database, notification, and prefs
file is byte-identical to V35 except the two UI-adjacent files named in §3
(`AnatomyState.kt` colours, `Theme.kt` tokens) — see the diff list in §8.

**Authority:** the user explicitly confirmed "convert everything to Day Mode"
(2026-10-29 09:28 IST) after being told this replaces the settled
dark/holographic identity. That override covers the DIRECTION only. The
binding factual corrections in §2 still hold and were baked in.

**How it was built:** five slices (A foundation, B Today/Home, C Store +
Purchases, D all other screens, E animation alignment + verification), each
with a narrow file allowlist, coordinated in one pass. The coordinator wiring
pass (§6) closed the slices' follow-ups. No zip was created by the
coordinator; the parent zips and delivers.

---

## 1. Palette (exact, from the approved brief)

| Token | Value |
|---|---|
| Canvas / Background | `#FAF8F5` |
| SurfacePrimary (`Surface`) | `#FFFFFF` |
| SurfaceSecondary (`SurfaceRaised`) | `#F3EFEA` |
| SurfaceGlass | `#E6FFFFFF` |
| BorderSubtle (1.dp hairlines) | `#E8E2D9` |
| Shadow spot / ambient | `#1418181B` / `#0A18181B`, elevation 4–8.dp |
| TextInkPrimary | `#18181B` |
| TextSlateSecondary | `#52525B` |
| TextMuted | `#A1A1AA` |

Semantic blocks (fill / accent / lip): Quest `#EEF2FF` / `#4F46E5` /
`#C7D2FE`; Shop `#FFFBEB`, gradient `#FEF3C7→#FDE68A`, accent `#D97706`,
lip `#FCD34D`; Library `#FFF1F2`, gradient `#FFE4E6→#FECDD3`, accent
`#E11D48`, lip `#FDA4AF`; Success `#ECFDF5` / `#059669` / `#A7F3D0`;
Warning `#FEF2F2` / `#DC2626` / `#FECACA`.

Quarter palettes: Dawn `#FFF7ED→#FFEDD5` / `#EA580C` / glow `#FDBA74`;
Zenith `#FEFCE8→#FEF08A` / `#CA8A04` / glow `#FACC15`; Dusk
`#FAF5FF→#E9D5FF` / `#9333EA` / glow `#C084FC`; Night `#EFF6FF→#DBEAFE` /
`#2563EB` / glow `#93C5FD`. **Night stays LIGHT pastel blue.** The app is
forced-light at all hours; there is no auto-dark.

Token decisions for the old violet/neon/gold ramp (deepened, hues
recognisable, text-safe on white): PrimaryViolet `#5B21B6`, SoftViolet
`#7C3AED`, NeonPeriwinkle `#4F46E5`, NeonPeriwinkleLight `#6366F1` (glows
only), NeonPeriwinkleBright `#4338CA`, ElectricViolet `#6D28D9`,
NeonViolet `#7C3AED`, CyberCyan `#0891B2`, Pink `#DB2777` (art only),
Gold/CoinGold `#B45309`, SolarGold `#FACC15` (decorative only),
DangerFill `#B3261E` (kept). Field colours: Academic `#2563EB`,
Discipline `#7C3AED`, Fitness `#059669`, Creativity `#DB2777`, Financial
`#B45309`, Career `#EA580C`, Social `#0891B2`, Personal Growth `#4D7C0F`,
Other `#6B7280`. Rarity: Common `#6B7280`, Uncommon `#2563EB`, Rare
`#7C3AED`, Epic `#EA580C`, Legendary `#B45309`. AnatomyState: Healthy
`#7C3AED`, Caution `#D97706`, At risk `#EA580C`, Lost `#DC2626`, Paused
`#0891B2`.

## 2. Binding corrections honoured (facts that survived the override)

- **COINS are spent, never XP.** XP is permanent progression (spec-verified).
  The Shop/Library subtitles say "Spend your coins" / "Your claimed treats".
  No "Spend your XP" copy exists anywhere (grep-verified).
- **My Fun Library = the existing Purchases screen of REAL treats.** No
  "Unwind & play" copy, no controller/game framing, no game iconography.
  Gift/treat icon language kept.
- **No ViewModels exist.** Screens take `db + nav` directly. The quarter
  percentage binds to the existing `ChronoQuarters` logic (FIXED-5) — refined,
  not rebuilt. It is still time-based: `quarterProgressFraction` over the
  real quarter windows (Dawn/Zenith 6h, Dusk 4h, Night 8h), never an assumed 6h.
- **FIXED-5 items were refined, never duplicated or rebuilt:** (a) Lost &
  Recovery still absent from Today (verified: zero Lost blocks in
  `HomeScreen.kt`; only `pendingToday`/`deadToday` feeding AnatomyState, the
  health pill, and the mascot line); (b) Quarter Block below the mascot with
  the "% through" pill, time-based paradigm + minute tick kept; (c) the
  existing `HomeQuickAccessRow` restyled in place, routes + `bounceClick`
  kept; (d) the Daily Activity Reminders toggle restyled only — one row,
  one key (`notif_daily`, default true, `NotificationPrefs.dailyEnabled`),
  full cancel/reschedule wiring intact. No quarter-transition notifications
  were invented; the toggle's subtitle stays truthful.
- **Mascot PNGs never tinted.** The black mascot (cyan eyes) is integrated
  only via the sunlit radial aura / elevated white pedestal BEHIND the
  figure (`MascotAuraPedestal`, habitat skybox). No `ColorFilter` tint is
  used on a mascot anywhere (grep-verified; the one `ColorFilter` mention is
  a comment stating exactly that).
- **Intro video path never restructured.** MainActivity gate,
  `HolographicMascot`, TextureView/MediaPlayer untouched except system-bar /
  light framing. `mascot_intro.mp4` is byte-identical to V35.
- **No SharedTransitionLayout / shared-element morphing** onto sheets or
  across the NavHost. Existing MainActivity transitions kept (see deviation
  D1). No `AnimatedVisibility` directly inside a `ModalBottomSheet` lambda
  (the receiver-free `SheetEntrance` pattern is used).
- **No animation rewrite.** Existing helpers were aligned/extended only:
  `bounceClick`, `staggeredEntrance`, `HoloMotion`, `RollingOdometer`,
  celebration bursts, Cleared overlay. No `animateItem` anywhere (one
  comment only, stating it is deliberately not added). No new helper
  duplicating an existing one.

## 3. File-by-file plan (§7 requirement) — what changed, slice by slice

Diff vs the FIXED-5 zip: **42 files differ, 0 files added, 0 files deleted**
(before this note was written; this note is the only new file). The counts
below are `diff` changed lines (`<` + `>`) after the wiring pass, so they
include wiring edits in the same files.

### Slice A — Theme / tokens / system (9 files)

- `app/build.gradle.kts` (4) — version only: 360 / 36.0.0-v36.
- `app/src/main/java/com/lifequest/app/core/ui/Theme.kt` (221) —
  `darkColorScheme` → `lightColorScheme`; every `LQColors` token revalued to
  §1; new semantic + quarter tokens added with existing naming; token
  names, types, and function signatures identical; `contrastOn` /
  `darkenFill` / lip / shadow helpers audited for daylight correctness.
  `rarityColor` / `categoryColor` also revalued (they are read as icon-tint
  values). `DeepBlue` revalued to `#FAF8F5` (legacy do-not-use name).
- `app/src/main/java/com/lifequest/app/core/ui/AnatomyState.kt` (20) —
  the five state colours revalued to §1; classification, fills, copy, and
  the today-only rule untouched.
- `app/src/main/java/com/lifequest/app/core/ui/Components.kt` (97) —
  token revaluation fallout + wiring additions (§6): `LQPricePill` golden
  fill, `UniformRowBlock` / `UniformStatTile` defaulted `fill` parameter,
  `AnimatedCounterText` default colour. No component deleted, no signature
  broken (new parameters are defaulted).
- `app/src/main/java/com/lifequest/app/core/ui/GlassBentoCard.kt` (6) —
  glass surfaces to daylight values.
- `app/src/main/java/com/lifequest/app/core/ui/HolographicMascot.kt` (12) —
  daylight framing only; video stage, mascot art, and playback untouched.
  The only near-black values left are the mascot silhouette / laptop-lid
  scene art (`0xFF04050C`, `0xFF0A0C1C`) and the video-stage scrim —
  allowlisted, verified read-only by Slice E.
- `app/src/main/java/com/lifequest/app/core/ui/Icons.kt` (82) — icon
  tints revalued to daylight tokens.
- `app/src/main/java/com/lifequest/app/MainActivity.kt` (12) — light
  status + navigation bars (`#FAF8F5`, light icons via
  `WindowInsetsControllerCompat`); intro gate, splash, transitions, and
  NavHost untouched. One daylight correctness fix: the seed-error screen
  title `Color.White` → `TextPrimary` (it would have been invisible).
- `app/src/main/res/values/themes.xml` (7) — parent was ALREADY
  `android:Theme.Material.Light.NoActionBar` (kept); splash background +
  icon background `#000000` → `#FAF8F5`.

### Slice B — Today / Home (5 files)

- `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` (259) —
  header restyled (ink greeting, date-pill border, **Settings gear
  IconButton added beside the profile bubble → existing "settings" route,
  48.dp**; HUD numbers still appear exactly once); mascot daylight framing
  (aura/pedestal, PNGs never tinted); Quarter Block extended (see §4);
  Shop/Library row restyled in place (gradients + 1.5.dp lip borders + 4.dp
  lip via `drawBehind`; subtitles "Spend your coins" / "Your claimed
  treats"; routes + `bounceClick` unchanged; 3.dp push-down wired by Slice
  E); Today's Quest header "Today's Quests" + ONE badge
  `"$settledToday/${todaysAll.size} Done"` (existing counts, no second
  badge); quest rows as white 18.dp cards, 1.dp BorderSubtle, 12.dp
  padding, swipe-to-open / tilt / hairline / stagger / navigation
  unchanged; HUD tiles wired to white `Surface` in the wiring pass (§6).
  Spacing kept at the FIXED-5 standard (12.dp sections, 16.dp margins).
- `app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt`
  (294) — Quarter Block §3.2: top row title + time-window subtitle +
  "% through" pill; 10.dp progress bar + `QuarterProgressShimmer`
  (gradient built once, only translationX animates, static under reduced
  motion); bottom tabs 56.dp, stacked icon→label→% vertically (measured:
  5 tabs at 360dp leave ~46.dp each; a one-line layout would clip);
  time-passed quarters = checkmark (derived from local hour vs window-end
  hours, incl. the overnight Night window), upcoming = sand, All neutral;
  all 5 filter tabs kept, filter behaviour exactly preserved; minute tick,
  collapse, rollover note, and haptic preserved.
- `app/src/main/java/com/lifequest/app/core/ui/AmbientBackground.kt` (20) —
  mood washes token-only.
- `app/src/main/java/com/lifequest/app/core/ui/MascotHabitat.kt` (25) —
  habitat skybox quarter-fill pastels (Night = light pastel blue, deep-blue
  sparkles kept as scene art); PNGs never tinted.
- `app/src/main/java/com/lifequest/app/core/ui/LifeQuestIllustrations.kt`
  (98) — quarter skies, `DocEmblem` fill alphas raised slightly for
  readability, pedestal daylight aura; stale quarter-accent comment
  corrected in the wiring pass (§6).

### Slice C — Store + Purchases (3 files)

- `app/src/main/java/com/lifequest/app/feature/store/StoreScreen.kt` (31) —
  white-on-light titles fixed; `TactileCard` faces → white Surface;
  switcher/album/WalletStat hairlines added; sheets → white Surface;
  `SheetEntrance` untouched; celebration / odometer / burst / shake flows
  untouched. **Grid decision: the 2-column grid ALREADY existed**
  (`chunked(2)` + `UniformGridRow` + `StoreTileCore` on all five shelves) —
  no `LazyVerticalGrid` was built (would require re-keying / stagger
  re-proof with zero benefit; `StoreTileCore` behaviourally untouched).
  Price pills already `CoinGold #B45309`; the pill fill became golden in
  the wiring pass (§6).
- `app/src/main/java/com/lifequest/app/feature/store/PurchasesScreen.kt`
  (16) — daylight cards + category chips, existing selection behaviour.
- `app/src/main/java/com/lifequest/app/feature/store/RewardDetail.kt` (18) —
  daylight sheet; entrance pattern untouched.

### Slice D — All other screens (23 of 28 owned files edited)

Edited: `CharacterSheetScreen.kt` (5), `QuestClearedScreen.kt` (4),
`FieldDetailScreen.kt` (2), `ForgeScreen.kt` (3), `GoalsScreen.kt` (2),
`CheckInSheet.kt` (7), `GoalPlannerSection.kt` (13),
`HubBentoTile.kt` (2), `LifeIntelligenceHubScreen.kt` (35),
`LifePulseOrb.kt` (32), `QuarterHourglassArc.kt` (18),
`WeeklyReviewSection.kt` (21), `ChallengesScreen.kt` (2),
`LostScreen.kt` (41, incl. Slice E stagger), `OnboardingScreen.kt` (13),
`ProfileScreen.kt` (2), `SettingsScreen.kt` (32, incl. wiring version
text), `ProgressScreen.kt` (35, incl. Slice E stagger),
`CreateQuestScreen.kt` (26), `FocusStarterSheet.kt` (9),
`QuarterBreakdownChart.kt` (17), `QuestDetailScreen.kt` (5),
`ReflectionScreen.kt` (5). Conversion via tokens + targeted restyles
(rings/bars/charts to sunlit variants, same data/values); dialogs +
bottom sheets + nav bar to `#FFFFFF` + `#E8E2D9` top border + floating
pill active indicator + icon scale spring (existing dock behaviour
extended, dock not rebuilt); Settings grouped white cards on `#FAF8F5`
with the existing toggle row restyled only. Zero hex literals / zero
`Color.Black` left in owned files; remaining `Color.White` (10 sites) all
on fills. LostScreen defeat vignette kept with alphas roughly halved
(0.18–0.38 → 0.08–0.16). Settings: sections gained 1.dp BorderSubtle
borders; new `daylightSwitchColors()` applied to all 5 Switch sites.

Verified no-change-needed (byte-identical to V35): `CameraScreen.kt`,
`CoachSheet.kt`, `FocusRoomScreen.kt`, `TrophiesScreen.kt`,
`QuestBoardScreen.kt` — already tokenised. (QuestBoard's stagger /
shimmer gating was verified by Slice E; its file needed no daylight edit.)

### Slice E — Animation alignment + verification (4 files touched)

- `app/src/main/java/com/lifequest/app/core/ui/Celebrations.kt` (45) —
  `GhostXpBar` track `White 0.10` → `BorderSubtle`; `bounceClick` gained
  optional `pressOffset: Dp = 0.dp` (same `isPressed` state, same
  `FastBouncySpring`, `translationY` in the existing `graphicsLayer`;
  default 0 ⇒ all existing call sites behaviour-identical);
  `FocusBattleRing` track/text daylight fix; `LevelUpTakeover` text
  white-on-dim fix; `ShimmerRow` skeleton/sweep daylight fix. No new
  helper, no new tick, no behaviour change.
- `HomeScreen.kt` — `HomeQuickAccessButton` now passes
  `pressOffset = 3.dp` (the deferred Slice B item, wired).
- `ProgressScreen.kt` — `staggeredEntrance` (existing helper, default
  35 ms) added to 4 top-level blocks (indices 0–3); headline/TextButton
  left static, matching other screens.
- `LostScreen.kt` — stagger added to 13 sites (indices 0–10 in visual
  order); section headers and footer static; whole-column shake, vignette,
  and comeback pulse untouched.
- Verify-only, zero edits: `Motion.kt`, `TouchTilt.kt`,
  `FloatingCombatText.kt`, all six quarter-accent function bodies
  (already aligned — 24 token references counted), counters, mascot
  timing, and NavHost transitions.

## 4. Quarter Block (§3.2) — as built

Top row: title + time-window subtitle + "% through" pill (time-based
`quarterProgressFraction`, minute tick). 10.dp progress bar with shimmer.
Bottom: 5 filter tabs (All + 4 quarters, filter behaviour preserved). The
4 quarter segments carry the new styling: active = §1 quarter gradient +
icon + % sub-label; time-passed = checkmark; upcoming = sand; All stays
neutral. Tabs are stacked vertically (icon→label→%) at 56.dp because 5
tabs at 360dp leave ~46.dp each. The "through" wording lives on the top
pill; a tab's second line is the bare percent. Quarter % on Home
(`HomeScreen.kt:1469`) uses the same time-based fraction.

## 5. Before / after inventory (zero-deletion proof)

| Item | Before (V35 FIXED-5) | After (V36) |
|---|---|---|
| Kotlin files, `app/src/main/java` | 74 | 74 |
| Kotlin files, all of `app/src` | 95 | 95 |
| Files differing vs FIXED-5 zip | — | 42, all modifications; 0 added, 0 deleted |
| `composable()` destinations | 23 | 23 (same set: onboarding, home, quests, field/{fieldName}, create, quest/{questId}, camera/{questId}/{kind}, cleared/{questId}, lost, challenges, store, purchases, progress, goals, profile, settings, intelligence, forge, focus, focus/{questId}, character, reflection, trophies) |
| Onboarding steps | 7 | 7 |
| Reward catalogue entries | 129 | 129 (`rewards_catalog.json` byte-identical) |
| Challenge catalogue entries | 50 | 50 (byte-identical) |
| Room DB version / migrations | v13 / 12 objects (1→13) | v13 / 12 objects, untouched |
| Mascot PNGs + intro video | present | byte-identical (no res file differs) |
| Formulas / engines / workers / notifications / prefs | — | byte-identical, except `AnatomyState.kt` colours + `Theme.kt` tokens |
| Store shelves / tiles / detail-first buying | — | unchanged (grid already 2-column) |
| Settings toggles / prefs keys | — | unchanged (single `notif_daily` key) |
| Permissions | offline only | offline only (manifest: INTERNET appears only in the "No INTERNET" comment) |

No screen, section, dialog, route, onboarding step, doc paragraph, store
item, history metric, or setting was removed. The Lost route/data is
untouched (only its Today entry was removed in FIXED-5, and stays removed).

## 6. Coordinator wiring pass (after Slice E)

1. **Settings "About" version text** — `SettingsScreen.kt:595`:
   `34.0.0-v34` → `36.0.0-v36` (the only stale version string in the tree).
2. **AnatomyStateTest expected colours** (test-only) —
   `AnatomyStateTest.kt`: HEALTHY `0xFF3DDC97` → `0xFF7C3AED`, CAUTION
   `0xFFFFC94D` → `0xFFD97706`, AT_RISK `0xFFFF8A5C` → `0xFFEA580C`, LOST
   `0xFFFF4D5E` → `0xFFDC2626`, PAUSED `0xFF4CC9FF` → `0xFF0891B2`,
   matching `AnatomyState.kt` exactly; KDoc notes the V36 values. Without
   this the test would fail on V36.
3. **`LQPricePill` golden fill** — `Components.kt`: fill
   `SurfaceOverlay` (white, invisible on white tiles) →
   `ShopGradientStart #FEF3C7`, keeping `Gold #B45309` text. One line +
   KDoc. All 4 call sites are Store price pills.
4. **Shared-component fill parameters (decision: ADD, defaulted)** —
   `UniformRowBlock` and `UniformStatTile` gained `fill: Color =
   LQColors.SurfaceRaised`, used as their background. Default preserves
   every existing call site. The Home HUD's 3 tiles pass
   `fill = LQColors.Surface` (white), closing Slice B deviation 2. The
   local `CompactQuestRow` is RETAINED: it carries swipe/tilt/hairline +
   the V27 quick-rollover action, which `UniformRowBlock` has no slots
   for; its stale comment was corrected to say so.
5. **TactileCard border (decision: DECLINED, documented)** — no border
   parameter was added. The lip strip drawn behind the face IS the edge;
   a literal BorderSubtle hairline would frame the lip and fight the
   glow/shimmer draw order (Slice C's finding, accepted). Grid cells keep
   the lip edge.
6. **Stale quarter-accent comment** — `LifeQuestIllustrations.kt:58–70`
   rewritten: all six accent copies return the daylight tokens (Slice E
   grep evidence); the old claim that two copies "still hold the V35
   bright values" was false and is removed.
7. **`AnimatedCounterText` default** (dead code, zero call sites) —
   default colour `Color.White` → `LQColors.TextPrimary`, so a future
   colourless call is not invisible on light. `AnimatedOdometerText`
   (2 call sites, both passing explicit colours) left untouched.

## 7. Deviations forced, with reasons

- **D1 — Nav transitions kept at 320 ms**, not the brief's 300 ms.
  `MainActivity.kt:437–468` uses the `HoloMotion.SPATIAL_MS` 320 ms spring
  band. Changing it to 300 ms would require editing `Motion.kt` outside
  the Slice A allowlist or duplicating transition specs; the band already
  matches the brief's shape. Documented, not changed.
- **D2 — themes.xml parent already light.** No parent change was needed;
  only the splash colours moved to `#FAF8F5`.
- **D3 — Quarter tabs stacked vertically** (56.dp, icon→label→%), not
  one-line. Measured: 5 tabs at 360dp leave ~46.dp each; one-line would
  clip. "Through" wording lives on the top pill only.
- **D4 — Store grid not rebuilt.** The 2-column Bento grid already
  existed; see §3 Slice C.
- **D5 — Sheet scrim left at the Material3 default.** No custom scrim
  system was built; restyling the sheet surfaces was sufficient.
- **D6 — Stagger default is 35 ms** (`HoloMotion.STAGGER_MS`), not a
  45 ms-class delay. The existing helper's default was used everywhere;
  no new delay was invented.
- **D7 — `DocEmblem` fill alphas raised slightly** for readability on
  light (Slice B). Decorative only.
- **D8 — `LQPricePill` fill is `ShopGradientStart #FEF3C7`**, not
  `ShopFill #FFFBEB` (coordinator choice in §6.3): the paler fill read
  as white on white tiles; the gradient-start gold reads as a price tag.
- **D9 — HUD fill change via a new defaulted parameter**, not a fork.
  See §6.4. `CompactQuestRow` retained for swipe/tilt/rollover reasons.
- **D10 — `CascadeEntrance` left as dead code.** Zero call sites; not
  reduced-motion gated. Wiring or deleting it was out of scope; flagged
  in §10. Do not wire it without adding gating.
- **D11 — Residual white-on-light values, reviewed and left:**
  `GhostXpBar` ghost-gain segment `White 0.30` over the track and
  crest/bubbles white over the violet fill (on-fill, fine);
  `AnimatedOdometerText` white default (both call sites pass explicit
  colours); `Color.Black` only as overlay dims (level-up takeover 0.88,
  video scrim 0.45) and on-fill text (Gold buttons, charge text).
- **D12 — Home spacing kept at the FIXED-5 standard** (12.dp sections,
  16.dp margins), not a uniform 14.dp. One standard for Home, stated here.
- **D13 — Migration count wording.** The brief's "13 migrations" counts
  versions; precisely **12** `Migration` objects (1→2 … 12→13) exist, all
  present and in order in `addMigrations`. Nothing is missing.

## 8. Verification (coordinator, static — no build exists here)

- **Scanner:** `python3 tools/v32_scanner.py app/src` →
  `SUMMARY files=95 unbalanced_files=0 total ()=0 {}=0 []=0` (re-run
  after the wiring edits).
- **Diff vs FIXED-5 zip:** `diff -rq` over the full extracted zip vs
  `LifeQuestV36` → exactly the 42 files in §3; zero `Only in` lines (no
  additions, no deletions) before this note. After this note is written,
  the only addition is this note itself.
- **V35 / V34 untouched:** `diff -rq` of the extracted FIXED-5 zip vs
  `~/workspace/lifequest/LifeQuestV35` → no differences; of the
  extracted FIXED-26 zip vs `~/workspace/lifequest/LifeQuestV34` → no
  differences.
- **Dark remnants:** no `#070913` / `#000000` / `#121629` values except
  one history comment in `Theme.kt:20` and the mascot-art hexes in
  `HolographicMascot.kt` (`0xFF04050C` ×2, `0xFF0A0C1C` ×2). `Color.Black`
  only at the allowlisted sites in D11.
- **Versions / DB / routes:** `versionCode = 360`,
  `versionName = "36.0.0-v36"`; DB `version = 13`; 12 migrations in
  order; 23 `composable()` destinations (same count as V35).
- **Lost absent from Home:** zero Lost blocks in `HomeScreen.kt` (only
  comments and `pendingToday`/`deadToday` feeds).
- **Toggle single-keyed:** one `NotifToggleRow` ("Daily activity
  reminders", `SettingsScreen.kt:740`), one key `notif_daily`, default
  true; all scheduler/worker reads go through `NotificationPrefs.
  dailyEnabled` (`Reminders.kt:681/689/760`).
- **Quarter % time-based:** `ChronoQuarters.quarterProgressFraction`
  used at `ChronoQuarterBanner.kt:119` and `HomeScreen.kt:1469`.
- **BOM 2024.09.00 rules:** zero `label=` on enter/exit factories; zero
  `sizeTransform`; `LinearProgressIndicator` Float form at both sites;
  `animateColorAsState` imported from `androidx.compose.animation` (and
  `animateDpAsState` from `.core`) in all 4 using files; `clipRect` /
  `clipPath` / `drawBehind` / `positionInWindow` each imported in every
  using file; `matchParentSize` / `awaitPointerEventScope` never imported
  (scope members); `SwipeToDismissBox` opt-in present (`HomeScreen.kt:1441`,
  `Components.kt:1933`); no fully-qualified extension calls (the
  `clickableNoRipple` hits are its own declaration + unqualified calls,
  and `Modifier.clickable` hits are ordinary member-style calls);
  `cameraDistance = 12f` at all 6 sites; zero `getStateFlow`;
  `painterResource` loads raster PNGs only (`mascot_home/red/yellow.png`);
  no `AnimatedVisibility` directly inside a `ModalBottomSheet` lambda
  (`SheetEntrance` wrapper); no `Brush`+`Color` mixed in one conditional
  `background()`; no `TODO` added (only the pre-existing prose mention
  "V2 TODO is resolved" in `Engines.kt:167`); no `INTERNET` permission
  (comment only); no `animateItem` (comment only).
- **Reduced motion (spot-verified by Slice E):** `staggeredEntrance`
  snaps/static when reduced; `staggerInModifier` gated at
  `QuestBoardScreen.kt:650`; banner shimmer frozen under reduced motion;
  mascot blink/gaze/float frozen; Lost vignette/pulse frozen; Store glow
  steady; ambient mesh frozen; `DocEmblem` rotation 0; critical vignette
  static; Home anatomy stage replaced by `StaticAnatomyFrame`.
- **Quarter accents aligned:** all 6 copies return the quarter tokens;
  24 token references counted across the 6 bodies (Slice E grep). The
  Slices B/D conflict is resolved: both claims were stale; the values
  agree.
- **No logic/DB/permission/route changes** by any slice or by wiring;
  no new helper, dependency, or tick. `bounceClick` adds one
  constant-valued `animateFloatAsState` per call site (0 when offset is 0).

## 9. NOT built (with reasons — never silently substituted)

- **SharedTransitionLayout / shared-element morphing** — forbidden by
  the brief's own corrections (separate-window sheet, high-risk nav
  transitions). Existing transitions kept (D1).
- **Animation rewrite / new animation engine** — existing helpers
  aligned/extended only, per the corrections. No new helper duplicating
  an existing one.
- **Quest-checkbox micro-celebration** — NOT BUILT, with evidence: no
  checkbox-tap celebration exists anywhere. The only "checkbox" UI is
  the subtask glyph flip in `QuestDetailScreen.kt:320–340` (Room write,
  colour change only). Completion runs camera evidence →
  `completeQuest` → Cleared celebration overlay, and was never bypassed.
  Building one would have been a new feature, not an alignment.
- **`LazyVerticalGrid` store grid** — the 2-column grid already existed
  (§3 Slice C).
- **TactileCard border parameter** — declined, §6.5.
- **Custom sheet scrim** — left at default (D5).
- **Intro video reframing / `SharedTransitionLayout` / `animateItem` /
  RollingOdometer–CoinBurst rewires** — deliberately not built (fragile
  video path; double-animation; existing paths already correct).
- **Forge auto-subtasks** — pre-existing refusal from Phase 4; needs the
  user's word. `ForgeScreen.kt` daylight edits only; no auto-subtask
  logic was attempted.
- **Streak maintenance** — pre-existing gap, needs a product decision
  (what counts as a streak day). Nothing increments `streakDays` or sets
  `lastActiveDay` on completion; streak displays read 0 and the V35
  shield hook cannot fire until the rule is stated. Not invented here.
- **Quarter-transition notifications** — do not exist and were not
  invented; the reckoning stays an in-app overlay.
- **ViewModels, new routes, new dependencies, new permissions, DB
  changes** — none, per hard constraints.
- **CascadeEntrance wiring/deletion** — left as dead code (D10).

## 10. Open items needing the Mac build / phone

1. **Compile + tests unrun here** (no SDK/Java): the first build must
   confirm the `bounceClick` signature change (trailing-lambda +
   named-arg sites), the defaulted `fill` parameters, the 13 Lost + 4
   Progress stagger insertions, the `LQPricePill` fill change, and the
   `AnatomyStateTest` colour updates. `padding()` overloads and any
   cascade errors can only be proven by the compiler — count root
   causes, not error lines. Run `./gradlew testDebugUnitTest` for the
   JVM suites (incl. `AnatomyStateTest`, which MUST now pass with the
   new values) and capture the Room schema JSONs so the migration test
   can finally run (still blocked, pre-existing).
2. **Decisions for the parent / owning slices (not made here):** whether
   `CascadeEntrance` should be deleted or gated; whether the
   `AnimatedOdometerText` white default needs changing (both call sites
   pass explicit colours, so this is cosmetic dead-default hygiene only).
3. **Pre-existing gaps carried forward unchanged:** React notification
   worker never enqueued (V33 known issue — do NOT enqueue without the
   product decision); Health apps declaration / product confirmations /
   Play Console history / privacy policy hosting / QA matrix on real
   hardware (see V33 notes); backup/export file (backlog); Phase 4
   stability items R1/R2 (folded into the refused Phase 4 attempt).

## 11. Proof spots (check in this order on the phone)

1. **Today, first launch:** warm paper canvas `#FAF8F5`, white cards,
   ink text everywhere — no dark surface, no white-on-light text. Header
   greeting + date pill + Settings gear beside the profile bubble (gear
   opens Settings).
2. **HUD row:** three WHITE tiles (Level / Coins / Streak) with hairline
   borders; `GhostXpBar` track visible under them (thin hairline, violet
   fill). No number appears twice.
3. **Mascot:** black figure with cyan eyes UNCHANGED, sitting on a
   sunlit aura/pedestal; quarter sky behind it is a light pastel (Night
   = light blue, never dark). Tap-to-cycle mascot line still works.
4. **Quarter Block (below mascot):** title + window subtitle + "% through"
   pill; 10.dp bar with a slow shimmer; 5 tabs (All + 4 quarters);
   active tab gradient + %; passed quarters show a checkmark; tapping a
   tab filters today's list exactly as before.
5. **Shop / Library row:** two cards — gold gradient "Spend your coins"
   (→ Store) and pink gradient "Your claimed treats" (→ Purchases);
   press sinks 3.dp with no layout jump.
6. **Today's Quest header:** "Today's Quests" + ONE `N/M Done` badge.
   Quest rows are white 18.dp cards; swipe-to-open, tilt, and the
   rollover pill still work; opening a row still lands on quest detail.
7. **Store:** 2-column grid, golden price pills readable on white
   tiles, detail-first buying unchanged, purchase celebration on the
   existing path. Purchases: daylight cards, category chips select as
   before, real treats only.
8. **Lost screen:** defeat vignette present but much lighter; blocks
   cascade in once; no re-run on refresh. Progress: recap tiles,
   weekly-review card, hub button, and More card cascade in once.
9. **Settings:** grouped white cards; About reads "LifeQuest 36.0.0-v36";
   Daily Activity Reminders toggle present ONCE, ON by default, and
   turning it OFF still cancels the daily reminders (existing wiring).
10. **Cleared + level-up:** Cleared breakdown unchanged (stored values
    only); level-up takeover text readable on the dim. Focus Room timer
    digits readable on the light card.
11. **Reduced motion ON:** banner shimmer static, mascot still, stagger
    instant, no entrance replay after a camera round-trip.
12. **Data safety:** replace the folder and rebuild — do NOT uninstall.
    Player data, quests, purchases, and streak/shield fields survive
    (DB v13, no migration). Verify the version in Settings About after
    install; if it still reads 34/35, the new build did not install.
