# LifeQuest V38 Updates

Version **38.0.0-v38**, versionCode **380** (version x 10 rule). Room DB **v13 unchanged** — no migration, 12 migration objects, no entity changes, no new DB fields. 23 composable destinations, swipe pager (4 pages Today/Quests/Store/Progress, Create + Profile tap-only) untouched. Theme toggle (Light default / Dark = V35 ramp) untouched. Mascot PNGs never tinted, filtered or recoloured. No INTERNET permission (word INTERNET only in the manifest comment + one CameraScreen KDoc). No new permissions, no ViewModels, no repository layer, no SharedTransitionLayout, no quarter-transition notifications, no streak maintenance (pre-existing gap, not invented), no React-worker enqueue, no Forge auto-subtasks. Screens still take `(db, nav)`. No TODOs added (one pre-existing TODO mention in Engines.kt:167). **NOT compiled/tested here** — no Android SDK/Java on this VM. Mac build + phone checks required; do not call this build passing.

Baseline: `LifeQuestV38` copied from `LifeQuestV37`, verified byte-identical to `LifeQuest-Android-V37.zip` before any edit (diff -r, exit 0) and V37 re-verified identical after all work. Historical note files untouched.

## What changed

### 1. Daily Activity Reminders hidden from Today (Slice A)
The entire Daily Activity Reminders card, its add/edit/delete dialogs, all exclusively-tied state (`activityTick`, `activities`, `setActivityEnabled`, permission launcher, dialog fields), and 13 imports grep-verified unused were deleted from `HomeScreen.kt` (1718 → 1464 lines after Slice F's reckoning edit). Today's Quest list now sits directly below the quarter block with one 12dp gap. `quarterFilter` and its filtering behaviour are byte-for-byte in effect. **Consequence:** reminders still fire and the Settings "Daily activity reminders" toggle (single `notif_daily` key, default true) still governs them, but add/edit/check-off (+5 coins) UI no longer exists on Home. Prefs/scheduler/worker/BootReceiver/MainActivity scheduling untouched.

### 2. Capsule quarter block (Slice B) — replaces the old quarter card
`ChronoQuarterBanner.kt` (609 → 657 lines), signature unchanged. Always shown; expand/collapse toggle and its state removed. Full-width capsule, `RoundedCornerShape(50)`, **104dp high**, four equal `weight(1f)` segments in day order. Each segment: its quarter's FillStart→FillEnd gradient (existing `LQColors` tokens, Brush-only `background()` calls). Past segments: full fill + check icon. Current segment: accent-lit, fill share = `quarterProgressFraction` via `animateFloatAsState` (300ms tween), moving 12dp marker dot along the top edge, `QuarterProgressShimmer` reused over the filled share. Future segments: muted fills (0.35 alpha) + icon. Centre: raised 92dp badge, opaque Surface fill + accent border, big **36sp bold %** (TIME elapsed through the current quarter — labelled "through", never "completed") with the quarter name at 11sp beneath, via `quarterLabel()`. Below the capsule, same card: "% through" line, quarter name + window hours + plain description, ticking HH:MM:SS countdown (`QuarterCountdownText`, isolated 1s tick — only digits recompose), "Next quarter in H:MM", quarter-change transition note + single haptic pulse, minute tick for rollover. Segments tappable → `onQuarterFilterChange`; selected segment gets accent ring + bold label; "Show all" pill clears to ANYTIME (no segment). Final hour (`millisRemaining <= 3_600_000L`, the hub arc's exact rule): PenaltyRed border/glow, WarningAmber icon, % in PenaltyRed, 1400ms double-thump heartbeat pulse (arc keyframes, capsule only), line "Act fast — little time left in \<quarter name\>". Under reduced motion everything is static (warning styling static, no pulse/shimmer) but countdown digits still tick. Measured at 360dp: card 328dp → capsule **296dp wide, segments 74dp each**; badge 92dp; segment labels ≤6 chars fit 74dp at 11sp.

