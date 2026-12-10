# LifeQuest V32 — Audit Inventory (slice a: audit + design-system foundation)

**Scope of this document:** §1 (audit) of `LifeQuest_V31_PitchBlack_FilledUI_InteractiveCoach_Prompt.md`,
plus the design-system foundation (§3 tokens/components, §6 motion) that later slice agents build on.
**Base:** copy of LifeQuest V31, version already bumped to `320` / `32.0.0-v32` before this slice.
**Method:** every file under `app/src/main` was read or grep-inventoried on 2026-10-27 (static source review only —
this VM has no Java/Android SDK, so **nothing was compiled, run, or screenshot-tested**; see §I).
**File counts (verified by script, not from the brief):** 40 main `.kt` files (the brief said 50; 50 is the
total including 6 JVM tests + 4 instrumented tests), 129 rewards / 50 challenges in the asset JSONs
(re-counted: 129 rewards, 14 blank descriptions, 50 challenges — JSONs untouched).

**Hard invariants carried through this slice (none violated; see §I for how each was checked):**
offline-first, no `INTERNET` permission, no remote AI/accounts/analytics/ads/cloud, DB v10 with no migration,
no gameplay changes, quest worth hidden before completion (only the documented Home suggestion-card coin
preview exception), transactional/idempotent purchases via existing engines, detail-first buying,
camera-only evidence in private storage, all routes preserved, catalogue JSONs untouched, anatomy V13
field-node geometry + pre-coloured PNGs untouched, real rewards only.

---

## A. Route map & navigation (MainActivity.kt, 451 lines)

Routes (all preserved, `NavHost` in `LifeQuestNav`): `onboarding`, `home`, `quests`, `field/{fieldName}`,
`create`, `quest/{questId}`, `camera/{questId}/{kind}`, `cleared/{questId}`, `lost`, `challenges`, `store`,
`purchases`, `progress`, `goals`, `profile`, `settings`. Bottom bar (`StableBar`, routes home/quests/create/
store/progress, plus profile keeps the bar) is one stable 5-destination bar; child screens hide it and rely
on system Back + an in-screen back action. Gate: `GateState` Loading/ShowOnboarding/ShowHome/ShowError,
resolved off-main-thread with a bounded 15 s seed wait (`LifeQuestApp.SeedState` LOADING/READY/FAILED);
DB failure shows a distinct error + Retry screen, never misread as new-user. Deep links: `lq_route`
`quest/{id}` verified against the DB before navigating. `launchMode="singleTop"`, centred 720 dp max-width
content on wide screens. Startup also schedules the streak check, evidence cleanup, daily activities, and
`StatusRefresh` + reminder re-arming on a background thread.

**V32 foundation changes in MainActivity (canvas only):** status-bar and navigation-bar colours
`#07070B` → `#000000`; `StableBar` container colour `LQColors.Surface` → `LQColors.Canvas` (true black).
**Deliberately NOT changed here (navigation slice's work):** the Create FAB still uses a 3-stop violet
`Brush.linearGradient` + white ring, and the selected-item indicator is still violet at 0.25 alpha
(not a solid filled pill). Both are component fills, not canvas — flagged, not fixed, in this slice.

**Splash:** `themes.xml` `Theme.LifeQuest.Starting` background + icon background `#07070B` → `#000000`.
The native SplashScreen API + gate keep-condition are unchanged. `Theme.LifeQuest` itself (parent
`android:Theme.Material.Light.NoActionBar`) was not touched — the Compose theme covers content, but the
splash-to-first-frame handoff still needs a device check (already a V31 known issue; see §J).

---

## B. Screen-by-screen inventory

Legend — **Style problems** means problems against §3/§6 *as found in V31 code*; page slices fix them.
**Risk** = risk of changing the page's behaviour while restyling (High = engine/state coupling that must
not be touched; Medium = local state/dialogs; Low = mostly presentational).

