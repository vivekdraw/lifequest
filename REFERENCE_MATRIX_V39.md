# REFERENCE MATRIX — LifeQuest V39 (Phase A/B + Phase C)

Source re-inspected by Slice 1, 2026-10-29: `~/workspace/user/files/DocScanner_Oct_29__2026_12-37.pdf`
rendered with `pdftoppm -png -r 100` and read visually, all 19 pages. `pdftotext` is
empty (scanned images) — every observation below is from the rendered pages, not
from the parent brief. Translation rule throughout: **PATTERN, not domain.** A
crypto wallet, a taxi app and a plant shop contribute layout, chart and
interaction patterns only; their domains, money flows and integrations are
never imported (see §3).

Status legend: **DONE (Slice 1)** = built in this slice and handed back.
**SLICE** = work for the owning screen slice, using the Slice 1 design system.
Verification is by Mac build + phone check unless stated otherwise — there is
no Android SDK/Java on this VM, so no build result is claimed anywhere here.

## §0 — Corrections to the parent account (from Slice 1's own read)

1. **P1:** 30 frames = the SAME 15 designs twice (15 light + 15 dark), not 30
   distinct designs. Contents include Inbox, Community and Explore, not only
   wallet/swap screens.
2. **P2:** 11 nav styles confirmed; the tips panel has **5** bullets. The
   parent's "4–5" is the first tip's own text ("Keep 4–5 items only"), not
   the bullet count.
3. **P3:** ~25–30 ride-hailing frames (bottom row partly cut off); driver is
   named Daniel Austin; includes a "Searching for Driver" radar, a mood/rating
   emoji grid, tip amounts, and a cancel-reason list.
4. **P5:** 15 phone frames. **P4:** 30 frames (6×5). **P8:** 10 frames (2×5).
   **P11:** 4 phones. Counts otherwise as briefed.
5. **P9:** the Muscle Map shows the FRONT figure with a Front/Back toggle;
   Home "Your Body Today" percentages are recovery %. Screen 8
   ("Compression") is equipment/session logging — timer/chip pattern only.
6. **P12:** dotted/halftone decorative style; tiles numbered 01–12. The
   "Claude / Codex" tile is an AI-tool status readout — never a live AI
   integration (LifeQuest stays offline, no LLM, no remote model).
7. **P15:** 12 widgets confirmed; several are device/media integrations (VR
   battery, washing machine, live sport) — glanceable-tile pattern only.
8. **P16:** the three phones are the SAME dashboard rendered by three AI
   models (labels: Opus 4.7 / Gemini 3.1 Pro / GPT 5.4) — a comparison
   sheet, not three products. Pattern: pastel tile grid + rings + bar chart.
9. **P18:** dark-red academic desktop with a photographic banner; the Courses
   table carries Status chips + progress bars + Next Exam dates; Today,
   Upcoming Exams and Quick Links are side panels.

## §1 — Page-by-page translation matrix

