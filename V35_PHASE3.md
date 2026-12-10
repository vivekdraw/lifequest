# V35_PHASE3 — Illustrations + motion + documentation story cards (V35 Phase 3)

Phase 3 of the approved V35 plan ("Build it all, buffs included").
Same 35.0.0-v35 / versionCode 350, DB 13 — NO migration, NO new
entities, NO new Room fields, NO new permissions, NO new routes or
screens, NO internet. No reward, streak, buff, penalty, formula,
price, or notification logic changed anywhere. All work in
`LifeQuestV35`; `LifeQuestV34` verified byte-identical to its
FIXED-26 zip. Nav transitions in MainActivity untouched; shared
transitions stay hub-scoped (none added). Zero feature deletion is
the governing rule — see the inventory in §1.

## 1. Section inventory — before / after (identical)

Routes (23, MainActivity untouched): onboarding, home, quests,
create, quest/{id}, cleared/{id}, camera, lost, challenges, store,
purchases, progress, goals, profile, settings, intelligence, forge,
focus, focus/{questId}, character, reflection, trophies. Dock tabs
unchanged (5).

- **Home:** greeting row, GhostXpBar, ChronoQuarterBanner, habitat +
  figure, today's list, suggestion card, reckoning overlay, hairline,
  ReactiveAmbientBackground — all present. ADDED: QuarterSky layer
  (behind content, over the mesh — see §4) + aura pedestal around
  AnatomyStage.
- **Hub:** arc, hero + Orb, error/loading states, 10 bento tiles,
  all 7 tool sections, capacity, More-tools, disclaimer — all
  present. ADDED: QuarterSky behind content (own minute tick).
- **Onboarding:** all 7 steps, titles, inputs, buttons, save/skip
  semantics — all present (see §3). ADDED: emblem header, dot
  indicators, AnimatedContent step transitions; the static mascot
  header box was replaced by the emblem (presentation only).
- **Profile:** hero scanner/paused/static branches, header card,
  best row, level, rank ladder, best-day, year card, radar,
  abilities, badge grid, CoachThought, roadmap, notifications,
  Tools, About-you, Save, all explainers — all present. ADDED:
  5 explainer accordions (default expanded, text verbatim) +
  cascade + scanner pedestal.
- **Store:** all sections, tiles, filters, detail sheets, buy flow,
  insufficient-funds shake, shimmer, press-scale, burst — all
  present. ADDED: rarity aura gradients, sheet entrance, 7 empty
  emblems.
- **Purchases:** voucher wallet, tabs, search, tier/favourites,
  feedback, ledger line — all present. ADDED: 7/30-day/All spend
  chips (totals only; voucher list NOT filtered) + 3 tab emblems.
- **QuestBoard:** date strip, filters, search, quarter chips,
  chart, rows, drawer, navigation — all present. ADDED: tapestry
  strip under the chart, drawer schedule line, 4 empty emblems.
- **Character Sheet / Field Detail / Goals / Challenges /
  Settings / Create:** all content present. ADDED: cascade
  stagger + (Character Sheet) mascot pedestal.
- **Intro video, Lost, Progress, QuestDetail, Camera, Cleared,
  sheets:** untouched except where §5 records a deliberate skip.
- **Catalogue:** rewards_catalog.json + challenges_catalog.json
  untouched (129 + 50 entries). All store items, history metrics,
  and recorded awards render from stored values only.

## 2. Slice A — Illustrations library (new file, nothing else)

`core/ui/LifeQuestIllustrations.kt` (new, 745 lines): `QuarterSky`
(3 mountain layers, per-quarter celestial body, 1200ms colour
morph via animateColorAsState, no tick/clock, drawWithCache,
caller-sized); `DocEmblem` + `DocEmblemKind {QUEST, STORE,
SHIELD, COMPASS, SPARK}` (5 geometric motifs, one 24s rotation
transition, static under reduced motion); `MascotAuraPedestal`
(aura drawn first on a matchParentSize layer, content untouched —
no tint/filter ever). One private accent mapping, values identical
to the banner's, KDoc naming the three existing private copies
deliberately not touched. Deterministic seeded positions, no
Random, ≤24 particles.

## 3. Slice D — Documentation story cards + cascade

