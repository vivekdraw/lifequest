# LifeQuest V32 — Pitch-Black Filled UI + Interactive On-Device Coach (32.0.0-v32, versionCode 320)

**Honest verification status (read first): code complete but NOT build/device verified here.**
This VM has no Java and no Android SDK, so nothing in V32 was compiled, run, or
screenshot-tested in this environment. Nothing in this document is marked PASS
that was not actually run. What was actually run is static only: the bracket
scanner (`tools/v32_scanner.py`) over the whole tree, targeted greps, and
recounts from the catalogue JSONs — see §7. The Mac verification checklist in
§9 is the release gate. Historical `WHATS_NEW_V*.md` files were not touched.

**Base:** LifeQuest V31 (`31.0.0-v31`, versionCode 310, DB v10). **V32:**
`32.0.0-v32`, versionCode **320**, compile/target SDK 36, minSdk 26, DB **v10
(no migration, no schema change)**, toolchain pinned (AGP 8.10.0, Gradle
**8.11.1**, Kotlin 2.0.20, Room 2.6.1, Compose BOM 2024.09.00, WorkManager
2.9.0, CameraX 1.3.4). No new dependencies. No new routes. No gameplay,
formula, ledger, pricing, or permission changes.

**What V32 is:** the brief in
`LifeQuest_V31_PitchBlack_FilledUI_InteractiveCoach_Prompt.md` (§3 pitch-black
canvas + filled components, §5 interactive coach, §4 page-by-page
modernisation, §6 motion, §8/§9 verification/workflow), implemented in slices
(a)–(e) plus the final sweep (f). The audit inventory is `AUDIT_V32.md`
(slice a); this file is the final record. Slice-letter attribution below for
(b)–(e) is reconstructed from V32 code markers and new-API usage in the
tree, because the individual slice reports were not available to the sweep
agent — the file lists themselves were verified by reading the code.

---

## 1. Screen-by-screen audit matrix — final state

Legend: **Canvas** = pitch-black root; **Filled** = shared filled components
used; **Check** = the device/Mac check that still owns the final word.