### 3. Floating glowing dots behind the mascot (Slice C) — one deliberate exception to the V37 freeze
`MascotHabitat.kt` (430 → 516 lines). One new ambient Canvas between skybox and aura rings (draw order: skybox → bubbles → aura rings → figure). 14 deterministic seeded dots (`Random(137 + i)`), one 14s infinite transition, staggered rise + twinkle, `drawCircle` only, colours reused from existing mood/aura tokens, no blur, no per-frame allocation beyond the remembered seed list. The layer animates when reduced motion is off **regardless of `motionEnabled`** — Home passes `motionEnabled=false` and the bubbles still float while the mascot, habitat float/breath, aura rotation, stars, shockwave and petting stay frozen exactly as in V37 (all 7 motion sites verified still `motionEnabled`-gated; `pet()` still a no-op when motion is off). Under reduced motion dots sit still at resting positions. AnatomyStage, StaticAnatomyFrame, MascotAuraPedestal flags and PNGs untouched.

### 4. Four quarter backgrounds in Create (Slice D)
`CreateQuestScreen.kt` (677 → 779 lines). `selectedQuarter = ChronoQuarters.quarterOfHour(pickHour)` (line 216), so it follows Set Time and the overlap suggestion with zero extra wiring; `dayOffset` never changes the quarter. Outer `Box(fillMaxSize)` paints the wash behind the scrolling Column: opaque `LQColors.Canvas` base + `Brush.verticalGradient` of the selected quarter's FillStart→FillEnd (two separate `background()` calls on the Box, never Brush+Color in one call; inner Column transparent, scroll/padding unchanged, gradient fixed to the viewport). Both gradient stops crossfade with `animateColorAsState` (import `androidx.compose.animation.animateColorAsState` — NOT `.core`), 400ms tween; alpha 0.65 (top) / 0.45 (bottom) over Canvas, cards keep their own fills, readable in both themes. One quarter chip in the When card: icon + `quarterLabel()` name + window hours, accent-tinted, same colour state. Form fields, validation, timePassed warning, save/retry logic and navigation textually unchanged.

### 5. Dock + Create button, fully visible and alive (Slice E)
`Components.kt`, LifeQuestDock/DockTabItem region only; `MainActivity.kt` untouched (Scaffold reserves the bottomBar height automatically — new total 100dp = 88dp dock + 12dp padding). Dock box 80dp → **88dp**, bar stays 64dp bottom-aligned. Centre circle responsive: `minOf(58.dp, tabWidth - 4.dp)` from `BoxWithConstraints`, protrusion 16dp, circle top **8dp** below the dock-box top at every width (4.52dp at pop peak — still inside, never clipped). 3D: ElectricViolet face, 5dp PrimaryViolet lip, white 0.25-alpha top arc, 10dp shadow, 1.5dp Surface border. Press: `bounceClick` 0.92 / 4dp sink. Selection: pop spring 1 → 1.12 → 1 + existing TabJump + one 450ms ring pulse. Idle: breathing 1.00–1.03 (2200ms reverse), static under reduced motion. "Create" label fully below the circle; whole slot (including protruding part) is the click target. Sliding pill + spotlight skipped only for index 2; unchanged for the other four tabs. See measured table below.

### 6. Quarters renamed Alpha / Beta / Gamma / Delta + enhanced quarter animations (Slice F)
Single source: `ChronoQuarters.quarterLabel()` returns Alpha (DAWN 06:00–12:00), Beta (ZENITH 12:00–18:00), Gamma (DUSK 18:00–22:00), Delta (NIGHT 22:00–06:00). Buff display labels: "Night" → "Delta", "Dawnbreaker" → "Alpha Breaker" (display only, `QuarterEngine.kt` + Cleared explainer). "First-Light"/"Momentum x.." unchanged. **"Everywhere" means 100% of user-visible text; internal identifiers stay** (enum constants, `LQColors` tokens, `dawnbreakerDay`/`dawnbreakerGranted`, function names, filter keys, test method names) — renaming them risks the tree for zero user benefit. One `// V38:` mapping comment per renamed site. Hub arc: marker halo radius pulses with the existing 1400ms heartbeat (harder in the final hour, static 10dp under reduced motion). QuestBoard chart: four `animateFloatAsState` shares (500ms, normalised at draw time, static under reduced motion). Windows, math, and all window/progress/buff-math test assertions unchanged. JVM label tests updated (`quarterLabel_exactLabels`, `QuarterEngineTest` label expectations).