- **Onboarding:** emblem header per step (SPARK/COMPASS/QUEST/
  SHIELD mapped to step subjects; STORE unused), ±6dp parallax
  shift via animateDpAsState, 7-dot indicators (width + colour
  animate, snap under reduced motion), `AnimatedContent` step
  transitions (fade + 1/6-width slide, direction-aware; instant
  under reduced motion; no sizeTransform, no factory labels).
  **No HorizontalPager:** step content is variable-height in a
  scrolling Column with a weight(1f) footer, and a swipe path
  would add a second navigation machine beside the button-only
  Back/Next/Do-this-later/Skip-tour semantics — AnimatedContent
  preserves the exact state machine. (No step hard-gates today;
  the pager was still rejected on layout + dual-navigation
  grounds.) `LinearProgressIndicator` converted to the Float
  form (it used the lambda form — a latent 1.7.2 error).
  Removed imports (Image/painterResource/R/CircleShape) have
  zero remaining uses.
- **Profile accordions:** Difficulty unlocks, Privacy & evidence,
  Sanctuary & Streak Shields (whole blocks), Celebrations
  explainer paragraph only, Badge cabinet blurb only — each in
  `ProfileExplainerAccordion` (chevron header, AnimatedVisibility
  expand+fade, no labels, rememberSaveable, default expanded).
  Mode chips and badge grid stay outside, always visible. All
  text verbatim; spacers kept outside accordions.
- **Cascade:** `Modifier.staggeredEntrance` (existing helper,
  never redeclared) applied to CharacterSheet, FieldDetail,
  Goals, Challenges, Settings (via `SettingsSection`
  staggerIndex), Create (via `EditCard` staggerIndex; CTA +
  footnote unstaggered so the primary action is never hidden),
  Profile. Skipped with reasons: Lost (entry shake + vignette
  own the entrance), Progress (~12 AnalyticsTab sections with
  no container + heatmap Canvas; partial stagger would be
  inconsistent), QuestDetail (Bubble rows have no modifier
  slot; action area owns its motion), QuestBoard (already has
  staggerInModifier + Slice C's chart stagger), Camera/sheets/
  Onboarding/Cleared/component files (functional, sheet, own
  animation, celebration, or not screens).

## 4. Slice B — Quarter skies + mascot auras; intro SKIPPED

- **Home sky:** `QuarterSky` after `ReactiveAmbientBackground`,
  before the scrolling Column, quarter = Home's existing
  `reckoningQuarter` (60s reckoning tick, no new clock).
- **Hub sky:** `QuarterSkyBackground` wrapper with its own 60s
  delay loop deriving the quarter — only the sky recomposes;
  the hub's frozen entry-time quarter deliberately NOT reused.
  The Column's opaque Canvas background was removed (sky draws
  the background); the `background` import was removed with
  its only use (zero `.background(` uses remain in the file).
- **Pedestals:** Home `AnatomyStage` inside the habitat lambda
  only (habitat itself NOT wrapped — it already draws aura
  rings; `MascotHabitat.kt` untouched); Profile
  `BiometricAnatomyScanner` figure layer (backplate/scanline/
  breathing preserved, PNG never tinted); Character Sheet
  mascot `Image` (size/clip unchanged). Hub has NO mascot —
  none invented. Taps/pet behaviour preserved everywhere.
- **Coordinator wiring fix (mesh preservation):** both
  backgrounds start with an opaque full-screen fill, so the
  prescribed stacking hid the mood-reactive mesh. Added a
  defaulted `drawBaseGradient: Boolean = true` parameter to
  `QuarterSky` (skips only its base-gradient rect); Home passes
  `false`, so sky art layers OVER the mesh and both stay
  visible. Hub keeps the default (no mesh there). No Slice A
  caller breaks (defaulted param).
- **Intro video: NOT BUILT.** A crossfade needs the NavHost
  composed underneath the video (forbidden — that isolation
  fixed the V34-FIXED-2 lag bug); the stage is already framed
  (void bars + radial vignette + Skip). Any call-site wrapper
  would fight the vignette or resize the TextureView frame.
  `MainActivity.kt` / `HolographicMascot.kt` byte-untouched;
  gate, MediaPlayer lifecycle, tap-to-skip unchanged.
- **Known gap (deliberate):** Home's reduced-motion
  `StaticAnatomyFrame` branch has no pedestal — the frame is a
  card (aura would size to the card, not the figure, and hide
  behind its surface). The animated branch is covered.

## 5. Slice C — Store + history motion (reuse first)

Reuse audit (all verified in code): `RollingOdometer` NOT wired
— Store already animates its balance via `AnimatedOdometerText`
and the odometer needs a CelebrationMode the Store does not
hold; swapping working animation for restructuring was
declined. `CoinBurstParticles` already on the purchase path in
its own file — not copied. Shimmer + press-scale composed
with, not rebuilt. `QuarterBreakdownChart` built on, not
duplicated; its private accent mapping not copied a fifth
time. `animateItem` NOT added — the in-code comment decision
(stagger + animateItem would double-animate on filter
switches) was honored; no `animateItem` exists in the tree
outside that comment.
- **Rarity aura:** first child `Box` in `StoreTileCore`'s
  `TactileCard` content (BoxScope, so `matchParentSize`
  resolves): static vertical gradient, rarity colour
  0.20f→0.07f→transparent, behind art/text, legibility-safe.
