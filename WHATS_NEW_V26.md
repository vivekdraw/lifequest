# LifeQuest V26 — What's New (26.0.0-v26, versionCode 260, DB v9)

V26 is an INDEPENDENT new version built on the V25.1 folder (V25 + V25-FIXED
+ V25-FIXED-2 + V25.1). It was MERGED, never replaced: every V25.1 addition
survives — BiometricAnatomyScanner, NeonProgressBar, AnimatedCounterText,
GlassQuestCard, QuestClearedCelebrationOverlay, CascadeEntrance,
holographicShimmer, LifeQuestMotion screen transitions, and the V25-FIXED-2
fixes (animateFloat import, clickable receiver call, no initialValue in
animateFloatAsState). No schema change, no migration, no new dependency, no
INTERNET permission, fully offline. New V26 state lives only in
SharedPreferences via CelebrationPrefs.

## Version decision (read this before installing)
- versionCode is **260**, NOT the blueprint's 26. V25.1 already uses 251, so
  26 would look like a downgrade and Android would refuse to install V26
  over V25.1. versionName is "26.0.0-v26" as specified.
- build.gradle.kts: ONLY the two version lines changed. No datastore
  dependency (nothing uses it — CelebrationPrefs uses SharedPreferences),
  no minify/proguard, no SDK changes.

## What landed where
1. **Anatomy HUD** (`core/ui/Components.kt`, AnatomyStage): dual-curve
   pulsing orbital dots (left AND right node curves, sine-pulsed alpha),
   health-tinted bioluminescent scanline sweeping the body (blue when
   paused, matching the pill), live mastery mini-levels on nodes
   ("Finance · L3" = score/10, 0–10, shown only when > 0), nodes use the
   3D spring-tilt bounceClick with haptic ticks. V13-approved geometry
   UNTOUCHED (left y 0.18/0.34/0.50/0.66/0.82, right y 0.18/0.3933/0.6067/
   0.82, nodeX ellipse rx 0.41, 54dp halo / 46dp circles, labels below)
   and the V19 fill UNTOUCHED (anatomy_home base + anatomy_red via clipRect
   + gold anatomy_yellow slices, never ColorFilter.tint).