## Files changed (15) + this note (1 added, 0 deleted)

| File | Change |
|---|---|
| `app/build.gradle.kts` | versionCode 370 → 380, versionName 37.0.0-v37 → 38.0.0-v38 (coordinator) |
| `app/src/main/java/com/lifequest/app/core/engine/ChronoQuarters.kt` | `quarterLabel()` → Alpha/Beta/Gamma/Delta; KDoc/comments updated; windows/math untouched |
| `app/src/main/java/com/lifequest/app/core/engine/QuarterEngine.kt` | Display labels "Alpha Breaker"/"Delta"; KDoc updated; identifiers/multipliers untouched |
| `app/src/main/java/com/lifequest/app/core/ui/Components.kt` | Dock region only: 88dp dock, responsive circle, 3D/press/pop/ring/breathing, pill+spotlight skip for index 2 |
| `app/src/main/java/com/lifequest/app/core/ui/MascotHabitat.kt` | Bubble Canvas layer only; 7 motion sites untouched |
| `app/src/main/java/com/lifequest/app/feature/cleared/QuestClearedScreen.kt` | `"Delta"` check + "Delta — half XP" explainer |
| `app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt` | Capsule block (see §2) |
| `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` | Daily Activity removal (Slice A) + reckoning overlay via `quarterLabel()` (Slice F) |
| `app/src/main/java/com/lifequest/app/feature/lifeintelligence/QuarterHourglassArc.kt` | Marker halo pulse only |
| `app/src/main/java/com/lifequest/app/feature/profile/SettingsScreen.kt` | About text 37.0.0-v37 → 38.0.0-v38 only (coordinator) |
| `app/src/main/java/com/lifequest/app/feature/quest/CreateQuestScreen.kt` | Quarter wash + chip (see §4) |
| `app/src/main/java/com/lifequest/app/feature/questboard/QuarterBreakdownChart.kt` | "Most productive" line → display names + share animation |
| `app/src/main/java/com/lifequest/app/feature/questboard/QuestBoardScreen.kt` | Filter chips via `quarterLabel()` |
| `app/src/test/java/com/lifequest/app/core/engine/ChronoQuartersTest.kt` | Label expectations → Alpha/Beta/Gamma/Delta |
| `app/src/test/java/com/lifequest/app/core/engine/QuarterEngineTest.kt` | Label expectations → "Alpha Breaker"/"Delta" |
| `V38_UPDATES.md` | This note (added) |

Diff vs the V37 zip = exactly these 15 files + this note. `MainActivity.kt`, `TabPagerHost.kt`, `Theme.kt`, `ThemePrefs.kt`, `MascotAuraPedestal`, DB/entities/DAOs, manifest, assets/catalogue JSONs: byte-identical to V37.

## Deviations from the brief (every one, with reason)

- **D1 — Internal identifiers not renamed.** Enum constants, token names, DB fields and function names keep DAWN/ZENITH/DUSK/NIGHT spellings (invisible to the user; renaming them risks the whole tree). User-visible text is 100% renamed — see grep evidence below.
- **D2 — Combat-text plumbing left in HomeScreen.** Slice A's enumerated deletion list did not include `combatTexts`/`rowCenters`/overlay loop; it now has no producer (its only spawn site was the activity check-off) but still compiles. Left intact deliberately; removal is a separate follow-up if wanted. No data effect.
- **D3 — Reckoning overlay used Roman numerals, not old names.** Replaced with `quarterLabel()` anyway (brief lists the overlay as a rename surface); `quarterRoman()` deleted, zero remaining references.
- **D4 — "Most productive" line used time-of-day synonyms** (morning/afternoon/evening/night), not literal quarter names. Renamed to display names anyway (brief lists the line explicitly).
- **D5 — Stored buff labels are not translated.** `buffLabels` is a stored DB string; completions settled before V38 keep stored "Night"/"Dawnbreaker" chips verbatim on Cleared (stored-values-only rule, DB unchanged). Only post-V38 completions carry "Delta"/"Alpha Breaker" and match the new explainer. Translating legacy labels at display time is a separate product decision — not built.
- **D6 — Heartbeat is final-hour-only on the capsule.** The brief lists the heartbeat under final-hour escalation; outside the final hour the capsule has no pulse (shimmer + marker drift still run gently). The hub arc keeps its own beat pattern.
- **D7 — Future segments show icon + label** (not icon only), so a selected future segment can show its bold label; past segments show check + label. One-line change if the user meant no label at all on future segments.
- **D8 — Template taps do not move the Create quarter.** The brief assumed template taps set `pickHour`/`pickMinute`; they do not (title/minutes/field/difficulty only). Correct behaviour — templates don't change the time — and no extra wiring was added.
- **D9 — DockBar/MainActivity not edited.** Scaffold reserves the bottomBar's measured height automatically, so the 88dp reservation follows with no edit. DockBar padding unchanged.
- **D10 — MascotLines "Night has fallen…" kept.** One user-visible generic line (see kept-words list); kept under the brief's generic-words rule — it is everyday wording, not a quarter name. Flagged explicitly here.