| # | Page (file, lines) | Purpose (one line) | Key states | Style problems (V31) | Data source | Risk |
|---|---|---|---|---|---|---|
| 1 | Splash / gate (MainActivity + LifeQuestApp) | Resolve onboarding-vs-home vs DB-error, hold native splash | Loading (splash), ShowOnboarding, ShowHome, ShowError + Retry | Splash bg `#07070B` (fixed in this slice); gate error screen uses token bg (now black automatically) | `LifeQuestApp.seedState`, `player().get()`, `quests().hasAnyQuest()` | High — gate semantics are load-bearing; do not reorder |
| 2 | Onboarding (OnboardingScreen.kt, 440) | 4-step first-run setup, skippable, data-safe save | Steps 1–4, busy, save-error + Retry (values kept), skip-without-saving (distinct), step progress | Field/coach/window choices are `Box`+`clickable` chips with tint+border selection; no filled selected state; no `Role.Button` semantics | Room `withTransaction` (player + optional goal), `PersonalizationPrefs` (coach/time/window), committed flag via `commit()` in `lifequest_v29_prefs` | High — flag must only persist after Room+prefs success; failure must keep values |
| 3 | Home / Today (HomeScreen.kt, 869) | Dashboard: greeting, progress, next action, today's quests, coach, reminders | No-quests empty state, paused (Sanctuary) state, permission-denied reminder copy, daily-activity add/edit/delete dialogs, suggestion hide/dismiss | **Full-screen cosmic canvas** (violet/blue/pink gradients + stars) — removed in this slice; profile bubble + date pill + suggestion card gradient/border-led; tiny ✎/✕ `TextButton`s in daily activities | player, quests, abilities, goals, purchases, ledger, rewards, wishlist, challenges (all `collectAsState`); `BrainEngine` thoughts/suggestions; `DailyActivityPrefs` + schedulers | High — 8 Flows, suggestion logic, reminder permission flow, anatomy; do not recompute/animate large areas per value change |
| 4 | Create Quest (CreateQuestScreen.kt, 611) | Commit a quest: title/field/difficulty/time/duration/repeat/goal/notes/reminder → summary → Commit | Time-passed (CTA disabled), title error, overlap warning + next-free-slot chip, save-error, saving (isSaving), notification-permission ask-once | Field/difficulty/duration selectors mix gradient fills (selected) + tint+border (unselected); `FilterChip` defaults (outline-led); commitment summary + overlap warning are tint+border boxes; time picker in `AlertDialog` | player (streak), all quests (overlap), goals (linking), `Formulas` (recovery window, penalty display only) | High — hidden-worth rule, seriesId write (§G.6), edit/lock copy, reminder scheduling; `estXp` is computed but only the *penalty* is displayed — keep it that way |
| 5 | Quest Board (QuestBoardScreen.kt, 483) | All quests: date strip, search, filters, goals strip, timeline | Skeleton (gated, §G.5), stagger reveal, empty / search-no-results (single generic line), per-day counts | `screenGlow` canvas (now black automatically); `TimelineRow` cards are field-tint + 0.65 border + tint pills; filter chips are M3 `FilterChip` with per-status colours, selected label forced black (contrast varies); count bubble tint+border | quests, goals, challenges Flows; `CelebrationMode` | Medium — filter/date state is local; keep Goals strip + Routines filter; skeleton/stagger gating must survive |
| 6 | Quest Detail (QuestDetailScreen.kt, 547) | One quest: status, schedule, subtasks, proof, focus, primary action, edit/delete | Loading (`quest == null`), deadline transitions (UPCOMING/ACTIVE → PENDING → DEAD on view), camera-result handling, finishing guard, delete confirm, message line | No root background (transparent → scaffold; now black automatically); hero/status area + proof cards tint+border-led; `FocusBattleRing` + `OverdriveActionButton` gradient fills (fixed at shared-component level in this slice) | `observeById`, goals, player; `ProgressionEngine.completeQuest` (transactional); camera result via `savedStateHandle` (`start|path` / `end|path`), file validated on disk before any mutation | High — completion is idempotent in the engine; UI must keep the `finishing` guard, consume the camera result exactly once, never mutate state from the camera screen |
| 7 | Camera (CameraScreen.kt, 500) | CameraX evidence capture: preview, capture, review, Use/Retake/Cancel | Permission granted / denied / permanently-denied (+ settings action + re-check), camera-unavailable error, storage error, capture error, review state, flash only if supported | Non-preview areas use token bg (now black automatically); controls are mostly solid buttons already; overlay labels need checking at large font scale | CameraX Preview + ImageCapture → temp file → rename into private `filesDir/evidence/`; result returned only on "Use this photo"; cancel mutates nothing | High — private-storage + rotation + partial-file cleanup semantics; no gallery, no upload; preview imagery itself is exempt from the black-canvas rule |
| 8 | Quest Cleared (QuestClearedScreen.kt, 407) | Result: "Quest Cleared", XP/coins, level progress, smart-treat picks, level-up takeover | Staged reveal (5 stages, tap-to-skip), OFF/CALM/system-reduced-motion paths, level-up takeover (skippable), bought-message, purchase confirm dialog | Finale card used `GlassQuestCard` (now filled neutral automatically); staged reveal + burst Canvas are FULL-mode only; treat picks are detail-first via `RewardDetailSheet` | quest, player, wishlist, all quests, rewards, purchases; `BrainEngine.recommendActivitiesForPlayer`; `PurchaseEngine.buyVoucher` via confirmation only | High — awards already committed by `ProgressionEngine` before navigation; `oldLevel` is derived from `lifetimeXp - xpAwarded`; never re-award here; price path duplicate (§G.2) |
| 9 | Store (StoreScreen.kt, 1205) | Browse/buy real rewards: Discover shelves, search/browse, wishlist, Exchange, Season, Forge, Memory Album | Discover vs Browse modes, weekend special (Sat/Sun only), empty-search state, purchase confirm dialog + result message, detail sheet, dismissible concierge picks | Shelf cards (`TreatTile`/`ConciergeTile`/`DreamCard`/`FeaturedCard`/`WeekendCard`) use rarity-gradient icon tiles + tint/border cards; `SectionTitle` pills are tint+border; `FilterChip2` is a `Box`+`clickable` with **no chip semantics** (§G.4); sort `DropdownMenu` | rewards, player, quests, ledger, purchases, wishlist Flows; `StoreEconomy` (filter/sort/dedup/weekend price); `BrainEngine.conciergePicks`; `PurchaseEngine` | High — detail-first everywhere, weekend price revalidation, double-tap/in-flight guards, wishlist + dismiss prefs; pricing must stay in engines |
| 10 | Reward Detail (RewardDetail.kt, 294) | Detail-first sheet for any reward + voucher detail sheet + feedback chips | Locked / unaffordable (progress + shortfall) / available; buy CTA disabled with reason; voucher mode (redeemed/expiry); feedback rating dialog state | Rarity-gradient icon tile + tint/border rarity pill + red-tint weekend pill; sheet container colour comes from the M3 scheme (now neutral via tokens — see §E) | `StoreEconomy.priceOf` + weekend override passed in by Store; `displayDescription` fallback for the 14 blank descriptions (never invent copy) | High — the sheet is the ONLY buy entry point; `onBuy(price)` must carry the shown price for revalidation; cooldown/energy are recommendation signals only and must stay hidden |
| 11 | Purchases / Wallet (PurchasesScreen.kt, 477) | Voucher wallet + history + taste summary | Tabs Ready/Enjoyed/Expired with counts, search + rarity filter + favourites-only, empty-tab states, enjoy-confirm dialog, feedback dialog (partial answers save), 60 s `now` ticker | `screenGlow` canvas (now black automatically); voucher cards tint+border-led with gradient rarity tiles; tab/filter chips are custom boxes (check semantics) | purchases, rewards; `StoreEconomy.classify` (exact Ready/Enjoyed/Expired boundaries); `PurchaseEngine.markEnjoyed` (re-reads row in transaction); favourite ids in `CelebrationPrefs` prefs | Medium — expiry boundaries are exact (at-expiry = Ready); enjoy must be transactional + double-tap safe; feedback writes update only the answered field |
| 12 | Progress (ProgressScreen.kt, 708) | Analytics: period view, charts, heatmaps, calendar, recap, On This Day | Period WEEK/MONTH/3M/YEAR, empty-data behaviour needs verification (no dedicated empty state found in the source pass), selected-day inspect, month navigation | `screenGlow` canvas (now black automatically); chart containers tint+border; period chips are custom (check filled selection); **364-cell heatmap cost** (§G.3); month calendar cells + donut/trend Canvases | player, quests, ledger, goals; `BrainEngine` progress thought + `computeWeeklyReview`; `CelebrationMode` feeds the heatmap today-cell pop | Medium — analytics values must not change; heatmap/calendar performance fix must not change counts, colours-as-data, or the selected-day readout |
| 13 | Goals (GoalsScreen.kt, 358) | Create/track long-term goals; +10% boost for linked-field quests | No-goals state, date-picker dialog, field-cap behaviour (chips), delete confirm, overdue/urgent states, no-matching-field quests state | Gold tint+border boost banner + deadline box; field chips are `Box`+`clickable` with fill-when-selected already (good pattern — standardise on `LQFieldChip` semantics); goal cards tint+border with a gradient progress header | goals, quests; deadline = today + days (or picked date → days); progress = linked-field completions vs target | Medium — date logic + boost rule are load-bearing; deletion stays confirmed; do not show boost where it does not apply |
| 14 | Field Detail (FieldDetailScreen.kt, 171) | One field: ability score/level, stats, quest lists | Empty-field state (single line + no direct create action), open/done/dead sections | `screenGlow` canvas (now black automatically); hero card is a 3-stop field-colour→`DeepBlue` gradient + gradient icon circle; stat bubbles tint-led | quests + abilities filtered by field; `QuestCard` (now filled neutral automatically) | Low — presentational except navigation to quest detail; empty state needs a real create-in-field action if navigation supports it |
| 15 | Lost / Recovery (LostScreen.kt, 468) | Recovery: pending quests, risk summary, challenges shortcut, Aegis shield rescue, dead history | Empty-recovery state, urgent banner (soonest deadline), shield count 0 vs >0, challenge message line, 7-day strip | `screenGlow` canvas (now black automatically); red gradient urgent banner; repeated `HazardStrip` decorations; recovery bubbles tint+border; shield rescue is a `TextButton` (small target — needs a filled action) | PENDING + DEAD quests (`observeByStatus`), all quests, challenges; `StatusRefresh.completeChallenge`; shield count in `CelebrationPrefs` prefs; rescue re-reads the quest before spending a shield | High — shield spend + challenge completion are transactional; rescue must not double-spend or reset a window on an already-rescued quest; language must stay direct, non-shaming |
| 16 | Challenges (ChallengesScreen.kt, 123) | Owed challenges first, "I did it", cleared history | Empty (nothing owed), success/error message line, cleared list | `screenGlow` canvas (now black automatically); challenge cards tint+border; "I did it" is already a solid green filled button (good) | `ChallengeEntity` Flow; `StatusRefresh.completeChallenge` (atomic, ledger row, duplicate-proof) | Medium — **difficulty/duration never shown** (§G.1: dropped on load, no fields exist to display); no busy state on "I did it" — double-tap safety comes from the engine, message must reflect the typed result |
| 17 | Profile (ProfileScreen.kt, 672) | Identity/progress header, anatomy scanner, radar, abilities, badges, roadmap, tools, notifications, save | Save success/error message (see §J: **save has no failure path**), notification test message, pause/shield chips state, badge earned/locked | `screenGlow` canvas (now black automatically); `BiometricAnatomyScanner` perpetual breathing + scanline + radial aura (not gated — §F); badge tiles gradient-led; Tools are `Text`+`clickable` rows (48dp+ targets, but no button semantics) | player, quests, abilities, purchases; `BrainEngine.profileThought`; badge computation from quests/player (local) | Medium — anatomy PNGs untouched; scanner motion must degrade to a static, still-understandable display under reduced motion; profile save needs a real failure path (deferred, §J) |
| 18 | Settings (SettingsScreen.kt, 652) | Preferences, personalization, notifications, accessibility/motion, privacy/data, about, danger zone | Save messages (personal), permission status + enable flow, quiet-window/hour pickers, photo-delete result, two-step wipe confirm + wipe-running + failed-step + Retry | Token bg (now black automatically); option rows are `Box`+`clickable` with tint+border selection; toggles are M3 `Switch` (good); destructive actions are outline buttons with red text (must become filled destructive in dialog/confirm flow) | player; `V29Prefs`, `PersonalizationPrefs`, `NotificationPrefs`, `CelebrationPrefs`; 11-step wipe (deleteAll across DAOs + prefs + evidence, with per-step reporting) | High — wipe is destructive and must stay 2-step + truthful; reminder-window semantics (quiet = complement; quest alerts always fire) must not change; permission is asked once, contextually, never at launch |
| 19 | Dialogs / sheets / menus (all screens) | Confirmations, pickers, detail sheets, dropdowns | See §E | 12 `AlertDialog`s with inconsistent button styles (mostly `TextButton`s, some red-text confirms); 2 `ModalBottomSheet`s in RewardDetail.kt; `DropdownMenu`s in Store + Settings hour picker | — | Medium — one consistent dialog/sheet system (`LQConfirmDialog`/`LQBottomSheet`) must not change any dialog's commit semantics; Back/outside-tap must never commit/spend/delete |
| 20 | Navigation / system bars | Bottom bar, scaffold, insets, splash handoff | Bar visible only on BAR_ROUTES; deep-link fallback to home | Bar container now black (this slice); FAB gradient + indicator alpha remain (see §A) | — | Medium — `popUpTo("home")` + `launchSingleTop` behaviour must be preserved exactly |

