# LifeQuest V37 — Updates Round (37.0.0-v37, versionCode 370, DB v13)

**Status: WRITTEN, NOT BUILT OR TESTED HERE.** No Android SDK / Java exists on
the writing machine, so nothing in this version has been compiled or run on a
phone. The Mac build + phone checks in §8 are still required. Do not call this
version finished until they pass.

**Base:** a copy of `LifeQuestV36` in its delivered V36 state
(`LifeQuest-Android-V36.zip`, 277 entries), copied before any edit. Work was
done ONLY in `LifeQuestV37`. `LifeQuestV36`, `LifeQuestV35`, and
`LifeQuestV34` were verified byte-identical to their delivered zips after
the work (§7).
**Version:** 37.0.0-v37 / versionCode 370 (version × 10 rule).
**Database:** v13, unchanged. All 12 migration objects (1→13) untouched, no
schema change, no migration added. No new permission, no INTERNET, no new
dependency (the pager API comes from the existing `foundation` BOM
dependency, already used by StoreScreen), no new user-facing route, no logic
change (no formulas, prices, rewards, streak/buff/penalty, quest lifecycle,
notification scheduling, worker, or navigation-behaviour change beyond the
pager mechanism in §2).

**Authority:** the user confirmed the update list with stated defaults
(2026-10-29) and chose "Swipe the 4 pages: Today, Quests, Store, Progress"
on the options widget. Create (+) and Profile stay tap-only. The theme
button lives in Settings only. The quarter % alarm rule is the final hour.
The XP bar keeps its current width.

**How it was built:** four slices (A theme toggle, B swipe pager, C
Today/Home + quarter block + dock, D Quest History + Lost + Store + Settings)
in parallel, each with a narrow file allowlist, plus a coordinator wiring
pass (§5) that closed cross-slice follow-ups. No zip was created by the
coordinator; the parent zips and delivers.

---

## 1. File-by-file plan — what changed

Diff vs the V36 zip: **14 files differ, 2 files added, 0 files deleted**
(before this note; this note is the only further addition).

| File | Change |
|---|---|
| `app/build.gradle.kts` | Version only: 370 / 37.0.0-v37 (coordinator). |
| `MainActivity.kt` | Slice A: theme-mode collection + mode-driven system bars in `onCreate`/`setContent` only. Slice B: hoisted `PagerState`, dock-index mapping, deep-link tab branches, tab↔tab transition guards, 4 tab destinations rendering `TabPagerHost`. Gate, intro, NavHost destinations otherwise untouched. |
| `core/ui/Theme.kt` | Slice A: dual palettes behind unchanged token names + `LifeQuestTheme(mode)`. Wiring: 14 field/rarity tokens added (Day = V36/V37 values, Night = V35 values). |
| `core/ui/ThemePrefs.kt` | NEW (Slice A): `ThemePrefs` — `Mode { LIGHT, DARK }`, `modeFlow`/`setMode`/`getMode`, file `lifequest_theme_prefs`, key `theme_mode`, default LIGHT. |
| `core/ui/TabPagerHost.kt` | NEW (Slice B): `TAB_PAGER_ROUTES`, `tabPagerDockIndex()`, `TabPagerHost` (shared pager, snap-on-entry, swipe→navigate). |
| `core/ui/Components.kt` | Slice C: `AnatomyStage.isStatic`, dock 3D centre tab (`isCenter`), new `LifeIntelligenceHubEntry`. Wiring: `LQPricePill` fill → `ShopGradientEnd`. |
| `core/ui/MascotHabitat.kt` | Slice A: ground-shadow token fix. Slice C: `motionEnabled` flag. |
| `core/ui/LifeQuestIllustrations.kt` | Slice C: `MascotAuraPedestal.motionEnabled` flag. |
| `core/ui/Celebrations.kt` | Slice C: `GhostXpBar.barHeight` (default 9.dp). Wiring: two celebration palettes no longer `remember`d (follow the palette). |
| `core/ui/Icons.kt` | Slice D: rarity/category colours deepened (punchier). Wiring: `fieldColor`/`rarityColor` now read palette tokens. |
| `feature/home/HomeScreen.kt` | Slice C: static mascot flags, 340.dp stage, spacers, `HomeQuickAccessRow` call + composable deleted, 14.dp XP bar, hub entry. |
| `feature/home/ChronoQuarterBanner.kt` | Slice C: bigger fonts, final-hour alarm pill, `QuarterCountdownText` (isolated 1s tick). |
| `feature/progress/ProgressScreen.kt` | Slice C: hub entry only. |
| `feature/questboard/QuestBoardScreen.kt` | Slice D: Challenges section deleted, Lost/Goals compacted, 12.dp spacing. |
| `feature/store/StoreScreen.kt` | Slice D: 3 rarity-aura/tint alpha bumps only. |
| `feature/profile/SettingsScreen.kt` | Slice D: Appearance section, Advanced group, regroup, version text. |