- **Detail sheet:** `ModalBottomSheet` verified separate-window
  (hosted in a Dialog) — no `SharedTransitionLayout` added
  anywhere; polish is inside-sheet only (`AnimatedVisibility`
  entrance on the front-face Column, no labels; reduced motion
  = instant fadeIn; `VoucherDetailSheet` deliberately without
  it). Content, prices, flip/fly celebration, dismiss identical.
- **Tapestry:** PurchasesScreen spend chips 7 days / 30 days /
  All (default All), totals from `PurchaseEntity.at` with the
  existing `sumOf { pricePaid }` pattern; voucher list NOT
  filtered (only totals change). QuestBoard chart card gains a
  per-quarter tapestry strip (label, finished count, summed
  RECORDED xpAwarded/coinsAwarded) + `staggeredEntrance(0)` on
  the card; rows keep existing `staggerInModifier`; drawer
  gains a "Scheduled: HH:mm – HH:mm" line from recorded times.
- **Empty emblems** (existing empty states only, via private
  helpers; shared `LQEmptyState` untouched): Store 7, Purchases
  3, QuestBoard 4. No new empty screens; specials shelf and
  ledger inline note left emblem-free (not empty states).

## 6. Verification (coordinator, independent)

- Build-audit skill reread before verifying. Scanner
  `tools/v32_scanner.py`: 0/0 on 95 files.
- Diff vs the V35-FIXED-2 zip: exactly 15 changed files
  (Components, CharacterSheet, FieldDetail, Goals, Home,
  Hub, Challenges, Onboarding, Profile, Settings, Create,
  QuestBoard, Purchases, RewardDetail, Store) + 1 new file
  (LifeQuestIllustrations.kt) + this note. No file deleted;
  MainActivity, LifeQuestDb, entities, DAOs, manifest,
  assets, catalogue JSONs, Phase 1/2 files (HubBentoTile,
  LifePulseOrb, QuarterEngine, QuarterHourglassArc) untouched.
- Greps: no `label =` on expandVertically/shrinkVertically/
  fadeIn/fadeOut/slide factories anywhere in the tree (only
  animate*AsState / infiniteTransition / UI label params,
  which accept labels); no sizeTransform; no getStateFlow;
  no TODOs in changed/new files; no FQN extension calls in
  added lines; no SharedTransitionLayout/sharedElement; no
  INTERNET permission (manifest carries only the "No
  INTERNET permission" comment); versionCode 350, DB 13,
  all 13 migrations in order, no new migration.
- Deletion proof: hub diff (whitespace-insensitive) shows
  only sky wrapper + background removal + imports; onboarding
  Skip-tour/title/progress all present (moved, not removed);
  Profile removed lines are structural wrappers only; all
  routes, sections, catalogue entries, and recorded-award
  displays confirmed present.
- Import audit per edited file done (slices + coordinator
  spot-checks: TactileCard BoxScope for matchParentSize,
  hub `background` import removal safety, DocEmblem call
  args, AnimatedVisibility/AnimatedContent structures).
- NOT compiled, NOT unit-tested, NOT device-tested here (no
  Android SDK/Java). Mac build + tests required; the streak
  gap (Phase 1) is unchanged by this round.

## 7. Phone proof spots (check order)

1. Home at a quarter boundary: sky art (sun/orb/eclipse/stars
   + mountains) behind content AND the mood mesh washes still
   visible; mascot pedestal glow sits behind (never over) the
   figure; taps/pet still work.
2. Hub: sky behind tiles, follows a boundary crossed while
   the hub stays open; tiles/sections behave exactly as Phase 2.
3. Profile → scanner pedestal; Character Sheet → mascot
   pedestal; both PNGs untouched, cyan eyes, no tint.
4. Onboarding (fresh install path): emblem header + dots per
   step, slide transitions, all 7 steps + Skip tour + save
   behave as before.
5. Profile explainers: all 5 accordions open by default,
   collapse/expand on tap, text complete; Save + navigation
   unchanged.
6. Store: rarity aura behind card content, shimmer/press/
   shake/burst unchanged; detail sheet opens with a gentle
   entrance; empty categories show emblems.
7. Purchases: spend chips change totals only; vouchers,
   feedback, tabs unchanged. QuestBoard: tapestry strip
   numbers match recorded awards; filters/search/drawer
   unchanged.
8. Reduced motion / celebrations Off: skies static, tiles
   and accordions snap, Orb/habitat calm, no stagger delay.
