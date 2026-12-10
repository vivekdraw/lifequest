# TURN1_MOTION_V34.md — Duolingo-Tier Motion, Turn 1 (same version 340 / 34.0.0-v34)

Turn 1 of the 4-turn Motion & Store Overhaul brief. Built
additively on V34-FIXED-5: no existing API was renamed,
removed or retyped; every existing call site compiles
unchanged. **Nothing was compiled or run here** (no
Java/Android SDK) — needs a Mac rebuild; the new pieces are
not yet wired to any screen (wiring is Turns 2–4), so this
build should look and behave exactly like V34-FIXED-5 on the
phone. That is the stability check for this turn: if anything
looks different, something regressed.

## What was built

**`core/ui/Motion.kt`** — `DuolingoMotion` spring vocabulary:
`PopSpring` (0.45 / 450), `SpatialGlideSpring` (0.82 / 320),
`TactileSpring` (0.55 / 600, Dp targets), each with a Dp
variant where a layout target needs it; `AnticipationRotation`
(-4/4/-6/6/0 deg) + `AnticipationScale` (1.0/1.08/1.0) 450 ms
keyframes specs; `TabJump` keyframes; `Modifier.anticipationShake`
runs rotation + scale together once and calls `onFinished`.

**`core/ui/Theme.kt`** — `Color.tactileLipColor()`: the one
lip-derivation rule (`darkenFill`), so every tactile surface
derives its lip the same way. No new colour tokens; the
Midnight Holographic tokens from V34 Turn 1 already cover the
brief's palette.

**`core/ui/Components.kt`** — `TactileButton` (fixed-height
3D button: darker lip behind, face slides down into it on
press, haptic on press-down, no ripple); `TactileCard`
(same mechanic, content-sized); `AnimatedOdometerText`
(Long + Int: per-digit vertical slide, unchanged digits do
not animate, non-digits static); `LifeQuestDock` + `DockTab`
(floating glass pill dock, sliding neon pill on a Dp spring,
squash-and-stretch tab jump, badge bubble with pop scale).
`AnimatedCounterText`, `LQPrimaryButton` etc. untouched.

**`core/ui/HolographicMascot.kt`** — `MascotState`
(HOLOGRAM_IDLE / SHOPKEEPER_CURIOUS / VICTORY_HYPE /
DEFEAT_DROOP) + `LifeQuestMascot(state, excited,
reducedMotion)`: two-canvas state machine reusing the header's
silhouette/cone/eye proportions. Idle: pulsing beam, 4
floating holo glyphs, rising motes, blink + gaze tracking.
Shopkeeper: peeks over a store counter, gold coin eyes +
widen when `excited`. Victory: squash-and-stretch jump cycle,
pulsing aura rings, floating +XP holograms. Defeat: slump +
tilt, half-closed dim crimson eyes, flickering dim beam.
Existing `HolographicMascotHeader` / `MascotIntroVideo`
untouched.

## Stability & smoothness (budget-phone rules)

- All press/jump/pill motion runs on `graphicsLayer` or
  `drawBehind` — zero layout passes during animation. The
  only animated layout value is the 5 dp lip strip itself.
- No blur, no RenderEffect, no per-frame allocation in draw
  scopes (+XP text is measured once in composition).
- One infinite transition per mascot; all loops gated by
  `reducedMotion` (resting values, hooks never conditional).
- Haptics fire once per press-down (`LaunchedEffect` on the
  pressed transition), never on recomposition.
- No new dependencies, no network, offline unchanged.

## Not yet wired (Turns 2–4)

- `LifeQuestDock` is built but MainActivity still uses the
  Material3 NavigationBar (Turn 4 swaps it).
- `LifeQuestMascot` states are built but no screen calls
  them yet (Store/Library Turn 2, Cleared/Lost Turn 3).
- `anticipationShake` is built but no card triggers it yet
  (Turn 2 loot-box sequence).
- NavHost still uses the V34 `holoForward/Pop` transitions
  (Turn 4 adds tab-direction awareness).

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: all 9 new APIs present; no name collisions with
  existing symbols; only the 4 Turn 1 files changed in
  `core/ui` this turn; no TODO/placeholder added (the 3
  matches in Components.kt are pre-existing TextField
  placeholder params).
- A Mac build is still the compilation proof. If it fails,
  the failure will name the exact file/line — the additions
  are isolated to the 4 files above.