## Rename grep evidence (coordinator re-ran, matches Slice F verbatim)

Word-boundary `Dawn|Zenith|Dusk|Night`, main source: **20 hits, zero user-visible quarter names** except D10. MascotLines:114 (bucket-doc comment) + :117 (D10, kept generic); QuarterEngine:60/:113 (V38 mapping comments quoting the old label); Theme.kt:60/61/65/82/161/273/279/416/457/512 (Day/Night *theme ramp* comments, not quarters); Icons.kt:128 (theme-ramp comment); MascotHabitat:210/:412 (Day/Night theme comments); LifeQuestIllustrations:66/85/223 (token/starfield comments). `Dawnbreaker` substrings in main: only the two QuarterEngine mapping comments + internal-concept comments in Entities.kt:24 and Engines.kt:94/96 about `dawnbreakerDay` — no other UI repeats the old buff label. Word-boundary `Alpha|Beta|Gamma|Delta`: single source ChronoQuarters.kt:104–107; engine labels QuarterEngine.kt:126/:152; chips via `quarterLabel()` (QuestBoardScreen.kt:581–582 mapping comment); productive line QuarterBreakdownChart.kt:83–86; reckoning via `quarterLabel()` (HomeScreen.kt:1064–1065); Cleared QuestClearedScreen.kt:393/:396. Banner/Create/arc show no literal Alpha hits because they consume `quarterLabel()` — that is the single-source proof. No `strings.xml` exists (`res/values/` holds only `themes.xml`, no quarter wording).

**Deliberately kept generic words** (not quarter names): best-time hour buckets — Brain.kt:92/:148, HomeScreen.kt:836, CreateQuestScreen.kt:415/:422/:425, LifeIntelligenceHubScreen.kt:1306/:1313/:1316; everyday "tonight/evening" wording — Brain.kt:107/:332/:344/:393/:398, MascotLines.kt:63/:105–111/:117, ChronoQuarters.kt:120 (plain description names no quarter), PersonalizationPrefs.kt:49, Reminders.kt:44/:68/:79/:80, HomeScreen.kt:325/:761, SettingsScreen.kt:717/:790, NotificationCopy.kt:6/:25/:68/:71/:74/:80/:83/:86/:92/:95/:98; art comments — MascotHabitat.kt:82/:205/:229, LifeQuestIllustrations.kt:296; generic "quarters" = fourths — LifeIntelligence.kt:1266–1268. LifePulseOrb has no text by design (none added). NotificationCopy has no quarter names; check-in data still never appears in notification text.

## Dock measurements (measured from code; dock width = screen − 48dp DockBar padding; tabWidth = dock/5; circle = min(58, tabWidth−4); headroom 8dp at all widths)

| Screen | Dock width | tabWidth | Circle | Headroom (dock top → circle top) | Side clearance |
|---|---|---|---|---|---|
| 320dp | 272dp | 54.4dp | 50.4dp | 8dp | 2.0dp |
| 360dp | 312dp | 62.4dp | 58dp | 8dp | 2.2dp |
| 412dp | 364dp | 72.8dp | 58dp | 8dp | 7.4dp |

