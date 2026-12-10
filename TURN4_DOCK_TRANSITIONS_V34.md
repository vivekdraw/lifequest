# TURN4_DOCK_TRANSITIONS_V34.md — Turn 4 of the "Duolingo-Tier Motion & Store Overhaul" (same version 340 / 34.0.0-v34)

Turn 4 is the last turn of the brief: the floating dock, directional
screen transitions, staggered entrances and mascot headers. Turns
1–3 (motion engine, Store, Cleared/Lost choreography) are in the
tree underneath.

## MainActivity.kt — floating dock

- The Material3 NavigationBar (`StableBar`, `PRIMARY_BAR`, the 56dp
  violet Create circle) is replaced by the Turn 1 `LifeQuestDock`:
  a 64dp floating glass pill (`SurfaceHologram` + Divider border +
  ElectricViolet shadow), inset 24dp from the sides and 12dp from
  the bottom edge. The neon pill glides between tabs on
  `PopSpringDp`, the newly selected icon does the squash-and-stretch
  jump, reduced motion snaps the pill and skips the jump.
- Same five tabs, same order, same icons, same navigation
  (`launchSingleTop` + `popUpTo("home")` with save/restore state,
  tapping the selected tab stays put). Create is a plain dock tab
  now, highlighted by the sliding pill like the others.
- The pill tracks the last *tab* route: Profile shows the dock but
  is not a tab, so the pill stays on the tab the user came from
  instead of snapping to Today. Scaffold still reserves the dock's
  height, so no content scrolls underneath it. Bar visibility
  (`BAR_ROUTES`) is unchanged — child screens still hide the dock
  and rely on Back.

## MainActivity.kt — directional depth transitions

- The NavHost no longer uses one transition for every direction.
  A `routeDepth` map (tab order 0–4, profile 5, detail screens 6–7,
  onboarding below all) compares destination *patterns*:
  - Deeper: the new screen slides in from the right on
    `SmoothSpatialOffsetSpring` + fade; the old screen scales to
    0.92 and dims to 0.6 alpha (the brief's depth effect — it dims,
    it does not fade to black).
  - Shallower (a tab to the left, or back toward Today): the new
    screen slides in from the left, the old one slides out right.
  - Back presses: the existing `holoPopEnter`/`holoPopExit` pair
    (scale back in from 0.92 / slide out right).
- The previously built `holoForwardEnter` finally has a call site;
  the old `LifeQuestMotion.screen*Transition` functions stay in
  Motion.kt for any non-NavHost use. The video-intro XOR, the seed
  gate, the error screen and deep-link handling are untouched.

## HomeScreen.kt — staggered entrances

- "Today's Quest" rows now cascade in with the Turn 1
  `staggeredEntrance` helper (per-index delay capped at 700ms,
  reduced-motion gated inside the helper). QuestBoard already had
  its own first-load stagger (`staggerInModifier` on every row), so
  nothing was added there — a second entrance animation on the same
  rows would have doubled the motion.

## QuestBoardScreen.kt — mascot header

- The holographic mascot scene (`HolographicMascotHeader`: light
  cone, silhouette with blinking/tracking eyes, floating badges) is
  wired in for the first time, as the top item of the Quest History
  list — title hidden (the screen already has its headline),
  170dp tall, scrolling away with the list like everything else on
  the page. Home gets no extra header: its hero is already the
  black mascot figure (V34-FIXED-12). The Store keeps its
  shopkeeper mascot, Cleared/Lost keep their state mascots.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Import audit by grep: every new symbol in MainActivity verified
  present; StableBar / PRIMARY_BAR / LifeQuestMotion / NavigationBar
  references verified gone (one stale comment reworded).
- Route-depth coverage: all 17 NavHost routes map to a depth
  (patterns, not filled values — "quest/{questId}" etc.).
- No compile here (no Java/Android SDK) — the Mac rebuild is the
  proof. No TODO/placeholder added.