| # | Page | Final state (source-verified) | Still needs a device/Mac check |
|---|---|---|---|
| 1 | Splash / gate (`MainActivity`, `LifeQuestApp`) | Splash bg + icon bg `#000000` (`themes.xml`); system bars `#000000`; scaffold/bottom-nav container `LQColors.Canvas`. Gate unchanged: bounded 15 s seed wait, EXISTS query, distinct DB-error + Retry screen, `singleTop`. | Splash-to-first-frame handoff (no light flash); gate + DB-error screen on device (QA matrix §B). |
| 2 | Onboarding | Black canvas; 2-per-row filled field chips (now shared `LQFieldChip` with short labels); two-line option cards now shared `LQOptionCard`; save integrity unchanged (Room `withTransaction` → prefs → committed flag; failure keeps values + Retry; skip saves nothing). | Largest-font chip legibility; save-failure path on device. |
| 3 | Home / Today | Cosmic gradient neutralised to flat black; animated `AnatomyStage` unchanged (geometry/PNGs untouched) with a static `StaticAnatomyFrame` under reduced motion; coach panel + sheet (see §4); daily-activity permission flow unchanged; suggestion coin preview is still the one documented hidden-worth exception. | Anatomy on small/budget phones; TalkBack order; reminder permission flow. |
| 4 | Create Quest | Black canvas; filled field/difficulty/duration chips; commitment summary + evidence requirement in filled cards; `seriesId` failure now surfaced with Retry (see §5, G.6); hidden-worth rule kept (only penalty shown). | Overlap warning + next-free-slot chip; keyboard/CTA insets; time-picker at large font. |
| 5 | Quest Board | Black canvas; filled filter chips; skeleton/shimmer gate now also honours reduced motion (`!reducedMotion && mode != OFF && !skeletonDone && quests.isEmpty()`); empty / search-no-results / filtered-empty states via `LQEmptyState`; Goals strip + Routines filter kept. | Stagger/skeleton behaviour on a slow phone; TalkBack on filter chips. |
| 6 | Quest Detail | Black canvas (scaffold); filled status/proof cards; `LQConfirmDialog` delete confirm; camera-result consumed once; `finishing` guard kept; goal-link `LazyRow` kept (chips, pre-existing). | Deadline transitions on view; focus/timer stability across navigation. |
| 7 | Camera | Black non-preview areas; CameraX Preview + ImageCapture → tmp file → rename into private `filesDir/evidence/` only on "Use this photo"; permission-denied/permanently-denied + camera-unavailable + storage states; flash only if supported; Cancel mutates nothing; error callouts now shared `LQErrorCallout`. | Real-phone CameraX binding, rotation, flash, return-from-Settings. |
| 8 | Quest Cleared | Filled finale card (no glass/shimmer); staged reveal is FULL-mode only and skippable; level-up takeover kept; treat picks detail-first via `RewardDetailSheet`; no re-award (awards committed before navigation). | Celebration under OFF/CALM + animator-scale 0; takeover skip. |
| 9 | Store | Black canvas; Discover/Browse/Wishlist modes; detail-first everywhere (card tap opens the sheet, never buys); shared `LQRarityBadge` / `LQPricePill` / `LQRewardIconTile`; weekend special −20% with strikethrough; Exchange/Season/Forge/Album always reachable; wishlist + dismiss prefs kept. | Store open time on a budget phone; sort menu + filter rows at large font. |
| 10 | Reward Detail | Two `ModalBottomSheet`s kept with their own sheet state (`skipPartiallyExpanded = true`, container `SurfaceRaised`); shared rarity badge; price/balance/shortfall/rarity/lock/expiry shown; Buy disabled with reason when locked/unaffordable; cooldown/energy correctly hidden (recommendation signals only). | Sheet at largest font scale (content scrolls; CTA must stay reachable). |
| 11 | Purchases / Wallet | Black canvas; Ready/Enjoyed/Expired tabs with exact classification boundaries (at-expiry = Ready); voucher detail sheet; transactional mark-enjoyed + feedback; **new in sweep:** empty states now offer a filled "Visit Store" action (existing `store` route, `nav` passed from the one `MainActivity` call site). | Expiry-boundary behaviour across midnight; enjoy-confirm flow. |
| 12 | Progress | Black canvas; year heatmap is now ONE `Canvas` (364 cells, one remembered counts pass, one today-cell `Animatable`, FULL-only pop, reduced-motion gated) with the same counts/thresholds/readout; month calendar keeps filled cells + selection border as a focus indicator only; `LQEmptyState` added (line 254); period chips filled. | Heatmap tap hit-testing + selected-day readout on device; chart labels at large font. |
| 13 | Goals | Black canvas; filled `LQFieldChip`s (2 per row, short labels — see §8 for the clipping measurement); filled boost banner; date logic + +10% rule unchanged; delete stays confirmed; summary shows short field labels. | PERSONAL_GROWTH/"Growth" chip at 360dp + largest font on device. |
| 14 | Field Detail | Black canvas; solid field-colour hero + progress; metric tiles; empty state has a real "Create a quest in \<field\>" action (plain `create` route); headline/prose/empty-state now use the short field label. | Empty-field action back-stack behaviour. |
| 15 | Lost / Recovery | Black canvas; urgent card is the only strongly coloured card; recovery plan + 7-day strip + dead history separated; shield rescue re-reads quest + shield count fresh (see §5); challenge shortcut now shows difficulty/duration from the shared lookup (see §4/§5). | Shield-rescue double-tap / stale-state behaviour on device. |
| 16 | Challenges | Black canvas; difficulty/duration shown from the shared display-time JSON lookup (raw number + verbatim duration, omitted on miss — never invented); "I did it" is a filled button with a busy guard; completion via transactional `StatusRefresh.completeChallenge` (atomic, ledger row, duplicate-proof). | Challenge completion + coin/ledger state on device. |
| 17 | Profile | Black canvas; static anatomy frame under reduced motion (same status→drawable mapping, still understandable with motion off); "Top field" metric tile and ability-card titles now show short field labels; Save Profile has a real failure path (try/catch, values preserved, busy guard, red/green message). | Scanner static frame legibility; save-failure path on device. |
| 18 | Settings | Black canvas; option rows now shared `LQOptionCard`; toggles are M3 `Switch`; reminder-window semantics unchanged (quiet = complement; quest alerts always fire); 11-step wipe with per-step failure reporting + Retry; border import retained at line 4 (see §7). | Permission-denied toggle behaviour; wipe + Retry end-to-end. |
| 19 | Dialogs / sheets / menus | `LQConfirmDialog` / `LQBottomSheet` / `LQSheetHeader` are the shared system; existing detail sheets keep their own sheet state; Back/outside-tap never commits, spends, or deletes; loading disables confirm actions. One remaining inconsistency: some confirm dialogs still use raw `AlertDialog` with `TextButton`s (Store success dialog, Purchases feedback dialog, Create time picker) — behaviour verified unchanged, visual unification is a follow-up, not a V32 claim. | Dialog button order/spacing on device; TalkBack order. |
| 20 | Navigation / system bars | 16 routes, all preserved (see §7); stable 5-destination bar, black container, solid violet selected indicator + solid violet Create action; `popUpTo("home")` + `launchSingleTop` preserved; centred 720dp max-width content. | Edge-to-edge + gesture insets; deep-link fallback on device. |

---

## 2. Files changed across the whole V32 effort

Attribution caveat (see header): slice (a) is authoritative from
`AUDIT_V32.md` §H. The (b)–(e) groupings are reconstructed from V32 markers
and new-API usage; the sweep (f) list is exact.

**Slice (a) — audit + design-system foundation** (per `AUDIT_V32.md` §H):
`core/ui/Theme.kt` (tokens neutralised, `Gold` corrected to opaque
`#FFFFC94D`, `contrastOn`/`darkenFill` added), `core/ui/Components.kt`
(`screenGlow` shim, filled `StatusChip`/`QuestCard`/`CoachThought`/
`GlassQuestCard`/radar/Uniform blocks/`NeonProgressBar`, new V32 component
library), `core/ui/Motion.kt` (240/200 ms transitions, calmed cascade,
`holographicShimmer(enabled)`, `rememberReducedMotion()`),
`core/ui/Celebrations.kt` (solid fills, `ShimmerRow(showShimmer)`),
`MainActivity.kt` (black system bars + nav container),
`res/values/themes.xml` (black splash), `feature/home/HomeScreen.kt`
(`CosmicBackground` neutralised only), `tools/v32_scanner.py` (new),
`AUDIT_V32.md` (new).