**Cross-cutting observations (all verified in source):**

- **Hidden worth:** Create computes `estXp` (CreateQuestScreen.kt:160) but displays only the penalty
  (`SummaryRow("Penalty if missed", …)`, :416) — no XP/coin estimate is shown before commit. Board shows
  awarded XP only for COMPLETED quests and the penalty for DEAD ones. The Home suggestion-card coin preview
  (`Formulas.taskCoins`, HomeScreen.kt:650) is the documented exception; the Home slice must confirm the
  preview wording stays the only pre-completion worth shown.
- **Coach (static today):** `CoachThought` renders one `BrainEngine` string per surface (Home thought-of-day,
  Progress weekly review, Profile, Lost, Cleared, Store). `BrainEngine` is local rule/scoring + templates
  over on-device data — no freeform chat, no feedback loop, no intent routing exists yet. Slice (b) builds
  the interactive coach on `BrainEngine` + prefs; this slice only provides the filled shell (`LQCoachPanel`).
- **Coach style / time range are real:** `PersonalizationPrefs` (coach style DIRECT/MINIMAL transforms in
  `BrainEngine.styleThought`, time-range centre reorders Home suggestions, reminder window sets the quiet
  complement). Do not regress these when restyling the Settings/Onboarding option rows.
- **Evidence:** camera-only, private `filesDir/evidence/`, auto-delete 30 days after COMPLETED settlement;
  DEAD-quest evidence is never auto-cleaned (no settlement timestamp, schema frozen) — privacy copy already
  states this; do not "fix" it with a migration.
- **No loading states on most pages:** Room Flows start with `emptyList()`/`null`, so most screens render
  their empty state briefly on first load. Only QuestBoard has a skeleton and QuestDetail a "Loading quest…"
  line. Page slices should use `LQLoadingState`/`LQEmptyState`/`LQErrorState` where a real loading/error
  distinction exists, and must not invent a spinner for Flow-backed lists that have no error channel.

---

## C. Shared-component inventory (core/ui)