| PDF page | Observed concept (actual content) | LifeQuest screen-component | Required change | Dependencies (existing code) | Verification method |
|---|---|---|---|---|---|
| P1 "All Screen" | Crypto-wallet family: 15 designs × light+dark. Wallet balance card, Public Top 20 list, Swap Coin numeric keypad, Inbox list, Explore grid, About/Forms, Community post. Green accent, green FAB. | Store wallet/balance header; Purchases history list; Create numeric entry; Progress lists; Intelligence hub cards | **SLICE:** balance/ledger presentation uses `LQMetricTile` + `LQChartShell`; swap-keypad pattern → Create duration/XP numeric entry only (no currency conversion). **DONE (Slice 1):** `LQMetricTile`, `LQChartShell` | `LQColors` (CoinGold, SurfaceRaised); `PurchaseEngine`, `LedgerReconcile`, `Formulas` for real coin/XP numbers; `LQFilledCard` | Mac build + phone: Store balance reads from Room, no invented numbers; light+dark both coherent |
| P2 Bottom-nav styles | 11 styles (Minimal Clean, Glassmorphism, Floating/Detached, Neumorphism, Pill Highlight, Center FAB, Gradient Bold, Outline Icons, Tab with Indicator, Curved Background, Dock iOS). Tips: 4–5 items only; clear active state; consistent icon style; min tap 48×48dp; micro-interactions. | `LifeQuestDock` (88dp, V38) + swipe pager | **DONE (Slice 1):** no dock redesign — V38 dock already satisfies tips 1–4 (5 tabs, pill+spotlight, one icon set, 48dp+ slots). **SLICE:** keep dock untouched; any new tab affordance reuses dock + `LQMotion` press/pop specs only. | `LifeQuestDock`, `TabPagerHost`, `DOCK_TABS` (MainActivity) | Phone: dock unchanged visually; swipe + dock tap still agree; no new nav style introduced |
| P3 Ride-hailing (dark gold) | Promos list, car tiers (Select Car), payment methods, map routes, "Searching for Driver" radar, driver profile + stats, mood/rating grid, tip picker, cancel reasons, My Bookings with status chips, trip history. | Quest detail journey (start → active → cleared/lost); Lost recovery flow; Challenges list; Focus Room session states | **SLICE:** journey-state pattern only — one primary action per state, status chip + reason list on cancel/lose paths (`LQStatusBadge`, `LQConfirmDialog`, `LQEmptyState`). Radar/map/driver/tip-money: NOT imported (§3). | `QuestDetailScreen` state machine; `StatusRefresh`; `LQStatusBadge`; `LQConfirmDialog` | Phone: quest states show exactly one primary action; lost/cancel copy states the real rule + consequence |
| P4 Plant shop (dark green) | Catalogue grid + Sort & Filter sheet, product detail (photo, qty, Add to Cart), reviews list, cart, checkout, shipping address, payment methods, PIN keypad, order-success, track order, wallet top-up, transaction history, e-receipt barcode, profile/edit forms. | Store catalogue grid + RewardDetail sheet; Purchases history; Settings forms | **SLICE:** catalogue/detail-first buying stays (V30 rule); filter/sort chips reuse `LQFilledChip`; receipts = Purchases history rows from Room (no barcode, no shipping). **DONE (Slice 1):** `LQSheetShell` for any new sheet. | `StoreScreen`, `RewardDetail`, `PurchasesScreen`, `rewards_catalog.json`, `StoreEconomy`, `PurchaseEngine` | Phone: buy only inside detail (unchanged); filter chips are 48dp; history shows real Room rows only |
| P5 Finance (dark blue) | Total balance $8,254, Statistics/Budget donut, Goals with progress, Add Transaction (amount + category + note), April 2023 calendar, transaction Details (−$3,000, split), Withdraw, "Hooray!" goal art, Password Changed, OTP keypad, Create Password, Unlock Premium, wallet cards, Register form. | Progress statistics + Goals; Create quest form; Settings | **SLICE:** balance→XP/coins totals, donut→field/quarter donut (`LQDonutChart`), goals progress bars (`LQProgressBar`), calendar→Progress month calendar. OTP/password/premium/register: NOT imported (§3). | `ProgressScreen` + `V23YearHeatmap`; `GoalsScreen`; `Formulas`; `LQDonutChart`, `LQChartShell` **(Slice 1)** | Phone: donut segments sum to the real total; calendar cells from Room; no auth/premium UI anywhere |
| P6 Finance statistics (dark) | Bar chart, line chart, donut with legend, All Transactions (Income/Expense filter), Scan & Pay QR, Confirm Payment + PIN keypad, My Card / E-Card (VISA), top-up, refund, limit change, block, Profile + settings forms (Edit Profile, Notification toggles, Security, Language, Privacy Policy). | Progress charts + transaction-style ledger list; Settings toggles/forms | **SLICE:** bar/line/donut trio on Progress via `LQBarChart`/`LQLineChart`/`LQDonutChart` in `LQChartShell`s with `Week/Month/Year` chips; ledger list = quest/XP/coin events from Room. QR/PIN/cards/top-up: NOT imported (§3). Settings forms reuse `LQTextField` + existing toggles. | `ProgressScreen` aggregations (existing); `LQCharts.kt` **(Slice 1)**; `SettingsScreen` (slice-owned) | Phone: charts match the ledger totals for the same window; Week/Month/Year re-buckets from Room, never from chart state |
| P7 Workout Summary (ONE phone) | Greeting + date, gauge (flame, 580/2200 kcal, Active/Resting split), Steps card (12,450/15,000, 83% ring), Heart Rate line chart + current/avg/peak + HR Zones chips, Recent Workouts horizontal cards with map thumbnail, 5-item bottom nav. | Home (Today) summary; Progress charts; Quest History cards | **SLICE:** Home summary composition — gauge→`LQProgressRing` (today completion), steps ring→today XP/quest ring, HR chart→XP-over-time `LQLineChart` + current/avg/peak stats as Text, zones→quarter chips, recent cards→today's quests with field icon + time (no map). Heart/steps/calories: NOT imported (§3). | `HomeScreen`, `ChronoQuarterBanner` (V38 capsule), `LQProgressRing` + `LQLineChart` **(Slice 1)**; `ChronoQuarters.quarterLabel` | Phone: every number on Home traces to today's Room rows; chart has Text axis labels, nothing baked into Canvas |
| P8 Fitness analytics (10 compact) | For-today list, Running steps ring (12,456), calories-burn card, Activities list (Running/Gym/Swimming/Bicycle + distance/time), profile stats, Timer card (18:56, STOP), Calories bar chart (March), Week/Month/Year + mini calendar, My Workout list, Heart (67 bpm) line chart. | Progress analytics; Focus Room timer; Field/Quest lists; Character sheet stats | **SLICE:** compact analytics grid (`LQMetricTile` 2-col), timer pattern → Focus Room (existing timer, no new timer), Week/Month/Year window chips on Progress, mini calendar reuses existing month calendar. Heart/steps/calories: NOT imported (§3). | `ProgressScreen`; `FocusRoomScreen`; `LQMetricTile` **(Slice 1, extended)**; `LQBarChart`/`LQLineChart` **(Slice 1)** | Phone: window chips change the Room query, not just the chart; timer still applies once while idle, never auto-starts (V34 rule) |
| P9 MuscleTrack (10-screen journey) | 1 Splash, 2 Onboarding (goal picker), 3 Home/Today (recommendation + "Your Body Today" recovery % + Ready/Recovering/Rest chips), 4 Muscle Map (front figure + % + chips), 5 Workout Logging (search + filters + list), 6 Exercise Detail (sets table + Complete), 7 Recovery (72% ring + per-muscle bars), 8 Compression (equipment + session duration chips + Start), 9 Progress (line chart, 1M/3M/6M/1Y, +50% callout), 10 AI Coach (chat + quick replies). | Onboarding; Home anatomy; Character Sheet; Quest logging/detail; Recovery/Lost; Progress; Coach sheet | **SLICE:** journey structure only — onboarding goal picker → existing 7-step onboarding (no new steps without product confirmation); Muscle Map → V13 anatomy node positions/sizes UNCHANGED (approved, do not move) with Ready/Recovering/Rest chips from `AnatomyState` (today-only); Recovery ring → `LQProgressRing`; Progress chart → `LQLineChart` + window chips; Coach → existing on-device `CoachSheet` (structured intents, no freeform/LLM). Sets/equipment/AI-chat: NOT imported (§3). | `AnatomyStage` + `AnatomyState` (V33, today-only); `MascotHabitat`; `CoachSheet` + `Brain`/`CoachEngine`; `LQProgressRing` **(Slice 1)** | Phone: anatomy nodes in V13 positions; chips match `AnatomyState` for today only; coach replies are the existing structured set, no new claims |
| P10 Nutrition + community (3 phones) | Daily Nutrition tiles (Calories/Proteins/Carbs), Cooking Community post (Follow, likes, comments), Nutrition week strip + donut (764/1500 kcal) + macros, Daily Meal + Grocery list cards, PulseUp Fitness (streak tiles, trainer booking, Community). | Home tiles; Progress donut; Goals/Forge planning cards | **SLICE:** tile + week-strip + donut composition only (donut = quest/XP share by field or quarter; week strip = 7-day quest counts). Community/likes/follows/recipes/grocery/trainer booking: NOT imported (§3). | `LQMetricTile`, `LQDonutChart`, `LQChartShell` **(Slice 1)**; Room quest aggregates | Phone: donut + week strip from Room; no social affordance (no Follow/like/comment) anywhere |
| P11 FitForge (athletic dark lime) | Warrior splash (logo + hero figure + CTA), Welcome-back weekly ring (67%) + stats, Back & Biceps figure (back view) + Overview/Exercises tabs + Muscles Targeted mini-figures, Pull-Ups detail (sets/reps/rest tiles, How to Perform, Log Set CTA). | Home hero (mascot stage); Field detail (Back & Biceps ≈ field figure); Quest detail (sets ≈ subtasks) | **SLICE:** hero + weekly ring (`LQProgressRing`) + Overview/Exercises tab pattern on Field detail; "How to Perform" → quest description/notes block; Log Set → subtask check-off (only where Forge subtasks exist — Forge auto-subtasks still need the user's word, V34 gap, do not invent). Mascot PNGs NEVER tinted; splash/hero art stays the existing mascot. | `MascotHabitat`, `FieldDetailScreen`, `QuestDetailScreen`, `ForgeEngine` | Phone: ring % = real weekly completion; tabs switch content without new navigation; no new hero artwork |
| P12 DeerFlow AIoT dashboard | 12 numbered dotted tiles: Agent Status, Claude/Codex tokens, Device Overview (128 devices ring), Tesla Status, Pharma Track, Medical Monitor, Bio Sensor, Word Play, Retail Analytics, Entertainment, Game Zone, Vision AI. "All systems operational." | Life Intelligence hub (bento grid); Progress summary grid | **SLICE:** numbered bento-tile grid pattern for the Intelligence hub (`HubBentoTile` exists — extend, don't duplicate) with live-from-Room values + status line. Devices/vehicles/pharma/medical/games/vision: NOT imported (§3). Dotted aesthetic: NOT copied (selective glow only, existing tokens). | `LifeIntelligenceHubScreen`, `HubBentoTile`, `LifeIntelligence` engine outputs | Phone: every hub tile value traces to an on-device engine/Room read; no tile claims a live external system |
| P13 Minimal metrics + goal dial | Dashboard (steps ring, Today Activity tiles, line chart), Set Your Goal (stopwatch dial, 45 Min, Calculation tiles), My Profile (avatar, Water/Calories/Sleep/Heart tiles), centre + FAB. | Progress dashboard; Goals set-goal flow; Profile | **SLICE:** dial pattern → Create duration picker / Focus duration only (existing pickers, no new dial unless the slice proves it fits 48dp + TalkBack); profile tiles → `LQMetricTile` grid on Profile. Steps/water/sleep/heart: NOT imported (§3). Centre FAB: NOT added (dock Create already owns creation). | `ProfileScreen`, `GoalsScreen`, `CreateQuestScreen`, `LQMetricTile` **(Slice 1)** | Phone: profile tiles from Room/player row; no new FAB competing with the dock |
| P14 Paytin (bright lime finance) | Illustrated onboarding ("Digital Banking…"), balance card ($25,453, card + sparkles), quick actions (Send/Bill/Mobile/More), Quick Send avatars, Recent Activity list, Statistics (Today/Weekly/Monthly/Yearly chips, Earning 24% + goal, bar chart + donut/radar). | Onboarding; Home balance/ledger; Store quick actions; Progress statistics | **SLICE:** onboarding illustration pattern → existing onboarding art only (no new illustration system); quick-action row → Home/Store primary actions (existing destinations); Statistics chips + bar chart → Progress windows + `LQBarChart`. Send/bill/mobile/money/avatars: NOT imported (§3). | `OnboardingScreen`, `HomeScreen`, `ProgressScreen`, `LQBarChart` **(Slice 1)** | Phone: quick actions navigate to existing routes only; statistics windows re-query Room |
| P15 Widgets (12 glanceable) | BikeMate balance+map, 27-day streak rings, transport times, monthly spend, audiobook progress, heart-rate bars, VR headset battery, prayer counter, tennis score, voice assistant, UV bar chart, washing-machine cycle. | Home glanceable tiles; Lock-screen-style summary (in-app only) | **SLICE:** glanceable-tile pattern only — one tile = one value + label + icon, `LQMetricTile` with `onClick` where a destination exists. Maps/audio/VR/sport/appliance/voice/prayer: NOT imported (§3). No home-screen widget is built in V39 (no widget host work in scope). | `LQMetricTile` **(Slice 1, extended)** | Phone: tiles on Home/Progress only; tapping a tile navigates or does nothing labelled — never opens an external integration |
| P16 Personal progress dashboards | Three renderings of one dashboard: rings (82% + Move/Exercise/Stand), heart-rate line/bar, Sleep/Recovery pastel tiles (peach/purple/lime), Calories intake/burn, battery chip. | Home/Progress dashboard composition | **SLICE:** pastel-tile grid is the Day-palette semantic fills (`QuestFill`/`ShopFill`/`LibraryFill`/`SuccessFill` + lips) — no new pastels; rings → `LQProgressRing`; heart bar → `LQBarChart` of XP by day. Sleep/recovery/battery/heart data: NOT imported (§3). | `LQColors` semantic fills; `LQProgressRing`, `LQBarChart` **(Slice 1)** | Phone: both themes coherent (tiles use palette fills, not fixed pastels); no health metric appears |
| P17 Metric Flow analytics (desktop) | Nav rail, 4 summary cards with deltas (+12.6%, +8.3%, −4.1%, +3.1%), Orders-by-time heatmap, Monthly Sales line chart with tooltip (Sales vs Target), Sales by Country tiles, Top Product Sales table (Product/Revenue/Sales/Growth/Reviews/Views). | Progress analytics (phone adaptation); Store catalogue table view | **SLICE:** summary-card row (4× `LQMetricTile` with delta sublabels — deltas computed from Room windows, signed + labelled, never bare arrows); heatmap → existing `V23YearHeatmap` (one Canvas, keep); line chart → `LQLineChart` with two series via caller overlay (chart takes one series; second series is a second `LQLineChart` call only if the slice proves the overlay reads — otherwise one series + Text target); country tiles → field tiles; product table → Store list rows (no table widget). Desktop rail: NOT built (phone dock stays). | `ProgressScreen`, `V23YearHeatmap`, `LQMetricTile`/`LQLineChart` **(Slice 1)** | Phone: deltas recompute per window from Room; heatmap stays one Canvas; no desktop layout |
| P18 University academic (desktop) | Courses table (icon, name, code, Status chip In Progress/Not Started, progress bar, Next Exam date), Today checklist, Upcoming Exams, Quick Links, left rail, photographic banner, "Discipline builds freedom." | Goals + field/course view; QuestBoard "Today" list; Profile quick links | **SLICE:** table pattern → Goals/field lists as rows with Status chip (`LQStatusBadge`/`StatusChip`) + `LQProgressBar` + next-deadline Text; Today checklist → QuestBoard today list (existing); Quick Links → Profile/Settings links (existing routes only). Banner photo, rail, course codes: NOT imported. | `GoalsScreen`, `FieldDetailScreen`, `QuestBoardScreen`, `LQStatusBadge`, `LQProgressBar` | Phone: every row's status/progress/deadline from Room; chips carry icon + text |
| P19 Productivity planner | Week strip (Fri 26 selected), Total/Done/Pending/Urgent tiles (4/1/3/2), Today's Plan cards (coloured left edge + time + subtask progress 1/2 + star/flag), + FAB, bottom nav (Today/Calendar/Stats/Profile). | Home Today list; QuestBoard; Progress stats | **SLICE:** week strip → existing quarter capsule + date strip pattern (do not add a second strip); 4-tile counts → `LQMetricTile` row (Total/Done/Pending/Urgent from today's Room rows); plan cards → quest rows with field-colour left edge (existing lip tokens), time Text, subtask progress Text ("1/2") + `LQProgressBar`. + FAB: NOT added (dock Create owns creation). | `HomeScreen`, `QuestBoardScreen`, `LQMetricTile`, `LQProgressBar`, quarter/lip tokens | Phone: counts equal the list below them for the selected day; subtask progress is Text + bar, never colour-only |

## §2 — Screen inventory: all 23 NavHost destinations (verified from MainActivity.kt)

Dock = 5 tabs (Today/Quests/Create/Store/Progress); pager pages = home/quests/store/progress
(swipe); Create + Profile are tap-only. `BAR_ROUTES` = home, quests, create, store, progress, profile.

| # | Destination (route) | File | Entry points (verified) | Reference concepts (§1) | V39 change |
|---|---|---|---|---|---|
| 1 | `onboarding` | OnboardingScreen.kt | First-launch gate (`GateState.ShowOnboarding`); onDone → `create` | P9-2 goal picker; P14 illustrated onboarding | **SLICE:** header/action polish via DS only; step count stays 7 (V33) unless product confirms otherwise |
| 2 | `home` (Today, pager p.0) | TabPagerHost + HomeScreen.kt | Dock Today; swipe; notification fallback; gate home | P7 summary; P15 glance tiles; P19 plan cards; P16 dashboard grid | **SLICE:** summary composition with `LQProgressRing`/`LQMetricTile`/`LQChartShell`; mascot stage untouched |
| 3 | `quests` (pager p.1) | TabPagerHost + QuestBoardScreen.kt | Dock Quests; swipe | P19 Today's Plan; P18 Today checklist; P3 journey states | **SLICE:** list + quarter filter via DS; timeline/heatmap untouched except DS spacing |
| 4 | `field/{fieldName}` | FieldDetailScreen.kt | Home anatomy nodes (HomeScreen:514, 547); Profile field rows (ProfileScreen:369) | P11 field figure/tabs; P18 course rows | **SLICE:** Overview/Exercises-style sections + `LQMetricTile` row; anatomy positions untouched |
| 5 | `create` (tap-only) | CreateQuestScreen.kt | Dock Create; onboarding onDone; Home empty-state CTAs; Intelligence fallback | P1 keypad entry (pattern); P5 add-transaction form; P13 goal dial (pattern) | **SLICE:** quarter wash + form via DS; template taps still do not set pickHour (V38 rule) |
| 6 | `quest/{questId}` | QuestDetailScreen.kt | Quest rows everywhere (Home, Lost, QuestBoard, Field, Intelligence, Forge, Focus); notification deep link (DB-verified) | P3 journey states; P11 detail tiles; P9-6 detail | **SLICE:** detail-first actions via `LQConfirmDialog`/`LQSheetShell`; completeQuest result checked before navigating (existing rule) |
| 7 | `camera/{questId}/{kind}` | CameraScreen.kt | QuestDetail only (QuestDetailScreen:219); returns SavedStateHandle result | P4 evidence/photo pattern (private storage only) | **SLICE:** no DS change unless the slice proves a need; evidence rules (private, 30-day auto-delete) unchanged |
| 8 | `cleared/{questId}` | QuestClearedScreen.kt | QuestDetail `completeQuest` success only (QuestDetailScreen:192) | P5 "Hooray!"; P9-9 callout; P3 arrival state | **SLICE:** breakdown from stored xpBonus/coinsBonus/buffLabels only (V35 rule); `LQProgressRing` optional |
| 9 | `lost` | LostScreen.kt | QuestBoard timeline; 4 `navigate("lost")` call sites total (grep) | P3 cancel/recovery; P9-7 recovery | **SLICE:** recovery overview via `LQMetricTile` + `LQSectionHeader`; Lost screen layout otherwise unchanged (V38) |
| 10 | `challenges` | ChallengesScreen.kt | Recorded: Lost ×3 / Settings / Profile (V37 note); 4 `navigate("challenges")` call sites (grep) — slice verifies each | P3 bookings list; P12 tile grid | **SLICE:** list via DS; no new challenge mechanics |
| 11 | `store` (pager p.2) | TabPagerHost + StoreScreen.kt | Dock Store; swipe | P4 catalogue/detail; P1 wallet; P17 product rows | **SLICE:** grid + detail-first buying unchanged; `LQSheetShell` for new sheets only |
| 12 | `purchases` | PurchasesScreen.kt | Store Library tab; Store buy dialog; Settings link | P4 orders/receipts; P6 transactions | **SLICE:** history rows via DS; mark-enjoyed confirm via `LQConfirmDialog` (unchanged rule) |
| 13 | `progress` (pager p.3) | TabPagerHost + ProgressScreen.kt | Dock Progress; swipe | P5/P6/P8/P14/P17 analytics; P16 dashboard | **SLICE:** charts via `LQCharts.kt` + `LQChartShell`; heatmap + calendar stay (one Canvas) |
| 14 | `goals` | GoalsScreen.kt | 7 `navigate("goals")` call sites (grep) — slice verifies each | P5 goals; P18 courses table; P13 set-goal | **SLICE:** goal rows with `LQStatusBadge` + `LQProgressBar`; +10% rule untouched |
| 15 | `profile` | ProfileScreen.kt | Home avatar; Progress link; Settings link; dock-visible, not a tab | P13 profile tiles; P18 quick links | **SLICE:** `LQMetricTile` grid; settings/profile separation unchanged |
| 16 | `settings` | SettingsScreen.kt | Home gear; Intelligence unavailable-card path | P6 settings forms; P4 profile/edit | **SLICE (owner):** About text MUST be bumped to `39.0.0-v39` (see §4); toggles/forms via `LQTextField`/existing toggles; zero settings removed (V37 rule) |
| 17 | `intelligence` | LifeIntelligenceHubScreen.kt | Home + Progress hub entries; CoachSheet; notification deep link | P12 bento grid; P9-10 coach (pattern); P17 summary cards | **SLICE:** hub tiles via existing `HubBentoTile` + DS; all local, no LLM (existing rule) |
| 18 | `forge` | ForgeScreen.kt | 2 `navigate("forge")` call sites (grep; recorded: Home + Create) | P11 forge/workshop; P9-8 session chips | **SLICE:** DS polish only; auto-subtasks NOT built (needs user's word — V34 gap) |
| 19 | `focus` | FocusRoomScreen.kt (no quest) | Focus entry points — slice verifies (FocusStarterSheet / quest timer paths) | P8 timer card; P13 dial (pattern) | **SLICE:** DS polish only; deep-link/focus-once-while-idle rules unchanged (V34) |
| 20 | `focus/{questId}` | FocusRoomScreen.kt | QuestDetail Focus Room button + FocusBattleRing (QuestDetailScreen:456, 463) | P8 timer; P11 session detail | **SLICE:** DS polish only; never auto-starts (V34 rule) |
| 21 | `character` | CharacterSheetScreen.kt | Progress/character entries — slice verifies | P9-4 figure + %; P11 figure | **SLICE:** read-only sheet via DS; figure/mascot art untouched |
| 22 | `reflection` | ReflectionScreen.kt | Recorded: Progress entry (V34) — slice verifies | P9-7 recovery journal (pattern) | **SLICE:** mood 1–5 journal via DS; no new mechanics |
| 23 | `trophies` | TrophiesScreen.kt | Recorded: Progress entry (V34) — slice verifies | P9-9 achievements; P12 tile grid | **SLICE:** trophy grid via DS; 13 trophies, DB rules unchanged |

## §3 — Deliberately NOT imported (domain features) and why

Pattern is borrowed; the feature is not. All of these would break the settled
contract: fully offline Android app, no INTERNET permission, no accounts, no
money movement, realistic quests/effort/rewards only (MEMORY.md standing rules).

| Not imported | Source pages | Why |
|---|---|---|
| Banking, payments, money transfer, card/E-card management, top-up, refund, limits, QR/Scan-and-Pay | P1, P3, P4, P5, P6, P14 | Coins are an in-app motivation ledger (PurchaseEngine/LedgerReconcile), never money. No payment rail, no card data, no QR. |
| OTP / PIN-as-security / passwords / registration / auth / premium upsell & paywall | P5, P6 | No accounts, no auth, no remote service, no paywall. A PIN keypad pattern may inform numeric entry only — never a security gate. |
| Crypto trading, Swap Coin, token prices, portfolios | P1 | No trading, no prices, no external data. Coin totals come from Room only. |
| Ride-hailing: maps, GPS routes, driver search/profiles, fares, tipping | P3, P15 | No location, no maps, no third-party people. Journey-state pattern only. |
| Plant/flower commerce: catalogue purchasing, shipping, addresses, delivery tracking | P4 | Store sells motivation vouchers for real-life treats the user buys themselves; no shipping, no merchant fulfilment. |
| Nutrition, recipes, grocery lists, calories/protein/carbs tracking, meal plans | P10 | No food logging. Donut/tile patterns only, fed by quest data. |
| Community/social: follows, likes, comments, posts, trainer booking, leaderboards, rivals, multiplayer | P1, P9, P10, P15 | Single-player, offline, no social graph. Declined features stay declined. |
| Health metrics: heart rate, steps, calories, sleep, HRV, SpO2, temperature, weight, hydration, medical monitoring, pharma tracking, medical claims | P7, P8, P9, P10, P12, P13, P16 | No sensors, no Health Connect reads, no medical claims. Charts show XP/quests/coins only. |
| Combat, bosses-as-gameplay, loot boxes, skill trees, random draws, fictional inventory, games-as-rewards | P9, P11, P12 | Declined in standing rules (bosses/loot/skill trees/rivals/leaderboards declined; Boss/God are quest difficulty labels with formulas, not combat). |
| Device/vehicle/media integrations: Tesla, washing machine, VR headset, live sport, music, navigation, voice assistant | P12, P15 | No device integrations, no background device polling. Glanceable-tile pattern only. |
| Remote APIs, live AI/LLM coach, cloud sync, AI-model renderings | P9-10, P12, P16 | Coach and Life Intelligence are on-device, structured, labelled; no remote model is involved (About copy). |
| Desktop layouts: nav rails, wide tables, multi-column dashboards | P17, P18 | Phone-first; max content width 720dp centred (MainActivity). Patterns adapt to phone cards/lists. |
| Home-screen widgets | P15 | No widget host work in V39 scope; tiles live in-app on Home/Progress. |
| New illustration/art systems, mascot recolouring, anatomy repositioning | P9, P11 | Mascot PNGs are never tinted; V13 anatomy node positions/sizes are approved and unmoved. Existing art only. |

## §4 — Slice 1 handoff notes for the coordinator (see also the subagent report)

- **Version bump DONE in `app/build.gradle.kts` only:** `versionCode` 380 → 390,
  `versionName` `38.0.0-v38` → `39.0.0-v39`. (The task brief said "370→390";
  the V38 file already carried 380 — V37's code — so 390 is the correct next
  value either way.)
- **SettingsScreen About text NOT touched** (screen-slice owned):
  `SettingsScreen.kt:641` still reads "LifeQuest 38.0.0-v38 …". The owning
  slice must change it to `39.0.0-v39`.
- **No file under `feature/` edited; `LifeQuestV38` untouched; no zip made.**
  Changed: `app/build.gradle.kts`, `core/ui/Components.kt`,
  `core/ui/Motion.kt`. Added: `core/ui/LQDesignSystem.kt`,
  `core/ui/LQCharts.kt`, this matrix. `Theme.kt` audited, unchanged — no new
  tokens or hexes were needed. `V38_UPDATES.md` not edited.
- **Design-system API as built** (exact signatures; slices must call with
  NAMED arguments where noted): see Appendix A. Two documented deviations
  from the brief's literal signatures, both to preserve existing named-arg
  call sites: `LQMetricTile.icon` stays nullable-with-default and `caption`
  is retained as a `sublabel` alias; `LQEmptyState.icon` stays
  nullable-with-default; `LQConfirmDialog` keeps trailing
  `modifier`/`confirmEnabled` after the brief-ordered params. `LQMotion`
  lives in `LQDesignSystem.kt` (not `Motion.kt`) — one import for slices.
- **Deleted:** `CascadeEntrance` (Motion.kt) — grep proved zero call sites
  in code + tests; AUDIT_V32 had already flagged it dead. All other
  duplicated-looking helpers have call sites and are documented as legacy
  in the Motion.kt KDoc; none was deleted.
- **No new hexes, no new tests:** charts take pre-bucketed lists, so no pure
  bucketing logic was added and no existing test was weakened. Scanner:
  0 unbalanced files / 99 files. No build claimed (no Java/Android SDK).

## Appendix A — Design-system API as built (Slice 1, exact)

All in package `com.lifequest.app.core.ui`. Existing components live in
`Components.kt`; new ones in `LQDesignSystem.kt` / `LQCharts.kt`.

```kotlin
// Components.kt (V39-extended; call with NAMED arguments)
@Composable fun LQSectionHeader(title: String, subtitle: String? = null,
    actionLabel: String? = null, onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier)
@Composable fun LQMetricTile(icon: ImageVector? = null, label: String, value: String,
    sublabel: String? = null, accent: Color = LQColors.PrimaryViolet,
    onClick: (() -> Unit)? = null, caption: String? = null, modifier: Modifier = Modifier)
@Composable fun LQEmptyState(icon: ImageVector? = null, title: String, body: String,
    actionLabel: String? = null, onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier)
@Composable fun LQConfirmDialog(title: String, body: String, confirmLabel: String,
    onConfirm: () -> Unit, onDismiss: () -> Unit, dismissLabel: String = "Cancel",
    destructive: Boolean = false, modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true)

// LQDesignSystem.kt (new)
object LQMotion {
    val PressSpring: SpringSpec<Float>      // = LifeQuestMotion.SnappySpring
    val PopSpring: SpringSpec<Float>        // = DuolingoMotion.PopSpring
    fun fastTween(): TweenSpec<Float>       // 240 ms, FastOutSlowIn
    fun standardTween(): TweenSpec<Float>   // 320 ms, FastOutSlowIn
    fun staggerDelay(index: Int): Int       // 35 ms/index, capped 700 ms
}
@Composable fun LQChartShell(title: String, subtitle: String? = null,
    legend: List<Pair<String, Color>> = emptyList(), modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit)
@Composable fun LQProgressRing(progress: Float, label: String, sublabel: String? = null,
    accent: Color, size: Dp = 84.dp, modifier: Modifier = Modifier)
@Composable fun LQSheetShell(onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit)

// LQCharts.kt (new; all inputs caller-supplied, pre-bucketed; empty input draws nothing)
@Composable fun LQBarChart(values: List<Float>, labels: List<String>, colors: List<Color>,
    modifier: Modifier = Modifier, maxValue: Float? = null)
@Composable fun LQLineChart(points: List<Float>, labels: List<String>, accent: Color,
    modifier: Modifier = Modifier, showArea: Boolean = true)
@Composable fun LQDonutChart(segments: List<Pair<Float, Color>>, labels: List<String>,
    modifier: Modifier = Modifier)
```

Rules for slices: colours = `LQColors` tokens + `.copy(alpha)` / `darkenFill`
only; chart colours = field/rarity/quarter tokens only; spacing = `LQSpacing`
(4/8/12/16/24/32); radii 12/16/24/32 via existing components; typography =
`MaterialTheme` only; motion = `LQMotion` + `rememberReducedMotion` gating;
48dp minimum touch targets; icon + text status, never colour-only; empty data
→ `LQEmptyState` instead of a chart shell.
