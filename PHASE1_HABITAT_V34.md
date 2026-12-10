# PHASE1_HABITAT_V34.md — Phase 1 of the RPG overhaul, offline + realistic (same version 340 / 34.0.0-v34)

The user chose "keep it offline + realistic, Phase 1 first" after
inspecting MainActivity/build.gradle. Phase 1 is ONLY: spec §1
(colour tokens, ambient background, glass card) + the mascot
habitat on Home (spec §2A items 1–5, adapted). No internet, no
API keys, no fictional stats, no new screens, no formula, price,
ledger, route or catalogue change. The database, the spec PDFs'
rules and every existing screen are untouched.

## Theme.kt — spec tokens, additive

Nine spec §1 tokens added to `LQColors` with the spec's exact
values (`VoidBlack #07090E`, `ObsidianSurface #111622`,
`GlassSurface #CC192132`, `NeonViolet #8B5CF6`,
`CyberCyan #06B6D4`, `SolarGold #FACC15`,
`CrimsonDanger #EF4444`, `EmeraldVitality #10B981`,
`AmberWarning #F59E0B`). No existing token was renamed or
revalued, so every existing screen looks exactly as before. New
habitat/ambient/glass code uses the new names.

## ReactiveAmbientBackground (new file, core/ui/AmbientBackground.kt)

- `MascotMood` (THRIVING / WARNING / CRITICAL) derived from the
  shared `AnatomyState` — today's REAL counts only. PAUSED maps
  to THRIVING (rest, never critical).
- Three radial-gradient circles on a background Canvas, low alpha
  so content stays readable. Colours crossfade over 1200ms
  (`animateColorAsState`) on a mood change: Emerald/Cyan,
  Amber/Orange, pulsing Crimson/Magenta (pulse held still under
  reduced motion). No blur, no RenderEffect, no per-frame
  allocation. Drawn first in Home's root Box, behind the
  transparent scrolling Column.

## GlassBentoCard (new file, core/ui/GlassBentoCard.kt)

- 24.dp corners, `GlassSurface` fill, 1.5.dp diagonal gradient
  border (bright accent + white glint top-left, fading divider
  bottom-right), 10.dp coloured shadow. Modifier order copies the
  dock's proven pattern (shadow, fill, border, clip) so the clip
  cannot eat the shadow. Optional tactile `onClick` via the shared
  `bounceClick`; without it, a plain container.

## MascotHabitat (new file, core/ui/MascotHabitat.kt)

Wraps the existing `AnatomyStage` — figure, field ring, nodes,
progress arc and clip-rect health fill are untouched inside:

- Breathing & levitation: the stage bobs ±12px and scales
  0.97–1.03 on a 2200ms sine loop, graphicsLayer only.
- Ground shadow: a soft oval under the stage (never over the
  figure's own ground rings) that shrinks/fades as the mascot
  floats up and grows as it sinks. It reads because it sits on
  the glass card's fill.
- Aura rings: three dashed arcs behind the figure, mood-coloured,
  rotating; critical spins ~3x faster. Still under reduced
  motion (resting angles, no rotation).
- Shockwave: one expanding ring when the mood changes (skipped
  on first composition and under reduced motion).
- Petting: press-and-hold the figure (see below) for a
  squash-and-stretch jump (520ms spring), floating hearts and
  lightning bolts drawn as text glyphs (deterministic per pet,
  ~950ms), and one long-press haptic. A quick tap still opens
  Progress exactly as before — petting never steals navigation.
  The day/night skybox, video stage and the other 15 animations
  are NOT in Phase 1; they belong to Phase 2.

## AnatomyStage — one additive parameter

- New `onPet: () -> Unit = {}` parameter (single call site:
  Home). The figure Box now uses `combinedClickable` (tap =
  `onBodyTap`, long-press = `onPet`) with the required
  `@OptIn(ExperimentalFoundationApi::class)`. Tap behaviour,
  fill, ring, nodes and arc are unchanged.

## HomeScreen wiring

- Ambient background behind the whole page (both branches).
- The animated branch wraps `AnatomyStage` in `MascotHabitat`
  inside the glass card. The reduced-motion branch keeps the
  untouched `StaticAnatomyFrame` (still, readable, same status)
  — habitat motion must never appear on the reduced-motion path.

## Deliberate deviations from the literal spec

- No `R.raw.mascot_intro` ExoPlayer stage, no Media3 dependency:
  the intro video keeps its working TextureView/MediaPlayer
  wiring (the VideoView version played sound over a black
  screen; composing the app under the video lagged this phone).
- No HP/Mana bars, no boss/skill/chest systems: those are
  fictional mechanics, declined with the offline+realistic
  choice. The mood comes only from today's real quest counts.
- No `GlassBentoCard` rollout across all screens: Phase 1
  proves the card on the habitat only; the rest of the app
  keeps its settled filled components.

## Verification (static only)

- String-aware scanner: 72 files (69 + 3 new), 0 unbalanced.
- Grep audit: all new symbols present; no TODO/placeholder;
  imports verified (no unused `delay` import left in the
  habitat file; `ExperimentalFoundationApi` opt-in present).
- No compile here (no Java/Android SDK) — the Mac rebuild is
  the proof. No TODO/placeholder added.