| Component (file) | V31 behaviour | V32 foundation change (this slice) | Page-slice follow-up |
|---|---|---|---|
| `LQColors` / `LifeQuestTheme` (Theme.kt) | `#07070B` bg, tinted surfaces, malformed `Gold` (`0xFFC94D`, transparent, 0 callers) | Canvas `#000000`; neutral `#101010`/`#171717`/`#1F1F1F`; neutral text secondary; `Gold` corrected to opaque `#FFFFC94D`; `contrastOn()` + `darkenFill()` helpers; scheme containers/outline set to monochrome | Route every page through tokens; delete page-level raw hex as pages migrate |
| `screenGlow()` (Components.kt) | Vertical gradient from `#241254` | **Flat black** (two identical `Canvas` stops), signature kept — all 10 call sites silently black | Replace call sites with `background(LQColors.Canvas)` when pages are touched; then delete the shim only if no call site remains |
| `StatusChip(status)` + `StatusChip(label, iconText, color)` (Components.kt) | 14–15% tint bg + coloured text + border | Full solid darkened fill + white text + icon; border removed; first overload gains `modifier: Modifier = Modifier` (default only) | None — both overloads are now filled; pages must not re-tint them |
| `QuestCard` (Components.kt) | Field-tint card + 0.85-alpha border + tinted icon bubble | Neutral `#101010` card, solid 5 dp field bar, solid field icon badge with contrast icon | None for the card itself; `TimelineRow` (QuestBoard) is a separate local card and still needs the same treatment |
| `Bubble` (Components.kt) | Scheme surface card | Now explicitly `LQColors.Surface` | None |
| `CoachThought` (Components.kt) | Violet tint + violet border | Filled neutral `SurfaceRaised`, no border; label now primary text | Interactive coach uses `LQCoachPanel`; text-only sites keep this |
| `GlassQuestCard` (Components.kt) | Glass tint + gradient rim/bg + 10 dp elevation + optional perpetual shimmer | Filled neutral `SurfaceRaised`, 0 elevation, no gradient, no shimmer; `accentColor`/`isRare` kept for compile only and no longer affect the surface | Cleared finale card is fixed automatically; no other call sites |
| `AbilityRadarPolygon` (Components.kt) | White 3% bg + violet border + radial-gradient polygon | Neutral `Surface` container, no border, flat 25% violet polygon fill; rings/spokes/vertices (data-ink) unchanged | None |
| `UniformRowBlock` / `UniformStatTile` / `UniformCarouselTile` / `UniformGridTile` (Components.kt) | Accent-tint bg (10–14%) + 0.5–0.9-alpha accent borders | Filled neutral `SurfaceRaised`, no borders; geometry/heights/slots unchanged; `accentColor` survives only as label/meta text accent | Store/Home/Progress/Lost/Cleared/Profile keep their layouts; check icon-badge contrast (badge is now `SurfaceOverlay`) |
| `NeonProgressBar` (Components.kt) | Gradient fill + radial spark | Flat solid fill, no spark; signature/defaults unchanged | None |
| `AnatomyStage` (Components.kt) | V13 field-node geometry, pre-coloured PNGs, health-climb fill, particle/smoke/scanline Canvas | **UNTOUCHED** (geometry + PNGs + health fill). Its radial glows/particles are scene content, not page canvas | Home slice: gate idle particle/scanline motion under reduced motion; never tint a transparent cutout; never move nodes |
| `BiometricAnatomyScanner` (Components.kt) | Perpetual breathing + scanline + radial aura (Profile hero) | **UNTOUCHED** in this slice | Profile slice: render a static frame when reduced motion / celebration OFF; keep status→drawable mapping (OPTIMAL/CAUTION/CRITICAL) |
| `ScreenHeadline` / `HeadlineKind` (Components.kt) | Per-page font-family/weight/letterspacing | Untouched (typography only, no canvas/fill role) | Page slices may unify headline voice; do not break the enum (call sites everywhere) |
| `LQSectionHeader`, `LQSpacing` (Components.kt) | Section title + subtitle; spacing/radius tokens | Untouched | Use `LQSpacing` consistently on migrated pages |
| `fieldColor` / `fieldIcon` / `categoryColor` / `rewardIconFor` / `difficultyIcon` / `statusIcon` (Icons.kt) | Semantic field/category colours + Material icon mapping | **UNTOUCHED** (data-ink; filled components consume them via `contrastOn`/`darkenFill`) | Never use these colours as page canvas or outline-only treatments |
| `Motion` / `LifeQuestMotion` / `CascadeEntrance` / `holographicShimmer` (Motion.kt) | 320 ms enter; 45 ms stagger / 380 ms / 48 dp rise; ungated shimmer | Enter 240 ms (in 180–280 band), exit 200 ms; stagger 30 ms / 260 ms / 24 dp, no bounce; `holographicShimmer(enabled = true)` — disabled creates no transition; new `Motion.ENTER_MS/EXIT_MS/TRANSITION_*` + `rememberReducedMotion()` | Gate every idle/perpetual animation on `rememberReducedMotion()`; prefer no entrance animation on long lists |
| `CelebrationPrefs` / `CelebrationMode` / `rememberCelebrationMode` (Motion.kt) | FULL/CALM/OFF in `lifequest_prefs`; shields, pause, favourites | **UNTOUCHED** (prefs must survive) | Coach slice may add feedback prefs only in SharedPreferences, never Room |
| Celebrations.kt (`CheckmarkPop`, `GhostXpBar`, `ConfettiBurst`, `LevelUpTakeover`, `FlipCard`, `FlamePulse`, `ClaimRippleRing`, `staggerInModifier`, `ShimmerRow`, `pressScaleValue`, `clickableNoRipple`, `bounceClick`, `OverdriveActionButton`, `FocusBattleRing`, `QuestClearedCelebrationOverlay`, `CountUpText`, `FlyingGain`) | Mixed gradients (XP bar rainbow, checkmark radial, overdrive gradients, focus-ring tint+border) | `GhostXpBar` solid violet; `CheckmarkPop` solid fill; `OverdriveActionButton` solid darkened base + solid charge fill, no border/gradient; `FocusBattleRing` neutral `SurfaceRaised`, no border; `ShimmerRow(showShimmer = true)` — false hides the sweep. Everything else (transient celebrations, press feedback, `bounceClick`, flip/ripple) untouched, signatures kept | Cleared slice: confirm the celebration is one, skippable, and honours OFF/CALM + system animator-off (already handled in Cleared via `isSystemAnimationOff`); `LevelUpTakeover` badge gradient + rotating rays remain — rays are FULL-only and transient, but the infinite transition is still created in CALM/OFF; fix there if touched |
| `V29Prefs` / `Haptics` / `isSystemAnimationOff` (V29Prefs.kt) | Haptics toggle, onboarding flag, dismissed concierge ids, animator-scale check | Untouched | — |
| `PersonalizationPrefs` (PersonalizationPrefs.kt) | Coach style / time range / reminder window, `lifequest_v31_prefs` | Untouched | — |

**New in this slice (all in Components.kt, all token-routed, no raw hex):** see §H.

---

## D. Canvas / gradient inventory (every full-screen or Brush site, with disposition)

**Canvas-level (fixed in this slice):**
- `screenGlow()` — 10 call sites: CreateQuestScreen:163, PurchasesScreen:135, StoreScreen:289,
  ProgressScreen:95, LostScreen:91, ChallengesScreen:61, QuestBoardScreen:171, GoalsScreen:99,
  ProfileScreen:127, FieldDetailScreen:78. All now flat black via the shim. (QuestDetail/Cleared roots
  have no background and inherit the scaffold black; Settings/Camera/Onboarding use the `Background`
  token, now black.)
- `HomeScreen.CosmicBackground()` — the only other full-screen canvas gradient (vertical `#0A0620`→
  `#160B38`→`#050508` + 3 radial nebula glows + 130 stars). **Neutralised in this slice** (single private
  function, single call site): now draws only `LQColors.Canvas`. This is the slice's only page-file
  touch, required by §3.1; all other Home styling is the Home slice's work.
- Scaffold/Box backgrounds in MainActivity (`LQColors.Background`) — black automatically via the token.
- System bars (MainActivity) + splash (themes.xml) — set to `#000000` explicitly in this slice.
- Bottom-navigation container — `LQColors.Canvas` explicitly in this slice.

**Component-level Brush sites remaining in shared files (NOT page canvas — intentionally kept, flagged):**
- `AnatomyStage` radial glows, smoke, particles, scanline, ground ridge (Components.kt) — anatomy scene.
- Field-node radial fill (Components.kt, 46 dp node) — scene/icon fill, not canvas.
- `BiometricAnatomyScanner` radial aura + scanline (Components.kt) — Profile hero scene.
- `holographicShimmer` linear sweep (Motion.kt) — now gated, zero call sites.
- `ShimmerRow` sweep (Celebrations.kt) — gated by `showShimmer`, one call site (QuestBoard, already
  celebration-gated).
- `LevelUpTakeover` badge gradient (Celebrations.kt) — 120 dp focal badge, transient overlay.

**Page-level Brush sites remaining (page slices must convert to solid fills; none is a page canvas
except where noted — each is a card/tile/banner fill):** Home profile bubble + 2 gradient pills
(HomeScreen:210/511/645); Create field/difficulty selected gradients (:308/:333); Purchases + Store +
RewardDetail rarity icon tiles — same `rc → rc 0.35 → Black` gradient in 7 places
(PurchasesScreen:422; StoreScreen:803/879/952/991; RewardDetail:98/204); Lost red urgent banner (:108)
+ field gradient (:433); Goals gold→violet header (:264); Profile violet→DeepBlue header (:148) + badge
gradients (:367–368, one of which is a solid-colour gradient — both stops `SurfaceRaised`); FieldDetail
hero + icon gradients (:94/:102); MainActivity Create FAB (:129). `LQColors.DeepBlue` now resolves to
neutral `#101010`, so the two gradients that end in it are already less tinted than in V31.

**Other canvas-adjacent decoration left for page slices:** `HazardStrip` (Lost, repeated decorative
strip), `CosmicBackground` callers (none left), anatomy particles (see above), `QuestClearedScreen`
FULL-mode burst Canvas (transient celebration over black — not a canvas tint).

---

## E. Dialogs, sheets, menus inventory