**Coach slice (b) — interactive coach:** `core/engine/CoachEngine.kt` (new:
intent routing + response building, pure Kotlin), `feature/coach/CoachSheet.kt`
(new: quick-choice sheet), `core/ui/PersonalizationPrefs.kt` (coach feedback
key sets in `lifequest_v31_prefs`), `core/engine/Brain.kt`
(`storePickLine` deleted — it printed the raw base price and had zero call
sites; verified absent by grep), `feature/home/HomeScreen.kt` (coach panel +
sheet wiring + feedback persistence), `app/src/test/.../CoachEngineTest.kt`
(new: 40 `@Test` functions counted — see §6).

**Page slices (c)–(e) — pitch-black + filled migration, P2 fixes, motion
gating:** `feature/onboarding/OnboardingScreen.kt`,
`feature/home/HomeScreen.kt`, `feature/quest/CreateQuestScreen.kt`,
`feature/questboard/QuestBoardScreen.kt`,
`feature/questdetail/QuestDetailScreen.kt`,
`feature/camera/CameraScreen.kt`,
`feature/cleared/QuestClearedScreen.kt`,
`feature/store/StoreScreen.kt`, `feature/store/RewardDetail.kt`,
`feature/store/PurchasesScreen.kt`, `feature/progress/ProgressScreen.kt`
(Canvas heatmap), `feature/goals/GoalsScreen.kt`,
`feature/field/FieldDetailScreen.kt`, `feature/lost/LostScreen.kt`
(shield-rescue fresh re-reads), `feature/lost/ChallengesScreen.kt`
(display-time difficulty/duration), `feature/profile/ProfileScreen.kt`
(static anatomy frame, save failure path), `feature/profile/SettingsScreen.kt`,
`MainActivity.kt` (Create FAB + indicator solid fills). Evidence: every one
of these files uses the V32-only shared components and/or carries V32
comments; the sweep verified each by reading.

**Final sweep (f) — consolidation + fixes + docs (this pass):**
`core/ui/Icons.kt` (shared `fieldShortLabel`, `rarityColor` moved here from
`StoreScreen.kt`), `core/ui/Components.kt` (`screenGlow` shim deleted —
zero call sites; `LQFieldChip` now shows the short label; new
`LQOptionCard`, `LQWrappingChip`, `LQRarityBadge`, `LQPricePill`,
`LQRewardIconTile`, `LQErrorCallout`), `core/ui/ChallengeMeta.kt` (new:
the ONE shared challenge difficulty/duration lookup),
`feature/lost/ChallengesScreen.kt` (locals deleted; shared lookup; field
badge short label), `feature/lost/LostScreen.kt` (shared lookup in the
challenge shortcut; fully-qualified `LQCardVariant` replaced with an
import), `feature/onboarding/OnboardingScreen.kt` (field chips →
`LQFieldChip`, option cards → `LQOptionCard`, locals deleted),
`feature/quest/CreateQuestScreen.kt` (field chips → `LQFieldChip`, local
deleted), `feature/profile/SettingsScreen.kt` (option rows →
`LQOptionCard`, local deleted; border import kept),
`feature/store/StoreScreen.kt` (badge/pill/tile locals deleted;
`rarityColor` moved out), `feature/store/RewardDetail.kt`
(`DetailRarityBadge` deleted), `feature/coach/CoachSheet.kt`
(`CoachReplyChip` retired for `LQWrappingChip`),
`feature/camera/CameraScreen.kt` (`CameraErrorCallout` → `LQErrorCallout`),
`feature/profile/ProfileScreen.kt` + `feature/goals/GoalsScreen.kt` +
`feature/questboard/QuestBoardScreen.kt` +
`feature/home/HomeScreen.kt` (`StaticAnatomyFrame` only) +
`feature/field/FieldDetailScreen.kt` (short field labels in chips/badges/
tiles/titles), `feature/store/PurchasesScreen.kt` + `MainActivity.kt`
(optional `nav` param; filled "Visit Store" empty-state action),
`WHATS_NEW_V32.md` (new, this file), `README.md`, `ROADMAP.md` (V32 truth
only). `AUDIT_V32.md` and `tools/v32_scanner.py` were kept as-is.

**Verified unchanged in V32** (no V32 markers, no new-API usage, and the
sweep was forbidden to touch them): `LifeQuestApp.kt`,
`core/database/{Daos,Entities,LifeQuestDb,RewardSeed}.kt`,
`core/engine/{Engines,LedgerReconcile,PurchaseEngine,StatusRefresh,StoreEconomy,V29Logic}.kt`,
`core/model/Models.kt`, `core/notifications/{NotificationPrefs,Reminders}.kt`,
`core/ui/V29Prefs.kt`, all catalogue JSONs, all PNGs, the manifest, and all
test files except `CoachEngineTest.kt`. No file outside
`~/workspace/lifequest/LifeQuestV32` was touched by the sweep.

