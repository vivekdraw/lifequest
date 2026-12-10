# TURN3_CHOREOGRAPHY_V34.md — Turn 3 of the "Duolingo-Tier Motion & Store Overhaul" (same version 340 / 34.0.0-v34)

Turn 2 (Store/Library) is the build the user approved ("looks ok").
This turn is the brief's Turn 3: victory choreography on the Cleared
screen and the defeat/recovery entry on the Lost screen. Turn 4
(dock wiring, transitions, mascot headers) is still pending.

## QuestClearedScreen.kt — 4-stage victory choreography

The 5-stage reveal machine is kept (stage numbers mean the same
visibility gates; tap-to-skip and OFF/CALM behaviour preserved), but
the timing now follows the brief's windows:

- 0–350ms IMPACT: decaying screen shake (±16dp → ±8dp → ±4dp → 0
  over 400ms, FULL mode only), the VICTORY_HYPE mascot jumps above
  the checkmark, and "QUEST CLEARED!" slams in on DuolingoPopSpring.
- 350–550ms: quest title + awards card (count-up XP/coins, as before).
- 550–900ms: the XP bar fills (GhostXpBar's own fill, see below) and
  the streak pill ignites (🔥 N-day streak, PopSpring pop, shown only
  when streakDays > 0 — real data, nothing invented).
- 900–1600ms: 12 golden coins fly on cubic Bezier curves from the
  awards chest (centre) to the top-right wallet, staggered, fading
  as they land. The balance line pulses once as they arrive.
- 1600ms+: the finale card, with the full-width tactile
  "CLAIM REWARDS" button. The rewards were already awarded before
  this screen opened, so claiming only navigates home — exactly what
  "Back to Today" did. The Store button is unchanged.

CALM: same order, compressed timings, no shake / flight / mascot
jump. OFF / skipped: straight to the final state, as before.

## Celebrations.kt — GhostXpBar glowing head

The bar's fill animation is unchanged. A gold glowing head dot now
rides the fill edge (FULL mode only): halo + core + white centre,
drawn as an unclipped sibling so the halo is never cut by the
track's rounded clip. The track stays 9dp, so Home's bar (which
shares this composable) keeps its layout and gains the same head.

## LostScreen.kt — defeat entry + comeback card

Rules, values, section order and all actions are unchanged. Only
the entry presentation is new, driven by the same shared
AnatomyState Home uses (today's counts only; a quest lost on an
earlier day does not colour today):

- 0–400ms: the same decaying ±16dp shake as Cleared, plus a pulsing
  edge vignette — crimson when today is LOST, amber when quests are
  at risk (CAUTION / AT_RISK). Both are skipped entirely when
  reduced motion is on, and the vignette takes no input.
- 400–900ms: the DEFEAT_DROOP mascot beside a cracking-shield
  emblem (Canvas shield outline + deterministic crack lines),
  tinted crimson/amber by the same state. Shown only when today
  has loss or risk; a clean today shows no defeat header at all.
- 900ms+: a glassmorphic Recovery Card (SurfaceHologram + Divider
  border) with the soonest recovery quest, the open-challenge
  count, and a pulsing tactile "START COMEBACK QUEST" button —
  soonest quest → its detail screen (recovery still happens
  there), otherwise → Challenges. A "See all challenges" link
  sits below when challenges are owed.

Sections 1–4, the shield flow, the challenge completion flow, the
30s ticker and the entry status refresh are untouched.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Every new symbol's import verified present by grep in both
  edited screens (animateFloatAsState/keyframes/FastOutSlowInEasing/
  LocalDensity/DuolingoMotion/Mascot/TactileButton on Cleared;
  Animatable/animateFloat/infiniteRepeatable/keyframes/Brush/Path/
  Stroke/graphicsLayer/AnatomyState on Lost).
- No compile here (no Java/Android SDK) — the Mac rebuild is the
  proof. No TODO/placeholder added.