- **AlertDialog (12):** Home delete-activity + add/edit-activity (2); Create time picker (1);
  QuestDetail delete-confirm (1); Cleared purchase-confirm (1); Store confirm-purchase + season/forge
  confirms (2); Purchases enjoy-confirm + feedback (2, one is the feedback dialog); Goals delete (1);
  Settings wipe warn + wipe final (2). Styles are inconsistent: mostly `TextButton`s, destructive
  actions as red text, no shared container colour (M3 default → now neutral via the scheme, but the
  button treatment still varies). **Rule for page slices:** migrate to `LQConfirmDialog`; never change
  what a dialog commits; Back/outside-tap dismisses without committing.
- **ModalBottomSheet (2, both in RewardDetail.kt):** `RewardDetailSheet` (every reward card → details
  first → Buy only inside) and `VoucherDetailSheet` (purchases history). Both hold their own
  `rememberModalBottomSheetState(skipPartiallyExpanded = true)`. **Do not** replace them with the new
  `LQBottomSheet` wrapper without preserving the sheet-state behaviour; `LQBottomSheet` is for new
  sheets (coach sheet, etc.). Sheet containers now resolve to neutral via the colour scheme; the
  Store slice should still route sheet chrome through `LQSheetHeader`.
- **DropdownMenu:** Store sort menu; Settings hour pickers + celebration-mode picker. Keep M3 menus;
  ensure the selected value is a filled state, not colour-alone.
- **Pickers:** Create `TimePicker` in dialog; Goals `DatePickerDialog`. Keep; ensure the picked value
  is shown as filled text, not only in the picker.

---

## F. Motion inventory (§6)

| Animation | Location | V31 behaviour | V32 disposition |
|---|---|---|---|
| Screen enter/exit | `LifeQuestMotion` (NavHost transitions) | 320 ms enter (fade+rise+scale), 200 ms exit | **240/200 ms** (in band); springs unchanged |
| List cascade | `CascadeEntrance` (zero call sites in main — dead API) + `staggerInModifier` (QuestBoard rows, capped ~1 s) | 45 ms stagger, 380 ms, 48 dp rise, bouncy spring | Cascade defaults calmed (30/260/24 dp, no bounce); `staggerInModifier` unchanged (250 ms, cap 600 ms, CALM/OFF-aware) — QuestBoard slice decides whether to keep it; consider deleting `CascadeEntrance` in a cleanup slice if it stays unused |
| Skeleton shimmer | `ShimmerRow` (QuestBoard only) | Infinite sweep, gated only by `mode != OFF` + 1.2 s timers | `showShimmer` flag added; call-site gating (mode + timers) unchanged; system reduced-motion is NOT yet honoured — QuestBoard slice must add `rememberReducedMotion()` to the gate |
| Holographic shimmer | `holographicShimmer` | Ungated infinite transition | `enabled` flag added; **zero call sites** (GlassQuestCard stopped calling it) — do not reintroduce for page chrome |
| Press feedback | `bounceClick` (anatomy nodes, GlassQuestCard, Home bubble), `pressScaleValue` (Cleared buttons), `OverdriveActionButton` scale | Subtle scale/tilt + haptic, 140–150 ms | Unchanged (subtle + immediate, §6-compliant); `bounceClick` still tilts — do not stack a second bounce on the same control |
| Celebrations | Cleared burst/stages, `ConfettiBurst`, `QuestClearedCelebrationOverlay`, `LevelUpTakeover`, `CheckmarkPop`, `GhostXpBar`, `CountUpText`, `FlyingGain`, `FlamePulse`, `ClaimRippleRing`, `FlipCard` | FULL-only or CALM/OFF-aware; Cleared additionally forces OFF when the system animator scale is 0 | Fills flattened where noted (§C); timing/branching untouched — exactly one skippable celebration per clear; never delay navigation for an effect |
| Idle/perpetual | `AnatomyStage` 14 s energy loop (particles/smoke/scanline/pulsing dots), `BiometricAnatomyScanner` breathing + scanline, `FocusBattleRing` pulse (only while running), Purchases 60 s ticker (data, not animation) | Run forever while composed | **NOT gated in this slice.** Home/Profile slices must gate on `rememberReducedMotion()` (new helper) and keep a static, understandable frame when off. The ticker is a data refresh, not motion — leave it |
| Reduced motion today | `isSystemAnimationOff` (animator scale 0) used in Cleared only; `CelebrationMode.OFF` honoured in QuestBoard/Cleared/Progress pop | Partial | New `rememberReducedMotion()` (animator-off OR celebration-OFF) is the single helper page slices should use; filled states must read correctly with motion off everywhere |

---

## G. The six V31 P2 items — verified against THIS exact code (none fixed here, per the brief)

### G.1 Challenge difficulty/duration dropped on load — STILL APPLIES (full)
- The catalogue `assets/challenges_catalog.json` has 50 rows; **every row carries `difficulty` (int 1–3:
  7×1, 34×2, 9×3) and `duration` (string, e.g. `"5–10 min"`, `"25 min"`, `"3 × 2–5 min in a day"`)**.
- `ChallengeDef` (StatusRefresh.kt:16–19) has only `id, title, field, instructions, completion, coins` —
  no difficulty/duration fields. `ChallengeCatalog.load()` (:23–35) reads `id/title/field/instructions/
  completion/coins` only (`o.optInt("coins", 25)`); difficulty/duration are never read.
- `ChallengeEntity` (Entities.kt:132–145) has no difficulty/duration columns, and
  `assignChallengeForDeadQuest` (:92–110) copies only the six fields into the row.
- `ChallengesScreen.kt` therefore cannot show difficulty/duration, and shows neither (it shows field +
  coins + instructions + completion only). LostScreen's challenge shortcut likewise shows title/coins.
- **Fix shape (for the Challenges/Lost slice, NOT this slice):** adding the fields needs a Room schema
  change — forbidden in V32 (DB stays v10, no migration). The honest options are: (a) leave the fields
  dropped and record that the catalogue data is inert; or (b) surface difficulty/duration by re-reading
  the catalogue JSON at display time keyed by `challengeId` (no schema change, but a second source of
  truth that must handle a missing/renamed id). **Never invent values** — if the JSON lookup misses,
  show nothing. Do not add Room columns in V32.

### G.2 Redundant price paths — STILL APPLIES, in narrowed form (same value today, plus one wrong display)
- Authoritative path: `StoreEconomy.priceOf()` = `Formulas.rewardPrice(basePrice, rarity, 0)` (static
  pricing; demand input is never fed real history). `weekendPrice()` is the only override (−20%).
  Store, RewardDetail, and PurchaseEngine all use it correctly, including the shown-vs-current
  revalidation in `PurchaseEngine` and `StoreEconomy.validatePurchase`.
- Redundant recomputations of the identical formula (same inputs, same result today — drift risk only):
  `BrainEngine.priceOfReward()` (Brain.kt:727, private duplicate used throughout recommendation
  scoring/sorting), `HomeScreen` (:582/:586), `QuestClearedScreen.buyPick` (:129), `:316`, `:378`
  (the last is the known-issue F-P2-03 case). `RewardEngine.dailyDynamic` (Engines.kt:128/132) sorts by
  raw `basePrice`, not final price — ordering only, not a displayed price.
- **One actually wrong display (currently dead code):** `BrainEngine.storePickLine()` (Brain.kt:195–204)
  prints `"for ${pick.basePrice} coins"` — the raw base price, not the rarity-multiplied final price.
  It has **zero call sites** in this tree (verified by grep), so the wrong price never surfaces today —
  but if the Coach slice wires it up, the user would see a price lower than the Store charges. Fix it
  (route through `StoreEconomy.priceOf`) or delete it before any use.