Unchanged by any slice: `LostScreen.kt` and `RewardDetail.kt`
(byte-identical to V36), all engine/database/notification/prefs files
(except new `ThemePrefs.kt`), all catalogue JSONs, all mascot PNGs, the
intro video, `themes.xml`, `AndroidManifest.xml`.

## 2. Slice A — Theme toggle (dark/light)

- `LQColors` keeps all 75 token names/types; each is now a getter over a
  snapshot-state holder with two singleton palettes (`DayPalette` =
  V36 values verbatim, `NightPalette` = V35 values verbatim for the 35
  pre-existing tokens, V36-only tokens reuse V35 hexes — see
  `Theme.kt` header; the only derived values are the two shadow alphas
  over black). `LifeQuestTheme(mode)` applies the palette synchronously
  (singleton-instance write = no-op when unchanged, so no loop) and
  selects the matching M3 scheme. No animation on the switch.
- `ThemePrefs` contract (consumed by Settings exactly as specified).
  `MainActivity.onCreate` reads the mode synchronously before
  `setContent` (no light-bar flash for Dark users); a `SideEffect` in
  `LifeQuestTheme` keeps bars in sync (light bars + dark icons in
  Light; dark bars + light icons in Dark).
- Art audit: 1 fix (habitat ground shadow `TextPrimary` → `ShadowSpot`,
  daylight-identical). Everything else in the 5 audited art files was
  already token-driven. Scene art left: mascot silhouette blacks, video
  scrim/text, glass highlights. Mascot PNGs never tinted.
- **Wiring addition (§5):** field + rarity colours are now palette
  tokens too (14 new tokens), so Dark restores the V35 neon field/rarity
  ramp instead of keeping daylight values. Category colours stay
  theme-independent deepened values (string-matched function — see §6).

## 3. Slice B — Swipe pager (4 pages)

- Pages in dock order: 0 home, 1 quests, 2 store, 3 progress. One
  `PagerState` hoisted in `LifeQuestNav` (before gate returns); each tab
  destination renders the same `TabPagerHost`; entry snap-scrolls with
  `scrollToPage` (never animated, never fights a drag). Swipe navigates
  with the existing dock semantics (`launchSingleTop` + `popUpTo("home")`
  saveState + `restoreState`); collector guards (`.drop(1)` + tab-route
  guard) prevent entry races. Tab↔tab transitions are `None` in all four
  transition lambdas; tab↔child keeps the existing `routeDepth` logic.
- Dock pill follows the pager via `tabPagerDockIndex()` (page 2 = dock
  index 3, because Create sits at dock index 2). `DockBar` navigation
  unchanged; non-tab routes keep `lastTabIndex` behaviour.