At pop peak (1.12×) the circle top is 4.52dp below the dock top — still inside, never clipped. Ring pulse reaches flush with the dock-box top at alpha 0. Capsule at 360dp: 296dp wide, segments 74dp, 104dp high, badge 92dp.

## Verification (coordinator, all must pass — all did)

1. String-aware scanner `tools/v32_scanner.py` over `app/src`: **SUMMARY files=97, unbalanced_files=0, ()=0 {}=0 []=0**.
2. Diff vs V37 zip = exactly the 15 files above + this note; no file deleted; V37 byte-identical to its zip after all work.
3. Version 380 / 38.0.0-v38 in `app/build.gradle.kts` and Settings About text; DB v13; 12 migration objects; 23 `composable(` destinations.
4. Zero `getStateFlow`; INTERNET only in manifest comment + CameraScreen KDoc; zero TODOs added; zero FQN extension calls in edited files; `animateColorAsState` imported from `androidx.compose.animation` (CreateQuestScreen.kt:3); no `label` params on enter/exit factories in edited files; all `background()` calls in banner/Create are Brush-only or Color-only, never mixed; `weight()` only in Row/Column scopes per slice audits.
5. Home: zero "Daily Activity" hits, no Shop/Library row (V37), mascot stage 340dp + `isStatic=true` + `motionEnabled=false` (bubbles excepted, §3); quarterFilter intact (banner line 587 → Today's Quests line 609).
6. Dock table above; rename greps above; audit-skill sweep per slice reports (imports, scopes, declarations) + coordinator spot-checks.
7. **Not compiled/tested here** (no Android SDK/Java on this VM). Run `./gradlew testDebugUnitTest` on the Mac (label tests updated; window/progress/buff-math assertions unchanged) and capture Room schema JSONs if needed. Visual/device verification still required for every item in Proof spots.

## Open items carried forward (unchanged)

Streak maintenance (no product decision — streaks/shield hook still read 0); Forge auto-subtasks (needs user's word); React worker never enqueued (V33 known issue, needs decision); R1/R2 stability follow-ups (folded into the refused Phase 4 brief — retry only if the user asks again); "still so many issues" list never provided; combat-text plumbing with no producer (D2 above); stored pre-V38 buff labels display verbatim (D5 above).

## Proof spots (check order)

1. **No Daily Activity card on Today** — Today's Quest list sits directly under the quarter capsule; Settings → Notifications → "Daily activity reminders" toggle still exists and still governs firing.
2. **Capsule quarter block** — four segments in Alpha/Beta/Gamma/Delta order, big % in the centre badge, "% through" wording, name + window + description + ticking HH:MM:SS + "Next quarter in H:MM" below; tap a segment filters Today's list, "Show all" clears; in the final hour: red border/glow, warning icon, red %, "Act fast" line, heartbeat pulse. Reduced motion: static capsule, countdown still ticks.
3. **Mascot still, bubbles float** — mascot figure fully static (tap cycles line text only), ~14 glowing dots rising/twinkling behind it; under reduced motion dots sit still.
4. **Create quarter backgrounds** — set a time in each quarter (06:00/12:00/18:00/22:00 boundaries): wash + chip follow Alpha/Beta/Gamma/Delta with a crossfade; form stays readable in Light and Dark; template taps don't change the quarter.
5. **Dock fully visible** — Create circle fully raised, never clipped, at 320/360/412dp; press sinks, selection pops + ring pulse once, gentle breathing, static under reduced motion; pill/spotlight absent only on Create; whole-slot taps (including protruding strip) navigate exactly once; label never overlaps the circle.
6. **Alpha/Beta/Gamma/Delta everywhere** — capsule, hub timer, Quest History chart/chips/"most productive" line, Create chip, Cleared buff chips ("Delta — half XP", "Alpha Breaker"), reckoning overlay, Life Intelligence hub; no Dawn/Zenith/Dusk/Night quarter name visible anywhere (the one kept line is the mascot's "Night has fallen…" — see D10).
7. **Hub arc + QuestBoard chart** — arc marker halo pulses (harder in final hour); chart fills animate when counts change.
8. **Data survives** — replace the folder and rebuild; do NOT uninstall. Theme toggle, swipe pager (4 pages), deep links, camera round-trip and Back behaviour unchanged.
