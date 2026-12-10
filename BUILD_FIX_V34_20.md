# BUILD_FIX_V34_20 — Phase 2 visibility fixes

Same version **34.0.0-v34, versionCode 340, DB v11**. No migration.
No rules, formulas, prices, routes, or catalogue changes.

User report (2026-10-28): quest submit works after FIXED-19, but the
Phase 2 features (sky, "other flows") are not visible on the phone.
This round fixes what was actually invisible, and audits the rest.

## Defect 1 — Habitat layers collapsed to zero height (root cause of the missing sky)

File: `core/ui/MascotHabitat.kt`.

Evidence: the sky Canvas, the aura-rings Canvas, the mood-change
shockwave Canvas, and the pet-burst overlays all used
`Modifier.fillMaxSize()` as direct children of a
`Box(Modifier.fillMaxWidth())` whose height comes only from the stage
child (`AnatomyStage`, 440dp). That Box sits inside `GlassBentoCard`
inside Home's vertically scrolling Column, where the height constraint
is unbounded. In an unbounded dimension `fillMaxSize` falls back to
the minimum constraint (0), so all four layers measured 0dp tall and
were never drawn at all. This matches the phone report exactly: the
mascot still breathed (graphicsLayer on the stage Box) and the ground
shadow still showed (explicit 18dp height), but no sky, no rings, no
pet hearts, no shockwave.

Fix: all four layers now use `Modifier.matchParentSize()`, which Box
measures last, at the size determined by the other children (the
440dp stage). `matchParentSize` is a member of `BoxScope` — it needs
NO import. This was verified against the official `BoxScope` API
reference before shipping (same family as the `awaitPointerEventScope`
lesson: a scope member must never be imported as a top-level
function). No call sites, palettes, timings, or geometry changed.
Sky values are the FIXED-18 ones (gradient alphas 0.32/0.22, stars
1.8–3.6px, seed 42, 24 stars, held twinkle 0.85).

## Defect 2 — "+5 coins" text landed off-screen right

Files: `core/ui/FloatingCombatText.kt`, `feature/home/HomeScreen.kt`.

Evidence: the floating-text Box used `fillMaxWidth()` with centred
text, shifted by `translationX = start.x - 60.dp`. The text therefore
centred at (parentWidth / 2 + start.x − 60dp) — about 120dp right of
the tapped row on a 360dp phone, partly off-screen. The KDoc already
said "fixed 120.dp-wide centred box"; the code did not do it.

Fix: the Box is now exactly `width(120.dp)`, so its centre lands on
the spawn point. The spawn point itself was also fixed: Home recorded
the row's TOP edge (`Offset(width / 2, 0)`); it now records the row
centre (`Offset(width / 2, height / 2)`). Rise (70dp), timing
(900ms), scale, and fade unchanged. Spawn wiring (reminder check-off,
fallback at screen centre 40% height) unchanged.

## Defect 3 — The Phase 2 burst change hit dead code

File: `core/ui/Celebrations.kt`.

Evidence: `HoloCelebrationBurst` (56 orbs, palette including
CyberCyan) has ZERO call sites anywhere in the tree — the Phase 2
"48→56 orbs + CyberCyan" change was invisible by construction. The
celebration surface that actually runs on quest clear is
`QuestClearedCelebrationOverlay` (75 particles), whose palette had no
CyberCyan.

Fix: CyberCyan added to the overlay's palette (after CoinGold).
`HoloCelebrationBurst` itself is left untouched — it is an unused
Turn-1 API with no call sites to break, and the Cleared screen must
not run two particle systems at once.

## Visibility bumps (no defect — values were just too faint)

- `CriticalVignette` (HomeScreen.kt): peak alpha 0.08 + 0.22·beat
  (max 0.30) → 0.10 + 0.28·beat (max 0.38); reduced-motion hold
  0.10 → 0.12. Timing, double-beat keyframes, and the once-per-entry
  double-thump haptic unchanged.
- Dock spotlight beam (Components.kt `LifeQuestDock`): 8dp tall at
  0.55 alpha → 10dp tall at 0.75 alpha. Same width, offset, and
  spring as the sliding pill.

## Audited, no fix needed

Read and verified present/wired, unchanged in this round:

- Sky palettes by real clock hour (dawn/day/dusk/night + stars),
  aura-ring geometry and rotation speeds, breathing (2200ms sine)
  and pet jump (520ms), shockwave timing.
- `TouchTilt`: observes without consuming; ±7°; `cameraDistance`
  matches the tree convention (`12f * density`).
- Swipe-to-open: navigates to `quest/{id}` on StartToEnd, returns
  false (snaps back), never completes or pays. Slash background
  bounded inside the dismiss box.
- `MascotVideoStage`: vignette Canvas is in a screen-bounded Box;
  Skip pill, 12s timeout, once-per-launch contract unchanged. No
  waveform bars (MediaPlayer exposes no audio analysis).
- Odometer HUD: `RollingOdometer` via the `valueContent` slot on all
  three Home stat tiles.
- Shimmer + stagger: locked DreamCards wrapped in
  `staggeredEntrance + holographicShimmer`; `itemsIndexed` stagger
  in all six Store sections and the Purchases list.
- `ReactiveAmbientBackground`: first child of Home's bounded root
  Box; shows through the background-less scroll Column.
- `GhostXpBar` wave/crest/bubbles: FIXED-18 values kept.
- Dock pill glide, tab jump, and badge pop unchanged.

## Verification

- String-aware scanner (`tools/v32_scanner.py`): 0/0 unbalanced on
  74 files under `app/src`.
- Zero `getStateFlow` call sites remain in the tree (FIXED-19
  handoff untouched). No new TODO/placeholder (the one grep hit is
  a pre-existing comment stating a V28 TODO is resolved).
- `versionCode 340` / `versionName 34.0.0-v34` unchanged. No DB
  migration. Rules, formulas, prices, ledger, detail-first buying,
  camera evidence, routes, and catalogue untouched.
- NOT compiled or device-tested here: no Android SDK / Java on
  this machine. Mac rebuild required.

## Proof spots (check on the phone)

1. Home in daytime: blue/cyan sky glow behind the mascot. At night:
   dark sky with twinkling stars. At dawn/dusk: peach/gold or
   violet/orange glow.
2. Aura rings slowly turn around the mascot; they turn red when a
   quest is lost today.
3. Long-press the mascot: hearts and bolts burst upward + one
   haptic thump.
4. Tick a daily reminder: "+5 🪙" floats up from the middle of
   that row.
5. Swipe a quest row right: gold slash + the quest detail opens.
   Nothing is completed or paid by the swipe.
6. Clear a quest: the celebration burst now includes cyan orbs.
7. When a quest is lost today: red edge vignette pulses with a
   double beat + double thump, once.