- Deep links: exact-match branches for `"quests"`/`"store"`/`"progress"`
  added; `quest/*` verification, `intelligence`, fallback-home, and error
  paths untouched. Back from a tab pops to home and the pager snaps to
  page 0. Seed gate, onboarding, intro video, camera flows, focus link,
  and all 23 destinations preserved (checklist with code evidence in the
  slice report; re-verified by the coordinator's grep suite, §7).
- **Known costs (honest, inherent to the design):** (1) one page
  boundary per continuous drag — the route-change swap disposes the
  pager, so a long swipe lands on the adjacent page instantly instead
  of gliding across two; (2) Home's anatomy-LOST haptic can now fire
  while Home is a composed offscreen neighbour (no data effect);
  (3) swipes starting on a horizontally scrolling strip scroll the
  strip (Store spotlight pager, shelf rows, goal/date strips, heatmap).
  Reduced motion: all programmatic movement snaps; drags stay enabled
  (direct manipulation).

## 4. Slice C — Today/Home, quarter block, dock

- **Static mascot:** `AnatomyStage.isStatic` (Home passes `true`) freezes
  all 8 internal motion sites at resting values (energyT = 0f, health
  fill snaps); `MascotHabitat.motionEnabled = false` freezes float,
  breath, shadow, pet, shockwave, stars, aura rotation; the pedestal
  flag freezes its bob/rings/particles. State colours, ring/tap
  geometry, field/body navigation unchanged. Tap still cycles the
  mascot-line TEXT only. Reduced-motion `StaticAnatomyFrame` untouched.
- **Sizes (before → after):** stageHeight 440.dp → **340.dp**; spacer
  after Next-Up 12.dp → 8.dp; health-pill padding 6.dp → 4.dp; spacer
  after mascot line 12.dp → 8.dp. GhostXpBar: Home 9.dp → **14.dp**,
  same width/span; Cleared stays 9.dp (default). No Store/Library
  GhostXpBar instances exist.
- **Row removal:** `HomeQuickAccessRow` call + spacer deleted; the
  composable + button deleted (zero other call sites, grep-verified);
  `bounceClick`'s `pressOffset` parameter kept. Store/Purchases stay
  reachable via the dock.
- **Quarter Block:** title titleMedium → **titleLarge**; "% through"
  pill labelMedium → **titleMedium**; tab labels 11.sp → **12.sp**;
  tab % 10.sp → **11.sp**. Final-hour alarm: `millisRemaining <=
  3_600_000L` (same rule as the hub arc) → pill switches to
  `PenaltyRed` text + warning icon on `WarningFill` with a gentle
  pulse (reduced motion: static warning styling). Count-up/shimmer/
  minute tick/collapse/tabs/filtering unchanged.
- **Hub countdown:** new private `QuarterCountdownText` — own 1-second
  tick, HH:MM:SS from `ChronoQuarters.currentQuarter(tickMs)
  .millisRemaining`, own line under the progress bar; the existing
  "Next quarter in H:MM" text kept verbatim. Only the digits recompose.
- **Hub entries** (Home + Progress): new `LifeIntelligenceHubEntry` —
  violet gradient, white bold text, 56.dp min height, `bounceClick`
  press, `holographicShimmer` (gated off under reduced motion). Same
  text/destination. `LQSecondaryButton` itself untouched (40+ sites).
- **Dock 3D plus:** centre tab = 56.dp `ElectricViolet` circle, top
  16.dp above the 64.dp bar, 4.dp lip, 8.dp token shadow, 28.dp white
  icon, `bounceClick` press (0.90 + 3.dp sink). Dock total height
  64.dp → **80.dp** (bar stays 64.dp, bottom-aligned, so Scaffold
  reserves the protrusion). Order/icons/routes/pill unchanged.

## 5. Slice D — Quest History, Lost, Store, Settings

- **QuestBoard ("Quest History"):** "Your Challenges" section deleted
  entirely (header, rows, "View all", empty text, its local challenges
  flow — grep-proved section-only; LostScreen loads its own flow).
  "challenges" route stays reachable from Lost (3 sites), Settings,
  Profile. Lost & Recovery card → one compact row (~72dp → ~52dp,
  same totals, → "lost"). Goals → one compact block per goal (~74dp,
  same title/badge/Day/progress, → "goals"); "Manage →" stays.
  Inter-section spacing unified to 12.dp; no dividers/borders existed
  to remove. Timeline, filters, counts, date strip untouched.
- **Lost screen:** verified complete, NO change (comeback card with
  owed-challenge count + START COMEBACK QUEST + "See all challenges →",
  recovery-tools Challenges card with inline completion buttons,
  overview line). `StatusRefresh.completeChallenge` untouched.
- **Store colours:** `rarityColor`/`categoryColor` deepened one step
  (same hues; 31 branches). StoreScreen: rarity aura 0.20/0.07 →
  0.26/0.10, art-header tint 0.38 → 0.45, Spotlight tint 0.42 → 0.50.
  Detail-first buying, press/shake/odometer/burst untouched.
  RewardDetail unchanged (no local colour literals — punch flows via
  `Icons.kt`). Wiring: `LQPricePill` fill `ShopGradientStart` →
  `ShopGradientEnd` (deeper gold, existing token).
- **Settings:** 9 sections → 8 airier cards (padding 16→20dp, outer
  spacing 14→16dp). NEW "Appearance" section at top: single Light/Dark
  switch on the `ThemePrefs` contract + "Currently: Light/Dark" line.
  NEW "Advanced" card (default collapsed) between Notifications and
  Privacy: quiet hours, per-quest reminders, reaction/check-in prefs
  moved verbatim (same keys/schedulers/copy). ReminderWindow picker
  deliberately stayed in Personalization. Daily Activity Reminders
  toggle stays in Notifications (single key `notif_daily`). About
  reads 37.0.0-v37. Zero-removal inventory in the slice report;
  re-verified by grep (every control string present).

## 6. Coordinator wiring pass (after all slices)

1. **Field + rarity palette tokens** (14): added to `LQPalette` (params,
   both instances, getters — verified 89/89/89/89 by count script).
   `fieldColor`/`rarityColor` now return tokens. Day values = V36
   daylight (field) / V37 deepened (rarity); Night values = V35 neon
   (recovered by diff, verbatim). No other hardcoded field/rarity hexes
   exist outside `Icons.kt` (grep-verified). Category colours stay
   theme-independent (string-matched; deepened values read dimmer in
   Dark as small text — device-check item, §8).
2. **Celebration palettes follow the theme:** two `remember {
   listOf(LQColors…) }` palettes in `Celebrations.kt` now build the list
   per composition (cheap), so a switch mid-celebration recolours the
   burst. No behaviour change otherwise.
3. **`LQPricePill` golden fill** (§5): `ShopGradientStart` →
   `ShopGradientEnd`. Text stays the `Gold` token.
4. **`daylightSwitchColors()` needs no retheme:** it reads `LQColors`
   tokens (`PrimaryViolet`, `BorderSubtle`, `Divider`) + white thumbs,
   so it follows the palette in both themes. Verified, no edit.
5. **No other wiring was needed:** Slice A/B/C/D regions coexist
   (MainActivity theme + pager hunks, MascotHabitat shadow + motion
   flag both present); the `ThemePrefs` contract matched exactly, so
   Settings needed no fix-up.

## 7. Verification (coordinator, static — no build exists here)

- **Scanner:** `python3 tools/v32_scanner.py app/src` →
  `SUMMARY files=97 unbalanced_files=0 total ()=0 {}=0 []=0` (95 + 2
  new files), re-run after wiring edits.
- **Diff vs V36 zip:** exactly the 16 files in §1 (14 modified + 2
  added, 0 deleted) before this note. **V36/V35/V34 byte-identical**
  to their delivered zips (`diff -rq`, zero differences).
- **Versions / DB / routes:** `versionCode = 370`,
  `versionName = "37.0.0-v37"`; DB `version = 13`; 12 migrations in
  order; 23 `composable()` destinations (same set as V36).
- **Invariants:** Lost absent from Home (0 blocks); Challenges absent
  from QuestBoard (only the deletion comment at :384); single theme
  key (`theme_mode`, 2 literal sites: key + use); single `notif_daily`
  key; quarter % time-based (`quarterProgressFraction` at banner :121
  and Home :1473); zero `getStateFlow`; zero `sizeTransform`; zero
  `label=` on enter/exit factories; zero FQN extension calls
  (19 `foundation.clickable` hits are all import lines); zero
  `animateItem`; zero `AnimatedVisibility` in new/edited banner+pager
  files; `ColorFilter` only in the KDoc comment forbidding tint;
  INTERNET only in the "No INTERNET" manifest comment; no TODO added;
  `cameraDistance` untouched; no `AnimatedVisibility` in a sheet lambda
  added; `GhostXpBar` call sites exactly Home (14.dp) + Cleared (9.dp).
- **Palette counts:** 89 fields / 89 Day args / 89 Night args / 89
  getters (script-verified); Day field/rarity values = V36/V37,
  Night = V35 (spot-checked per token).
- **No logic/DB/permission/route (user-facing) changes** by any slice
  or by wiring; no new helper duplicating an existing one; no new tick
  except the banner countdown's isolated 1s tick (same pattern as the
  hub arc).