---

## 3. Coach behaviours implemented

`CoachEngine` is local rules/scoring over data the caller already collected
from Room/StateFlow. It is **not** a language model, not a cloud service, and
does not understand arbitrary text. The UI offers quick choices only — there
is deliberately no freeform chat box. `BrainEngine` remains the source of
thoughts/suggestions/scoring; `CoachEngine` routes intents and builds
structured responses on top of it.

**Intents (8, labels verbatim from the brief):** "I only have 10 minutes."
(TEN_MINUTES), "Make this easier." (MAKE_EASIER), "Give me another idea."
(ANOTHER_IDEA), "Help me recover the most urgent quest." (RECOVER_URGENT),
"Why are you recommending this?" (WHY_THIS), "Show me something affordable."
(AFFORDABLE), "Help me move toward my goal." (MOVE_TO_GOAL), "That suggestion
wasn't useful." (NOT_USEFUL). `availableIntents(input)` shows only intents
that fit the current data: TEN_MINUTES always; MAKE_EASIER only when an open
quest or candidate can be simplified; ANOTHER_IDEA only with ≥2 candidates;
RECOVER_URGENT only with a PENDING quest; WHY_THIS/NOT_USEFUL only with a
current subject; AFFORDABLE only with a non-empty catalogue; MOVE_TO_GOAL
only with a live goal that has linked fields.

**Routing rules (all from real input, nothing invented):** 10-minute picks
the earliest short open quest (ACTIVE → UPCOMING → PENDING, then start
time), else suggests a 10-minute quest to create. Make-easier halves the
time (rounded to 5 minutes) and steps difficulty down one tier. Another-idea
rotates to a different field. Recovery picks the earliest recovery deadline
and states the remaining time honestly (including when the deadline has
passed). Why-this cites, in order: goal linkage (+10%), time-window centre,
field balance (fewest open / fewest completed) — and says so when no
stronger reason is supported. Affordable prefers scored picks re-checked
against unlock/dislike/exclusion, then the cheapest affordable reward; when
nothing is affordable it names the cheapest unlocked reward with the exact
coin shortfall and calls it a next-goal option, never affordable. Move-to-
goal prefers an already-linked open quest, else a quest in the goal's first
non-excluded field, citing deadline + linkage + the +10% boost.

**Actions / routes:** every response carries exactly one `CoachAction`, and
every action uses an existing route: `OpenQuest` → `quest/{id}`,
`CreateQuest` → `create`, `OpenReward` → `store`, `ShowRecovery` → `lost`,
`OpenRoute` → `quests` / `goals` / `store` fallbacks. The sheet dismisses
itself, then navigates. **Route gaps (known, honest in the copy):** there is
no create-prefill route — bodies that propose a quest say "Opening Create
shows a blank form — enter …" and the `CreateQuest` action carries the
field/minutes/title/difficulty only as values the body asks the user to
enter. There is no reward deep-link — bodies say "Find it in the Store" and
the action opens `store` only. No new routes were added in V32.

**Feedback storage (exact):** SharedPreferences file **`lifequest_v31_prefs`**
(the same file as coach style / time range / reminder window), keys
`coach_hidden_keys`, `coach_not_useful_keys`, `coach_liked_keys`,
`coach_disliked_keys` — each a string set of stable subject keys only
(`quest-suggestion:<FIELD>`, `quest:<id>`, `reward:<id>`); no quest/reward
content is copied into prefs, no Room change. Getters/setters in
`PersonalizationPrefs` copy defensively both ways (`getStringSet` may
return a live view). Home owns the feedback state: every feedback tap in
`CoachSheet` goes through `onFeedback`, is persisted before the response is
recomputed, and the input is rebuilt from the flows Home already collects,
so suggestions refresh when Room/StateFlow data changes. Hidden/not-useful
keys are excluded from re-picks while alternatives exist; liked keys sort
their field/category first, disliked keys last. In the sheet, the five
feedback actions are Useful / Not useful / More like this / Less like this /
Hide this suggestion; NOT_USEFUL from the quick replies marks the current
subject not-useful *before* routing so the replacement excludes it.

**Fallbacks:** every handler has an honest fallback with an action (e.g.
no pending quest → Lost page; no live goal → Goals page; empty catalogue →
Store page with the catalogue stated empty). Responses never throw for
empty data. **Style handling:** `BrainEngine.styleThought` is applied once
in `respond()` to the finished body — SUPPORTIVE = original wording, DIRECT
= hedging stripped, MINIMAL = first sentence only, capped at 160
characters; bodies are written so the first sentence carries the core fact.
**Prices in coach bodies** go through `Formulas.rewardPrice(base, rarity, 0)`
— the same computation as `StoreEconomy.priceOf` — never the raw base price.

---

## 4. P2 resolutions (audit §G)