- **Fix shape:** route every price computation through `StoreEconomy.priceOf()` (and `weekendPrice()`
  for the weekend special); delete `priceOfReward`; fix `storePickLine` to use the final price.
  No gameplay change — static pricing and the weekend override stay exactly as shipped.

### G.3 Composable heatmap cost — STILL APPLIES
- `V23YearHeatmap` (ProgressScreen.kt:452–505) composes **all 364 day cells eagerly**: a horizontally
  scrolling `Row` of 52 `Column`s × 7 `Box`es (14 dp cells), **not** a lazy container. Every cell
  allocates `remember { Animatable(1f) }` + `LaunchedEffect(n)` (364 animatables/effects; only the
  today-cell does work, and only in FULL mode when its count changes). `counts`/`xpByDay` are built by
  two separate `groupBy` passes over the completed list on every recomposition (no `remember`).
- The V6 `MonthCalendar` (:613+) composes ≤42 cells per month — small; the year heatmap is the cost.
- **Fix shape (Progress slice):** single `Canvas` draw for the 364 cells (tap handling via hit-testing),
  or a lazy week-strip, with the counts map `remember`ed; keep the exact counts, the violet→pink
  thresholds (0/1/2/≤4/>4), the today-cell pop in FULL mode only, and the selected-day readout text.
  Do not change analytics values. No device measurement exists — do not claim a performance win
  without one.

### G.4 Chip semantics — STILL APPLIES (mixed: some chips are fine, the custom ones are not)
- **Fine:** M3 `FilterChip` in Create (day/repeat/reminder) and QuestBoard (status filters) — real
  toggle semantics from Material. (Their *visuals* are still outline-led / forced-black-label and need
  the filled treatment; semantics are not the problem there.)
- **Broken:** `FilterChip2` (StoreScreen.kt:734) — a `Box` + `clickable` + `Text`, no `Role`, no
  `stateDescription`, no `contentDescription`. TalkBack announces a generic clickable; selected state
  is invisible to assistive tech. Same pattern in: Onboarding field/coach/window option rows
  (`Box`+`clickable`, OnboardingScreen.kt:232/280/298/323/341), Goals field chips (:189), Profile
  pause/celebration chips (ProfileScreen.kt:612+), Settings option rows, Lost/Progress custom pills,
  and both `StatusChip` overloads (plain `Row`s — now visually filled, still semantically plain).
  This matches known issue F-P2-08 (which also names the 11 sp captions + TalkBack order).
- **Fix shape (page slices, using this slice's components):** replace custom clickable boxes with
  `LQFilledChip` / `LQFieldChip` (both carry `Role.Button` + `Selected`/`Not selected`
  stateDescription) or M3 `FilterChip` with filled colours; keep `StatusChip` as a non-interactive
  badge (no click semantics needed) but ensure its surrounding card announces the status in text.
  Minimum touch targets (48 dp) must be checked per chip — several current pills are ~30 dp tall.

### G.5 Shimmer gating — PARTLY APPLIES (skeleton gated; shimmer API was not)
- **Gated:** `showSkeleton` (QuestBoardScreen.kt:141) requires `mode != CelebrationMode.OFF`,
  `!skeletonDone`, and an empty quest list; `skeletonDone` flips after 1.2 s or as soon as quests
  arrive. `ShimmerRow` therefore never shows in OFF mode and never shows over real data.
- **Not gated (was):** `holographicShimmer` (Motion.kt) ran an unbounded `rememberInfiniteTransition`
  with no celebration-mode or reduced-motion gate (known issue F-P2-09) — but its only caller was
  `GlassQuestCard(isRare = true)`, and the sole `GlassQuestCard` call site (Cleared) passes
  `isRare = false`, so **no shimmer was actually running in V31 either**. This slice adds the
  `enabled` gate and removes the GlassQuestCard call entirely, so the risk is now closed at the API
  level. `ShimmerRow`'s own infinite transition still exists (it now only *draws* the sweep when
  `showShimmer` is true); true gating must happen at the call site — QuestBoard must add the
  reduced-motion check (`rememberReducedMotion()`) to `showSkeleton`.
- **Fix shape:** QuestBoard adds reduced-motion to the skeleton gate; no other page composes a
  shimmer. Do not add shimmer anywhere else.

### G.6 Swallowed seriesId write — STILL APPLIES (narrowed: silent failure, mitigated fallback)
- CreateQuestScreen.kt:539–547: after inserting a recurring quest, the code re-reads it
  (`getById(id)`) and writes `seriesId = id` in a **separate, non-transactional** update wrapped in
  `catch (_: Exception) { }` — **every failure is swallowed silently**: no message, no retry, no log.
  A crash or DB error between insert and update leaves `seriesId = 0` on the chain head with the user
  unaware.