## 8. NOT built / open items (with reasons)

- **Forge auto-subtasks** — pre-existing refusal; needs the user's word.
  **Streak maintenance** — pre-existing gap; needs the product decision
  (nothing increments `streakDays`/`lastActiveDay`; streaks read 0, the
  V35 shield hook cannot fire). **Quarter-transition notifications** —
  do not exist, not invented. **React worker enqueue** — V33 known
  issue, do NOT enqueue without the product decision. **CascadeEntrance**
  — still dead code (V36 D10). **Category colours per-theme** — left
  theme-independent (see §6.1); check small category text in Dark on
  the phone.
- **Mac build + phone checks (required):** compile + `./gradlew
  testDebugUnitTest`; capture Room schema JSONs (migration test still
  blocked, pre-existing). On the phone, in check order: (1) swipe
  Today↔Quests↔Store↔Progress both directions, one boundary per drag;
  dock tap after swipe; Back from each tab lands on Today with the
  pager on page 0; child navigation (quest detail/camera) + Back;
  deep link to each tab route; reduced-motion pass. (2) Settings →
  Dark mode switch: whole UI + bars follow instantly, no restart, no
  light flash on cold start in Dark; switch back. (3) Static mascot:
  no float/breath/aura/pet motion, 340.dp stage, tap cycles the line
  text only. (4) No Shop/Library row on Today. (5) 14.dp XP bar on
  Home vs 9.dp on Cleared. (6) Quarter Block: bigger fonts, final-hour
  alarm pill (only verifiable in a quarter's last hour), ticking
  HH:MM:SS countdown. (7) Raised Create button: tap the protruding
  part and the label. (8) Quest History: no Challenges section, small
  Lost/Goals blocks, same totals/navigation. (9) Store punchier
  colours + golden price pills; detail-first buying unchanged.
  (10) Settings: Appearance on top, Advanced collapsed by default,
  every control present. (11) Data safety: replace the folder and
  rebuild — do NOT uninstall (DB v13, no migration).

## 9. Before / after inventory (zero-deletion proof)

| Item | Before (V36) | After (V37) |
|---|---|---|
| Kotlin files, `app/src/main/java` | 74 | 76 (+2) |
| Kotlin files, all of `app/src` | 95 | 97 (+2) |
| Files differing vs V36 zip | — | 14 modified + 2 added, 0 deleted |
| `composable()` destinations | 23 | 23 (same set) |
| Onboarding steps | 7 | 7 |
| Reward catalogue / challenge catalogue | 129 / 50 | 129 / 50 (byte-identical) |
| Room DB version / migrations | v13 / 12 objects | v13 / 12 objects, untouched |
| Mascot PNGs + intro video | present | byte-identical |
| Settings toggles / prefs keys | — | unchanged + 1 theme key |
| Permissions | offline only | offline only |

No screen, section (except the explicitly deleted QuestBoard Challenges
section, whose destination stays reachable), dialog, route, onboarding
step, doc paragraph, store item, history metric, or setting was removed.
The one deleted UI section is recorded at its site with the surviving
route's reachability verified.