- **G.1 Challenge difficulty/duration — RESOLVED without a schema change.**
  `ChallengeMeta`/`rememberChallengeMeta` (now shared in
  `core/ui/ChallengeMeta.kt`) re-reads `challenges_catalog.json` at display
  time keyed by `challengeId`, keeping only rows with difficulty 1–3 and a
  non-blank duration. `ChallengesScreen` shows "Difficulty N · \<duration\> ·
  worth X coins back"; the `LostScreen` shortcut shows the same line from
  the same lookup (sweep). Missing/failed lookup → the line is omitted,
  never invented. DB stays v10; `ChallengeEntity`/`ChallengeDef` untouched.
- **G.2 Redundant price paths — PARTLY RESOLVED, drift risk REMAINS (see
  §8).** `BrainEngine.storePickLine` (wrong base-price display, zero call
  sites) was deleted. `CoachEngine` prices via `Formulas.rewardPrice(..., 0)`,
  identical to `StoreEconomy.priceOf`. Remaining duplicates: see §8 item 3.
- **G.3 Heatmap cost — RESOLVED in source (unmeasured on device).** One
  `Canvas` draws all 364 cells; one remembered counts/XP pass; one
  today-cell `Animatable` (FULL-only, reduced-motion gated). Counts,
  thresholds (0/1/2/≤4/>4), and the selected-day readout are identical to
  V31. No performance win is claimed without a device measurement.
- **G.4 Chip semantics — MOSTLY RESOLVED.** Shared chips (`LQFilledChip`,
  `LQFieldChip`, `LQOptionCard`, `LQWrappingChip`) carry `Role.Button` +
  `Selected`/`Not selected` stateDescription and ≥48dp height. Remaining:
  see §8 item 5 (custom boxes elsewhere, `StatusChip` plain rows,
  semantics/clickable ordering is unverified without TalkBack).
- **G.5 Shimmer gating — RESOLVED.** `holographicShimmer` has zero call
  sites and an `enabled` gate; `ShimmerRow` draws only when `showShimmer`
  is true; the QuestBoard skeleton gate now also requires
  `!reducedMotion`. `CascadeEntrance` remains unused (dead API, kept).
- **G.6 seriesId write — RESOLVED (silence removed).** Create surfaces a
  failure card with "Retry linking" (re-attempts ONLY `getById` + `update`,
  never a re-insert/re-schedule/navigation) and "Continue to Today"; the
  Commit button is disabled while unresolved
  (`enabled = !timePassed && !isSaving && !seriesIdError`). Verified by
  reading: no double-insert path exists. `RecurringEngine.spawnNext`'s
  fallback semantics are unchanged.

---

## 5. Tests added / kept (counts verified by counting, not copied)

- **JVM unit tests: 106 `@Test` functions counted** across 7 files:
  pre-existing **66** (`BrainPersonalizationTest` 15, `CatalogueJsonTest` 9,
  `FormulasTest` 15, `LedgerReconcileTest` 6, `RecurringEngineTest` 9,
  `StoreEconomyTest` 12) **plus 40 new coach tests** in
  `CoachEngineTest.kt` (the sweep counted 40 `@Test` annotations, not 38 —
  the "38" figure in the sweep brief does not match the file). Coach tests
  cover intent routing, time-budget suggestions, affordability boundaries
  and shortfall wording, recommendation reasons, recovery deadlines,
  goal linkage, feedback exclusion/ordering, subject-key stability, and
  style transforms. Test-file named-arg entity constructors were checked
  against `Entities.kt` and match (all params used exist with those names
  and defaults).
- **Instrumented tests: 14 `@Test` functions counted** across 4 files:
  `AppFlowUiTest` 9, `MigrationTest` 1, `StoreUiTest` 4, `TestSetup` 0
  (helpers only). The migration test remains **blocked** until real v9/v10
  schema JSONs are produced on the Mac (see §8/§9) — never hand-write them.
- **None of the 106 + 14 tests were run here** (no Java/SDK). Counts are
  static counts of `@Test` annotations only.

---

## 6. Full static verification results (this VM — no Java/SDK)

Run by the sweep after every edited file, and once over the whole tree at
the end. The scanner proves bracket balance only; it does not prove
compilation.