2. **Today** (`feature/home/HomeScreen.kt`): "Next Treat in Reach" strip
   (wishlist first, then closest to affordable, over rewards with
   levelGate <= level, price via Formulas.rewardPrice(base, rarity, 0),
   progress bar, "Ready to claim" when affordable else "N coins to go",
   tappable to Store); Sanctuary banner/pill when Pause Mode is active
   (blue health colour + "Sanctuary Pause Active — deadlines frozen while
   you rest" + ❄ icon); shield count (🛡 N) in the HUD when shields > 0;
   profile bubble and quest rows now use bounceClick. V24 single-HUD dedup
   and the V25.1 AnimatedCounterText coin pill are kept.
3. **Quest detail** (`feature/questdetail/QuestDetailScreen.kt`):
   FocusBattleRing (circular focus timer with breathing aura, shown ONLY
   for ACTIVE or PENDING quests; companion only, never changes quest
   state) + OverdriveActionButton as the primary action for UPCOMING /
   ACTIVE / PENDING. Its onTrigger calls the EXACT existing callbacks
   (startCam / endCam) — no new quest logic.
4. **Lost** (`feature/lost/LostScreen.kt`): 1-tap Aegis Shield Rescue on
   the "Dies first" banner when shields > 0 — spends 1 shield, restores
   that PENDING quest to ACTIVE, shows a confirmation message.
5. **Store** (`feature/store/StoreScreen.kt`): Aegis Shield Forge card
   (placed after the Recommended block, before "For You Now", so it is
   always visible): "🛡 Aegis Streak Shield", 150 coins, current shield
   count, Forge button (disabled below 150 coins). Forging deducts 150
   coins via the standard PlayerDao upsert (copy+upsert), adds 1 shield
   via CelebrationPrefs, and shows "Forged ✓ — N shield(s) ready."
   Everything else in the Store is unchanged.
6. **Purchases** (`feature/store/PurchasesScreen.kt`): voucher favourites
   are now PERSISTENT via CelebrationPrefs (getFavPurchases /
   toggleFavPurchase) — hearts survive app restarts. Applied to the only
   VoucherCard call site (the To-enjoy tab); the Enjoyed/Expired tabs use
   HistoryRow, which has no heart control, so there was nothing else to
   change. No DB change.
7. **Profile** (`feature/profile/ProfileScreen.kt`): 9-axis Ability Radar
   Polygon (custom Canvas, all 9 Fields, 33/66/100% rings, spokes, player
   polygon with 12% minimum radius so new players see a core crystal,
   field-coloured vertices) above the Abilities list; Sanctuary Pause
   Mode selector (Active / Pause 24h / Pause 48h) + shields count text
   above Celebrations.
8. **Engine** (`core/engine/StatusRefresh.kt`): Sanctuary guard at the top
   of refreshAndAssign — while paused, quests never decay into PENDING or
   DEAD. When pause ends, the next refresh transitions overdue quests
   normally. No forgiveness logic was added.
9. **Motion / Celebrations** (`core/ui/Motion.kt`, `core/ui/Celebrations.kt`):
   CelebrationPrefs gained getShields (default 1 free shield) /
   setShields (coerceAtLeast 0), getPauseUntil / isPaused / setPauseHours
   (until = now + hours*3_600_000L, 0 clears), getFavPurchases /
   toggleFavPurchase (comma-joined Long ids). Upgraded shared components:
   CheckmarkPop (ring shockwave + CONFIRM haptic + damping 0.58 + 360ms
   draw), GhostXpBar (9dp, ghost alpha 0.30, violet→pink→ClearedGreen),
   ConfettiBurst (shockwave ring), LevelUpTakeover (gold badge border +
   LONG_PRESS haptic). New: bounceClick (the haptic 3D spring-tilt
   version — now the ONE bounceClick in the app), OverdriveActionButton,
   FocusBattleRing. Cleared keeps QuestClearedCelebrationOverlay exactly
   as-is (the blueprint has no overlay; the old ConfettiBursts stay
   replaced there, as in V25.1).

## Blueprint defects found and fixed (the blueprint was NOT drop-in)
1. **+2h vs +1h contradiction**: the feature table and section header say
   +2 hours, but the pasted Lost code used +1h (60_000L * 60L) and a "+1h"
   message. Built +2h: scheduledStart = now + 120 * 60_000L, status =
   ACTIVE, message says "+2h window".
2. **Overdrive double-fire**: the blueprint's button fired onTrigger TWICE
   on a hold (once at full charge, once from clickable on release). Fixed
   with a chargeFired guard: set when the charge fires; the clickable
   consumes it instead of firing again; every new pointer-down resets it.
   Tap = exactly one fire, hold = exactly one fire.
3. **Paused-blue red fill**: the blueprint's AnatomyStage targetFill
   when-mapping had no branch for the paused blue (0xFF4CC9FF), so paused
   would fall into `else -> 1f` and show a FULL RED fill. Added
   Color(0xFF4CC9FF) -> 0f (paused = frozen, not critical).
4. **Sanctuary selector active-state flaw**: the blueprint marked BOTH
   Pause 24h and Pause 48h active whenever paused. Fixed with remaining
   hours r = (pauseUntil - now)/3_600_000: Active when !paused; Pause 24h
   when paused && r <= 24; Pause 48h when paused && r > 24.
5. **Version downgrade**: blueprint's versionCode 26 < V25.1's 251. Used 260.
6. **Wholesale replace would delete V25.1**: the blueprint's files were
   written against V25. Merged instead (see header). In particular
   Motion.kt's V25.1 bounceClick was deleted ONLY because the blueprint's
   Celebrations bounceClick replaces it — one symbol, not two — and the
   five imports it alone used were removed after checking each one's
   remaining usage.
7. **Things the blueprint assumed that the real code already had**:
   db.ledger() DOES exist (TransactionEntity + LedgerDao), so no fallback
   was needed; ChallengeCatalog/mapField already exist in StatusRefresh.kt,
   so only the guard was added (no duplicates); CoachSnapshot field names
   matched the real Brain.kt exactly; the blueprint's HomeScreen code
   needed only the V25.1 AnimatedCounterText coin pill kept instead of a
   plain coin Text.

## Verified before delivery
- String-aware char scanner (skips strings/chars/comments): 0/0 on all 11
  edited files. Diff vs LifeQuestV25_1 touches ONLY those 11 files.
- Removed-line review: every removed line is an intended upgrade (old
  CheckmarkPop/GhostXpBar values, left-only dots, clickable→bounceClick
  swaps, old Buttons→Overdrive, unused Button imports). Zero V25.1
  additions removed.
- Grep: zero FastOutLinearEasing, zero qualified clickable calls, zero
  setExpedited in Reminders.kt, zero kotlin.random, zero invented fields,
  no duplicate bounceClick/LifeQuestMotion/CelebrationPrefs/
  ChallengeCatalog symbols, no @Ignore on computed functions (the one
  @Ignore hit is a comment in Entities.kt). initialValue appears only in
  legal InfiniteTransition.animateFloat calls + comments.
- Rescued-quest finish check: a rescued ACTIVE quest CAN be finished —
  QuestDetail's FINISH button (endCam) has no timing gate, its
  LaunchedEffect only transitions quests past endTime (a rescued quest's
  endTime is ~2h+ in the future), and onTime computes true, so it clears
  with full XP, no penalty.

## NOT verified (honest limits)
- Could NOT be compiled here: there is no Android SDK on this machine.
  Build on the Mac and report any errors (expand collapsed error groups
  if any appear). Static audit only, same as V23–V25.1.
- The V25.1 build result was never reported; V26 inherits that lineage,
  so any V25.1 compile issue would surface in the V26 build too — report
  it as V26 and it will be fixed in place.
- Home's pause/shield reads are fresh on every recomposition (not
  remember{}), so returning from Profile shows the new state; Lost's
  shield count re-reads from prefs whenever a new "Dies first" quest
  appears. Profile's own selector chips update immediately on tap.