- Mitigation that already exists: `RecurringEngine.spawnNext` (Engines.kt:208/220) uses the
  *effective* series (`seriesId` if non-zero, else the quest's own `id`) and stamps spawned copies
  with it, so the chain mostly survives — but the head row itself keeps `0`, and dedup identity can
  differ in edge cases (the head row never matches its own copies' `seriesId`), exactly as known
  issue F-P2-13 states. The `seriesId` column itself was added by the v9→v10 migration
  (LifeQuestDb.kt:59, `ALTER TABLE … DEFAULT 0`); DB stays v10, so no schema remedy is available.
- **Fix shape (Create slice):** surface the failure (message + Retry that re-attempts only the
  `seriesId` update, or a single-transaction insert path if the DAO allows it without a schema
  change — e.g. insert with `seriesId` set from a reserved id is NOT possible with `autoGenerate`,
  so the two-step write stays; what must change is the silence). Do not change `spawnNext`'s
  fallback semantics without a test — `RecurringEngineTest` covers the current behaviour.

---

## H. What slice (a) changed — files, tokens, and new APIs

### Files changed (8; no other files touched)

| File | Change |
|---|---|
| `core/ui/Theme.kt` | Tokens neutralised (see token table); `Gold` corrected; `contrastOn()` + `darkenFill()` added; colour scheme containers/outline set to monochrome. All token names + `LifeQuestTheme` signature unchanged. |
| `core/ui/Components.kt` | `screenGlow()` → flat black (signature kept); `StatusChip` ×2 → solid fills; `QuestCard` → neutral filled; `Bubble` → token surface; `CoachThought` → neutral shell; `GlassQuestCard` → filled neutral, shimmer removed; `AbilityRadarPolygon` → neutral container + flat fill; 4× Uniform blocks → neutral, no borders; `NeonProgressBar` → flat fill; **new V32 library appended** (below). Imports added only (Button/TextField/AlertDialog/sheet/semantics); no existing signature removed or renamed. |
| `core/ui/Motion.kt` | Enter 320→240 ms; cascade defaults calmed; `holographicShimmer(enabled)` gate; `Motion.ENTER_MS/EXIT_MS/TRANSITION_*`; `rememberReducedMotion()`. All existing APIs kept. |
| `core/ui/Celebrations.kt` | `GhostXpBar`/`CheckmarkPop` solid fills; `OverdriveActionButton` solid fills, no border/gradient; `FocusBattleRing` neutral; `ShimmerRow(showShimmer)` flag. Signatures kept (one defaulted param added). |
| `MainActivity.kt` | System-bar colours → `#000000`; bottom-nav container → `LQColors.Canvas`. Nothing else (FAB gradient + indicator deliberately left). |
| `app/src/main/res/values/themes.xml` | Splash background + icon background → `#000000`. |
| `feature/home/HomeScreen.kt` | `CosmicBackground()` only: gradient/glows/stars → flat `LQColors.Canvas` rect. No other Home line touched. |
| `tools/v32_scanner.py` | **New.** String/template/comment-aware balance scanner (see §I). |
| `AUDIT_V32.md` | **New.** This document. |
| **Explicitly NOT touched** | `app/build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties` (still `gradle-8.11.1-bin.zip`), `SettingsScreen.kt` (border import intact), `Icons.kt`, all engines/DAOs/entities, all catalogue JSONs, all other pages, all tests. |

### Token table (authoritative — page slices must use these, no duplicated raw hex)

| Token | Value | Use |
|---|---|---|
| `LQColors.Canvas` | `#000000` | **The** canvas: screen roots, scaffold, bottom-nav container, system bars, splash, overlays, empty states |
| `LQColors.Background` | `#000000` | Legacy alias of Canvas (kept for compile compat) |
| `LQColors.Surface` | `#101010` | Default card surface |
| `LQColors.SurfaceRaised` | `#171717` | Raised/nested card, sheet/dialog container, selected-unselected chip fill |
| `LQColors.SurfaceOverlay` | `#1F1F1F` | Overlays, icon circles, focused field fill, neutral badge fill |
| `LQColors.Divider` | `#262626` | Subtle separators / focus rings ONLY — never the primary treatment of a text component |
| `LQColors.PrimaryViolet` | `#A259FF` | Primary action / selected fill (white text) |
| `LQColors.SoftViolet` | `#C09AFF` | Secondary accent text/icons only |
| `LQColors.Pink` | `#FF6EC7` | Art + rare glow only |
| `LQColors.PenaltyRed` / `PendingAmber` / `ClearedGreen` | `#FF4D5E` / `#FFB84D` / `#3DDC97` | Semantic colours — as *text/icon* on black, or via `darkenFill()` for badge fills; never full-bright fill + white small text |
| `LQColors.TextPrimary` / `TextSecondary` / `TextDisabled` | `#FFFFFF` / `#A3A3A3` / `#737373` | Text/icon foregrounds (secondary is neutral gray now) |
| `LQColors.DangerFill` | `#B3261E` | Destructive filled button/dialog fill (white text) |
| `LQColors.Gold` | `#FFFFC94D` (corrected) | Rewards/special only, restrained |
| `LQColors.DeepBlue` / `CardAlt` | `#101010` / `#171717` | **Legacy names, neutral values — do not use in new code** |
| `contrastOn(fill): Color` | luminance-ratio pick | White vs near-black foreground for a solid bright fill (field chips) |
| `darkenFill(fill, factor = 0.42f): Color` | RGB × factor | Darkened semantic fill for status badges (white text) |
| `LQSpacing` | Xs 4 / Sm 8 / Md 12 / Lg 16 / Xl 24 / Xxl 32; CardRadius 18; ContentMargin 16 | Spacing/geometry (unchanged) |

Field/category colours (`fieldColor`, `categoryColor`) are unchanged semantic data-ink; use them
through `contrastOn`/`darkenFill`, never as canvas or outline-only treatments.

### New component APIs (Components.kt, all with defaulted params — nothing existing was renamed)

- `enum LQCardVariant { NEUTRAL, RAISED, ACCENT }` + `LQFilledCard(modifier, variant, onClick?, content)` —
  one solid fill, 18 dp radius, 16 dp padding. ACCENT content must be white text.
- `LQPrimaryButton(text, onClick, modifier, enabled = true, leadingIcon?)` — solid violet, white text, ≥48 dp.
  `LQSecondaryButton(...)` — solid raised, primary text. `LQDestructiveButton(text, onClick, modifier,
  enabled)` — solid `DangerFill`, white text, destructive only.
- `LQFilledChip(label, selected, onClick, modifier, selectedFill = PrimaryViolet, enabled)` — solid
  selected/unselected fills, `Role.Button` + `Selected`/`Not selected` stateDescription, ≥48 dp.
  `LQFieldChip(field, selected, onClick, modifier, enabled)` — selected = solid field colour + contrast
  label/icon, unselected = neutral fill + field-tinted icon; field name always visible.
- `enum LQStatusKind { SUCCESS, WARNING, DANGER, INFO, NEUTRAL }` + `LQStatusBadge(label, kind, modifier,
  icon?)` — darkened fill + white text + label + optional icon; never colour-alone.
- `LQMetricTile(label, value, modifier, caption?, icon?, accent?)` — XP/coins/streak/progress tile.
- `LQCoachPanel(text, modifier, title = "Coach", actionLabel?, onAction?)` — filled coach shell + one
  optional action; no logic, no remote-AI claims. Text-only sites keep `CoachThought`.
- `LQTextField(label, value, onValueChange, modifier, isError, errorText?, supportingText?, placeholder?,
  singleLine, enabled)` — filled neutral field + helper/error text below.
- `LQDivider(modifier, verticalPadding = 12.dp)`; `LQProgressBar(progress, modifier, fill, height)` — flat.
- `LQEmptyState(title, body, modifier, icon?, actionLabel?, onAction?)`,
  `LQLoadingState(text = "Loading…", modifier)`, `LQErrorState(title, body, onRetry, modifier,
  retryLabel)` — standard states on the black canvas.
- `LQConfirmDialog(title, body, confirmLabel, onConfirm, onDismiss, modifier, destructive, confirmEnabled,
  dismissLabel)` — raised container, filled confirm, quiet dismiss; dismissal never commits.
- `LQBottomSheet(onDismissRequest, modifier, content)` (new sheets only) + `LQSheetHeader(title, onClose)`.

### Motion APIs (Motion.kt)
- `Motion.ENTER_MS = 240`, `EXIT_MS = 200`, `TRANSITION_MIN_MS = 180`, `TRANSITION_MAX_MS = 280`
  (old `PRESS_MS/SMALL_MS/SCREEN_MS/CELEBRATION_MS/CONFETTI_MS` kept).
- `rememberReducedMotion(): Boolean` — animator-scale-0 OR celebration-OFF. Gate idle/perpetual
  animation on it; filled states must read correctly when true.
- `holographicShimmer(..., enabled = true)` — `false` creates no transition. No call sites remain.
- `CascadeEntrance(index, modifier, baseDelayMs = 30, content)` — calmer defaults; prefer no entrance
  animation on long lists.

### Backward-compatibility statement
Every public composable/function signature in Theme.kt, Components.kt, Motion.kt, Celebrations.kt and
Icons.kt was kept stable: new parameters were added **only with defaults** (`StatusChip` modifier,
`holographicShimmer` enabled, `ShimmerRow` showShimmer), no parameter was removed or renamed, no return
type changed. `Icons.kt` was not edited at all. Default *values* changed only where the brief requires
it (token colours, `CascadeEntrance` timing defaults, `NeonProgressBar` drawing) — call-site behaviour
for layout, navigation, and data is unchanged. Two signatures' *drawing* changed while their types
stayed identical: `screenGlow()` still returns `Brush` (now flat black), and `GlassQuestCard`'s
`accentColor`/`isRare` no longer affect the surface.

---

## I. Verification (static only — no compile, no device)

Environment: this VM has **no Java and no Android SDK**, so `./gradlew` could not run and no test,
screenshot, or device check was possible. Nothing in this slice is claimed "tested", "fixed" in the
verified sense, or "ready". What was actually run:

1. **Balance scanner** — `tools/v32_scanner.py` (single-pass, stack-based: skips regular strings with
   escapes, raw `"""` strings, char literals, line comments, nested block comments, and correctly
   re-enters code mode inside `${…}` templates including string literals nested in the template —
   the first naive version mis-reported `Brain.kt` as −1/−1 on `${if (…) "" else "s"}` templates; the
   template-aware version was fixed and re-run). Results:
   - Changed files (6): `Theme.kt, Components.kt, Motion.kt, Celebrations.kt, MainActivity.kt,
     HomeScreen.kt` — **all `()=0 {}=0 []=0`, exit 0.**
   - Whole tree (`app/src/main` + `app/src/test` + `app/src/androidTest`, 50 `.kt` files) —
     **50 OK, 0 unbalanced, totals `()=0 {}=0 []=0`, exit 0.** The scanner proves bracket balance
     only; it does not prove compilation.
2. **Grep checks on `app/src/main`:**
   - `INTERNET`: 1 hit — a comment in CameraScreen.kt:70 ("the app has no INTERNET permission"); 0 in
     the manifest permissions (CAMERA, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED only).
   - `Log.` calls in main source: **0**. `setExpedited`: **0**. `cancelUniquePeriodicWork`: **0**
     (`cancelUniqueWork` is used in Reminders.kt:156–158, as required).
   - `#07070B` / `#241254` in live code: **0** (one mention each remains inside explanatory comments
     in Theme.kt/Components.kt). Splash XML + system bars are `#000000` (verified by read).
   - Full-screen Brush backgrounds in changed shared files: only the flat-black `screenGlow()` shim
     remains; all other Brush sites there are anatomy/scene, gated shimmer, or the transient
     LevelUp badge (see §D). Page-level Brush sites remain and are inventoried in §D for page slices.
   - Forbidden files: `app/build.gradle.kts` still `versionCode 320` / `32.0.0-v32` (untouched);
     `gradle-wrapper.properties` still `gradle-8.11.1-bin.zip` (untouched); DB `version = 10`
     (LifeQuestDb.kt:104, untouched); SettingsScreen border import intact.
   - No new dependencies added (no build-file edits at all).
3. **Compile lessons applied by inspection** (not by a compiler): `padding()` uses only
   horizontal+vertical or single-value overloads in new code; no Brush+Color mixed in one conditional
   `background()`; every new API's imports were added per-function (Button/TextField/AlertDialog/sheet/
   semantics/IconButton/`Icons`/`ImageVector`/`contentDescription`); no `animateFloatAsState`
   `initialValue` (only `InfiniteTransition.animateFloat`, which legally takes one); no
   `FastOutLinearEasing` (only `FastOutLinearInEasing`); no fully-qualified extension calls; no
   `setExpedited`/`setInitialDelay` combination; no `Modifier.weight()` outside Row/Column scope
   (new components use `weight` only inside `Row`/`Column`); no `DayOfWeek.entries`; no `@Ignore`
   properties; no `@Dao` anchors touched.
4. **Not verified (must be done on the owner's Mac / device before any release claim):**
   `./gradlew --version`, clean build, the 66 JVM tests + 14 instrumented tests (incl. the blocked
   migration test), the 88-row manual QA matrix, screenshot checks at compact width + largest font
   scale, TalkBack pass over chips/dialogs, and the Play Console version-code history check for 310/320.
   First compile-check candidates from reading (not errors, just the likeliest friction points):
   `LQTextField`'s `TextFieldDefaults.colors` named params, `LQBottomSheet`'s `ColumnScope` content
   forwarding, `semantics { this.role = … }` in the chips, and `darkenFill`'s float `Color` constructor.

**Invariants spot-checks (static):** no gameplay formula, DAO query, engine, route, JSON, or PNG was
edited; `Engines.kt`, `PurchaseEngine.kt`, `StatusRefresh.kt`, `Brain.kt`, `Daos.kt`, `Entities.kt`,
`LifeQuestDb.kt`, `RewardSeed.kt`, `Reminders.kt`, `NotificationPrefs.kt`, `PersonalizationPrefs.kt`,
`V29Prefs.kt`, and `Icons.kt` are byte-untouched by this slice (only the 8 files in §H changed, plus
the 2 new files). Anatomy geometry/PNGs: `AnatomyStage` untouched, PNG files untouched.

---

## J. Deferred decisions, open issues carried forward, and risks for page slices

1. **Interactive coach (§5) is not in this slice.** No intent routing, quick replies, feedback storage,
   or `BrainEngine` changes were made. Slice (b) owns it; it must stay offline/local, keep
   `BrainEngine` honest (rules/templates, not an LLM), and use `LQCoachPanel` + SharedPreferences only.
2. **Page migrations are not in this slice.** Every page still carries its V31 tint/border/gradient
   styling except the canvas (now black) and the shared components listed in §C. Page slices must
   migrate in the brief's groups, one slice at a time, and must not reintroduce raw hex, outline-led
   text components, or full-screen gradients.
3. **Anatomy motion gating is deferred** (Home/Profile slices): `AnatomyStage` particles/smoke/scanline
   and `BiometricAnatomyScanner` breathing/scanline run perpetually. Gate on `rememberReducedMotion()`;
   keep the static frame understandable; never move field nodes or tint cutouts.
4. **Profile "Save Profile" has no failure path** (V31 known issue F-P1-08, `release/KNOWN_ISSUES.md:21`):
   success copy is set after the upsert with no try/catch. The Profile slice must add a real failure
   path (message + preserved input + Retry) — this slice did not touch ProfileScreen.
5. **Stale/misleading comments (F-P2-02)** — demand-pricing comment in Models.kt vs settled static
   pricing, `seedIfEmpty` naming, dead "Outings" branches in `matchesCategory`. Left untouched; the
   Store slice should correct the comments when it touches those files (comments only, no behaviour).
6. **Splash/theme handoff:** `Theme.LifeQuest`'s Light parent and the post-splash theme were not
   changed; verify on device that no light flash appears between splash and Compose (V31 known issue 13).
7. **Contrast is computed, not measured.** `darkenFill` (0.42) and `contrastOn` (ratio comparison) are
   deterministic helpers, but no screenshot/contrast measurement was possible. Page slices must check
   small-label contrast on device, especially: white on darkened amber/red, black on bright field
   colours (FINANCIAL gold, FITNESS mint), and `StatusChip` labels at the largest font scale.
8. **Unused-parameter/import warnings may appear** (`accentColor` in `NeonProgressBar`/`GlassQuestCard`/
   Uniform tiles, `BorderStroke` import in Components.kt) — warnings only; no `-Werror` is configured.
   Do not "clean up" by removing parameters (that would break the compatibility contract).
9. **The `screenGlow()` shim is technical debt by design.** It exists so 10 call sites compile and
   render black today. Page slices should replace each call site with `background(LQColors.Canvas)`
   and, once zero call sites remain, delete the shim in a final cleanup slice — not before.
10. **Catalogue truth:** 129 rewards / 16 categories / 14 blank descriptions / 50 challenges were
    re-counted from the JSONs for this audit; the blank-description ids are those recorded in V30
    (`e006, e013, e017, e018, e019, e025, e026, e027, e028, e030, e031, e032, e033, e034` per
    `StoreEconomy.displayDescription`). UI fallback only — never invent descriptions, never edit JSONs.
11. **No zip was created** (per the slice brief). All deliverables are files in
    `~/workspace/lifequest/LifeQuestV32/` as listed in §H.