| Check | Result |
|---|---|
| `tools/v32_scanner.py` (whole tree: `app/src/main` + `app/src/test` + `app/src/androidTest`) | **54 files, 0 unbalanced, totals `()=0 {}=0 []=0`, exit 0.** (43 main + 7 JVM test + 4 instrumented `.kt` files; the new `ChallengeMeta.kt` is included.) |
| `INTERNET` in code | **0 code hits.** Only a comment in `CameraScreen.kt` ("the app has no INTERNET permission") and the manifest comment. Manifest permissions: CAMERA, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED only. |
| `screenGlow` | Shim **deleted** by the sweep. Grep: zero hits anywhere (definition gone, zero call sites remained). All former call sites already used `background(LQColors.Canvas)` or the scaffold black. |
| Full-screen `Brush` backgrounds | **None remain.** Remaining `Brush` usage sites (**11**, plus 3 imports): anatomy scene radial glows/smoke/particles/scanline + 46dp field-node fill (8 sites, `Components.kt`), gated `holographicShimmer` sweep (`Motion.kt`, zero call sites), `ShimmerRow` sweep (`Celebrations.kt`, gated by `showShimmer`), transient `LevelUpTakeover` badge gradient (`Celebrations.kt:373`, 120dp focal badge). None is a page canvas. |
| `Log.` calls in main source | **0.** `setExpedited` **0.** `cancelUniquePeriodicWork` **0** (`cancelUniqueWork` in `Reminders.kt`, as required). `TakePicturePreview` **0.** Gallery pickers (`GetContent`/`PickVisualMedia`/pick intents) **0.** `fallbackToDestructiveMigration` **0.** `allowMainThreadQueries` **0.** |
| Pre-fixed blockers + version | `gradle-wrapper.properties` = `gradle-8.11.1-bin.zip` ✓. `SettingsScreen.kt` line 4 = `import androidx.compose.foundation.border` ✓ (import retained deliberately; no `.border()` call remains in the file besides a comment mentioning it). `app/build.gradle.kts`: `versionCode = 320`, `versionName = "32.0.0-v32"`, compile/target SDK 36, minSdk 26 ✓. |
| Gold token | `LQColors.Gold` = opaque `Color(0xFFFFC94D)` in `Theme.kt`. The V31 malformed transparent value (`0xFFC94D`) had zero callers in V31 (per the audit, which the sweep could not re-verify against V31 — no V31 tree is present here); in V32 the opaque token IS used (prices, gold fills, star ratings) and no caller relies on transparency — a transparent gold would have been invisible, and every current use needs it visible. No caller was found depending on the old value. |
| Routes | **16 `composable(...)` destinations, all present:** `onboarding`, `home`, `quests`, `field/{fieldName}`, `create`, `quest/{questId}`, `camera/{questId}/{kind}`, `cleared/{questId}`, `lost`, `challenges`, `store`, `purchases`, `progress`, `goals`, `profile`, `settings`. No route added or removed in V32. |
| V27–V31 features present (grep) | Recurring/`RecurringEngine`, daily activities, Sanctuary pause (`isPaused`), Aegis shields, coach (`CoachEngine`/`CoachSheet`), concierge picks, weekend special, ledger/`LedgerReconcile`, CameraX screen, onboarding gate, seed gate — all present. |
| Catalogue recount (from the JSONs, not copied) | **129 rewards / 16 categories / 14 blank descriptions / 50 challenges / 0 duplicate ids.** Blank-description ids match V30 exactly: `e006, e013, e017, e018, e019, e025, e026, e027, e028, e030, e031, e032, e033, e034`. Challenge difficulties: 7×1, 34×2, 9×3; every challenge row carries a duration. JSONs untouched. |
| DB version / dependencies | DB `version = 10` (`LifeQuestDb.kt:104`), no migration. No new dependencies: `app/build.gradle.kts` dependency list is the V31 set (AGP 8.10.0, Kotlin 2.0.20, Room 2.6.1, BOM 2024.09.00, WorkManager 2.9.0, CameraX 1.3.4, test-only `org.json` + `room-testing` + UI-test runners). |
| Price-formula duplication in composables | **Found — reported, not fixed (see §8 item 3).** No `rewardPrice` recomputation was introduced by the sweep; the pre-existing sites remain. `Formulas.taskXp`/`taskCoins` calls in composables go through `Formulas` (display of penalties/at-stake XP), not duplicated formulas. |
| `#07070B` / `#241254` in live code | **0.** One historical mention remains inside a comment in `Theme.kt`. Splash XML + system bars are `#000000`. |
| Stale comments / dead APIs | `CascadeEntrance` (zero call sites) and `holographicShimmer` (zero call sites) remain as dead/gated APIs, kept deliberately. The `Models.kt` demand-pricing comment vs settled static pricing, `seedIfEmpty` naming, and dead "Outings" branches (audit F-P2-02) were left untouched. |

**Compile-risk review (read, not compiled — §8 lists what remains):** the
sweep read every flagged candidate. Verified correct by reading and left
unchanged: `LQTextField`'s `TextFieldDefaults.colors` named params (all
exist in the M3 API); `LQBottomSheet` `ColumnScope` forwarding (content
is passed directly to `Column`'s `ColumnScope` content); chip semantics
blocks (present; ordering vs `clickable` unverified without TalkBack —
§8); `14.dp * 52` (`Dp.times(Int)` exists) and `dp.toPx()` inside
`DrawScope`/`PointerInputScope` (both are `Density` receivers);
`return@LQConfirmDialog` / `return@LQDestructiveButton` /
`return@LQPrimaryButton` / `return@Button` (valid return labels for
lambdas passed to those composables); `CoachEngine` comparator chaining
(`compareByDescending(...).thenBy(...)`); `BrainEngine.recommendActivitiesForPlayer`
first parameter is nullable (`QuestEntity?`, so the `null` passed by
`CoachEngine` is legal); `CoachIntent.entries` (fine on Kotlin 2.0.20);
`PersonalizationPrefs` `getStringSet`/`putStringSet` (correct signatures,
defensive copies); Create's `goHome` (`popUpTo("create") { inclusive =
true }` from the Create screen itself); QuestDetail's `LazyRow`-in-column
(pre-existing chip row, height bounded by its content);
`StaticAnatomyFrame` (`painterResource(R.drawable.anatomy_home)` exists,
`AbilityEntity.score` is a `Double`, `.toInt()` used correctly);
`Modifier.weight(1f)` uses (all checked call sites sit inside a
`RowScope`/`ColumnScope`, including `LQFilledChip`/`LQFieldChip`/
`LQMetricTile` weight passed as the `modifier` argument from within a
row); `ModalBottomSheet` `containerColor` (named param exists); local
`fun` declarations inside composables in `LostScreen`
(`completeLostChallenge`/`useShield`) and elsewhere (legal Kotlin;
they re-read fresh state before spending — see §1 row 15); test
constructors (match `Entities.kt`). The one genuine fix from this review:
the fully-qualified `LQCardVariant.RAISED` in `LostScreen` was replaced
with a normal import. Everything else in this paragraph is a reading
judgement, not a compile result.

---

## 7. Unresolved issues + known gaps + Mac compile-check candidates

1. **No build, test, or device run anywhere in V32.** The single biggest
   open item. Everything in §6 is static. The Mac checklist in §8 is the
   gate; do not ship on this document alone.
2. **Migration test blocked.** No `app/schemas/` and no
   `androidTest/assets/` exist in this tree. The owner must build this
   tree (for `10.json`) and a pre-V27 tree (for `9.json`) and copy both
   real JSONs in, per `release/RELEASE_CHECKLIST.md` §5. Never hand-write
   them. (Also still true: Play Console version-code history for 310/320
   unchecked; privacy-policy URL/owner details missing; closed-test
   requirement if applicable — all owner/Console actions, see
   `release/KNOWN_ISSUES.md` §A.)
3. **Price-path duplication remains (G.2, narrowed).** Same value today,
   drift risk only: `HomeScreen.kt:643,647` and
   `QuestClearedScreen.kt:129,319,386` call
   `Formulas.rewardPrice(basePrice, rarity, 0)` directly instead of
   `StoreEconomy.priceOf`; `BrainEngine.priceOfReward` (`Brain.kt:715`,
   private) duplicates the same computation for recommendation scoring/
   sorting. `RewardEngine.dailyDynamic` sorts by raw `basePrice`
   (ordering only, not a displayed price). Fix shape: route all of them
   through `StoreEconomy.priceOf()` — deliberately NOT done by the sweep
   (engine-adjacent refactor, no compile need, no user-visible difference
   today).
4. **Coach route gaps (by design, documented).** No create-prefill route
   and no reward deep-link. Coach bodies describe both honestly. Adding
   either route is a product/navigation decision for a later version, not
   a V32 omission to paper over.
5. **Chip/semantics + accessibility verification outstanding.** Custom
   clickable boxes without `Role.Button` remain in places the shared chips
   did not replace (e.g. Create difficulty/goal rows, Profile tools rows,
   QuestBoard timeline rows, Progress month-calendar cells); `StatusChip`
   overloads are plain rows (non-interactive badges — surrounding text
   must carry the status); `semantics { role/stateDescription }` placed
   *before* `clickable` in the shared chips is unverified for TalkBack
   (the clickable may or may not preserve the role — needs a TalkBack
   pass, not a guess). Contrast is computed (`darkenFill`/`contrastOn`),
   never measured: check white-on-darkened-amber/red, black-on-bright
   field colours, and 11sp captions at the largest font scale on device.
6. **Raw enum names remain in composite meta lines.** The sweep fixed
   every field *chip/badge/tile/title* to short labels, but composite
   "field · difficulty · minutes" lines still show raw enum names
   (`QuestCard` subtitle, Home next-up/timeline subtitles, Lost dead-history
   rows, QuestDetail hero + "Category · Difficulty" bubble, QuestBoard
   challenge line, Progress field legend, Create difficulty tier names).
   Follow-up: one shared pretty-label helper for difficulty/status too, or
   accept the meta lines as-is. Content descriptions that embed
   `field.name`/`status.name` (QuestBoard row descriptions, anatomy node
   descriptions) were left as keys, not display text.
7. **Goals 2-per-row clipping — measured, not device-verified.** At 360dp
   with 16dp screen padding + 16dp card padding, each chip is ~144dp wide;
   ~54dp is fixed (28dp padding + 18dp icon + 8dp gap), leaving ~90dp for
   text. "PERSONAL_GROWTH" at `labelLarge` needs ~128dp and would have
   overflowed; "Growth" needs ~51dp and fits. At the largest font scale
   even "Creativity" (~85dp at default scale) is tight — the device check
   in §8 must confirm. (Measurement uses approximate 14sp glyph widths;
   it is arithmetic, not a screenshot.)
8. **Release docs still say V31/8.11.** `release/RELEASE_CHECKLIST.md`
   §2.1 and `release/PRE_RELEASE_AUDIT.md` still reference Gradle **8.11**
   and the `LifeQuestV31` folder; the tree's wrapper properties already
   declare **8.11.1**. The owner must follow the 8.11.1 step in §8, not
   the checklist's literal 8.11 step (which would regenerate the wrapper
   to 8.11), and reconcile the release docs. The sweep did not edit
   `release/` (out of scope).
9. **Wrapper jar still missing.** Only `gradle-wrapper.properties`
   exists; no `gradle-wrapper.jar`. The Mac step in §8 generates it.
   `app/schemas/` does not exist yet (see item 2).
10. **First compile-check candidates for the Mac (from reading, not
    errors):** `LQTextField` `TextFieldDefaults.colors` named params;
    `LQBottomSheet` `ColumnScope` forwarding; chip `semantics` blocks;
    `darkenFill`'s float `Color` constructor; `SettingsScreen` local
    functions declared inside the composable (`savePersonal`,
    `rescheduleAfterWindowChange`, `rescheduleQuests`) capturing state;
    Home's `setActivityEnabled`; Room `withTransaction` resolution in
    Onboarding; deep-link `popUpTo("home")` + `launchSingleTop`;
    Room `EXISTS`→`Boolean` mapping in the gate; unused-parameter/import
    warnings (e.g. `accentColor` in `GlassQuestCard`/Uniform tiles —
    warnings only, no `-Werror`; do not remove parameters for cleanliness).
    A missing import can masquerade as many errors — count root causes,
    not error lines (the V30 `Box`-import lesson).
11. **Carried-forward V31 known issues** (unchanged by V32, see
    `release/KNOWN_ISSUES.md` for the full list): no full export/import;
    `allowBackup=false` (lost phone = lost data without the user's own
    device backup); DEAD-quest evidence never auto-deleted (no settlement
    date, schema frozen — privacy copy already states this); notification
    timing/quiet-window/reboot behaviour, camera flows, API-36
    edge-to-edge, R8/minify safety, and splash handoff are all
    device-unverified; the 88-row QA matrix is all PENDING.

---

## 8. Mac verification checklist (exact — owner actions, in order)

Environment: MacBook Air M4. Android Studio (Apple Silicon). **JVM: use
JDK 21** — in Android Studio, Gradle settings → "Use JVM 21" (any JDK
≤23 works; **Java 25 breaks Gradle 8.11.x sync** — this was the V31 sync
failure root cause). SDK 36 must be installed.

1. From inside `LifeQuestV32`, run `gradle wrapper --gradle-version
   8.11.1` (generates the missing `gradle-wrapper.jar`; do NOT use the
   `release/RELEASE_CHECKLIST.md` §2.1 literal `8.11`), then
   `./gradlew --version` — must print Gradle **8.11.1**.
2. Clean build: `./gradlew clean assembleDebug` (fix compile errors
   starting from §7 item 10; count root causes, not error lines).
3. Run JVM tests: `./gradlew :app:testDebugUnitTest` — expect the 106
   counted tests (66 pre-existing + 40 coach); record failures verbatim,
   do not edit tests to pass.
4. Migration test (blocked until schema JSONs exist): build this tree
   for `10.json`, build a pre-V27 tree for `9.json`, copy both real JSONs
   into `androidTest/assets/` per `release/RELEASE_CHECKLIST.md` §5, then
   run the instrumented suite (14 tests) on a device/emulator.
5. Verify Play Console version-code history for **310 and 320** on every
   track before any upload. Do NOT rename to `1.0.0` without checking.
6. Sign the bundle (no keys in this tree); fill + host the privacy
   policy; finish Console declarations (Data safety vs the merged
   manifest after a real build, listing assets, content rating,
   12-tester/14-day closed test if applicable).
7. Run the **88-row manual QA matrix** (`release/MANUAL_QA_MATRIX.md`) on
   real hardware: API 26, API 33+, API 35, API 36, **plus a budget phone**.
   Include TalkBack pass over chips/dialogs, largest-font + 360dp-width
   checks (Goals chips, sheet CTAs, chart labels), and contrast checks
   for small labels on filled surfaces.
8. Screenshot-check every page at compact width + largest font scale
   against brief §8 (true-black canvas, filled components, one primary
   action per page, no clipping/overflow) before any release claim.

**P2 backlog (unchanged by V32):** weekly planning/calendar, full
export/import, widgets, extra notification actions, decorative variants,
routine overview (V27 filter covers the core need), challenge
difficulty/duration in stored data (needs a schema change — not V32).

---

## 9. Invariants preserved (verified by reading/grep, not by running)

Offline-first (no `INTERNET` permission, no remote AI/accounts/analytics/
ads/cloud, no uploads); DB v10 with no migration and no destructive
operation; quest state transitions, edit/lock window, evidence
requirements, task XP/coin formulas, penalties, recovery, level
progression, recurring quests, goal bonuses, reward prices, reward gates,
voucher expiry, store refresh, and transaction-ledger semantics
untouched; hidden worth before completion (only the documented Home
suggestion-card coin preview exception); every purchase/completion via
the existing transactional engines with idempotency checks; detail-first
buying (no first tap can purchase); camera-only evidence in private
storage, no gallery; all 16 routes preserved; catalogue JSONs and PNGs
untouched; anatomy field-node geometry and pre-coloured PNGs untouched;
real rewards only. No zip was created by the sweep, per the brief.
