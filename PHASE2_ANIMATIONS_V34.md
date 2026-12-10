# PHASE2_ANIMATIONS_V34.md — Phase 2 of the RPG overhaul, offline + realistic (same version 340 / 34.0.0-v34)

Phase 2 wires the remaining spec §2 animations INTO the existing
screens. Nothing fictional was added: no bosses, no skill
points, no loot-chest mini-game, no HP/Mana stats, no cloud AI,
no new dependencies, no internet. Formulas, prices, ledger,
routes, catalogue and the spec quest loop are untouched.

## What was built, and where it lives

**Day/night skybox (§2A-6)** — `MascotHabitat.kt`: the habitat
sky follows the real clock (dawn peach/gold 5–7, day sky/cyan
8–16, dusk purple/orange 17–19, night dark + 24 twinkling
stars). Low alpha over the glass fill; stars hold still under
reduced motion. The hour is read at composition (no ticker).

**Cutscene stage (§2A-7)** — `HolographicMascot.kt`:
`MascotVideoStage` wraps the existing TextureView/MediaPlayer
intro (no ExoPlayer/Media3 dependency for one local file) with
a radial vignette blending the frame into VoidBlack, an
optional lore title, and an explicit Skip button over the
video's own tap-anywhere skip. MainActivity now shows the
stage; the 12s timeout / error / once-per-launch contract is
unchanged. No waveform bars: MediaPlayer exposes no audio
analysis, and fake bars would pretend to react to sound.

**Touch tilt (§2B-8)** — new `TouchTilt.kt`: `touchTilt()`
tilts a card ±7° on X/Y with a 12x camera distance and springs
flat on release. The pointer loop observes WITHOUT consuming,
so clicks, long-press and scrolling keep working. Applied to
Home's quest rows (off under reduced motion).

**Swipe-to-open slash (§2B-9)** — `SwipeableQuestRow` in
`HomeScreen.kt`: swiping a quest row right reveals a glowing
diagonal slash trail and opens the quest detail. The swipe
NEVER completes the quest or pays rewards — the spec loop
(lock, camera evidence, hidden worth) only runs on the detail
screen. The row is its own composable so the dismiss state is
remembered per row.

**Particles (§2B-10)** — already existed
(`HoloCelebrationBurst` / `ConfettiBurst`); the burst grows
from 48 to 56 deterministic orbs and its palette gains
CyberCyan, so Gold/Cyan/Violet are all present.

**Floating combat text (§2B-11)** — new
`FloatingCombatText.kt`: checking off a Daily Activity
Reminder (+5 coins, the one real instant reward) spawns "+5 🪙"
from the tapped row's measured position, floating up 70dp
while scaling up and fading over 900ms. It carries no pointer
input, so taps pass through while it flies.

**Liquid wave XP bar (§2B-12)** — `GhostXpBar` (Home + Cleared,
its only two call sites): the flat violet fill is now a sine
crest with a white crest line and four bubbles rising inside
the liquid (FULL mode; CALM/OFF hold one still crest). The
Turn-3 glowing head, track and fill animation are unchanged.
No Mana bar: no fictional mana stat exists.

**Critical vignette + heartbeat (§2B-13)** — `CriticalVignette`
in `HomeScreen.kt`: while a quest is lost today, a crimson edge
glow pulses with a double-beat (1400ms keyframes); the
double-thump haptic fires ONCE on entry into the lost state,
never per recomposition, never under reduced motion (where the
vignette holds faint and still).

**Dock spotlight (§2C-16)** — `LifeQuestDock`: a gradient
shaft at the dock's top edge above the selected tab, gliding
with the pill on the same spring and offset.

**Staggered cascade (§2C-17)** — extended to the Store's six
LazyColumn sections (recommended / affordable / almost /
locked / browse / wishlist, via `itemsIndexed`) and to the
Purchases voucher list. QuestBoard and Home rows already had
it; nothing was doubled there.

**Odometer (§2C-18)** — `UniformStatTile` gains an optional
`valueContent` slot (existing call sites unchanged); Home's
Level, Coins and Streak tiles now roll with the existing
`RollingOdometer` (prefix "Lv ", suffix " days").

**Shimmer badges (§2C-20)** — locked `DreamCard`s in the Store
now carry the existing `holographicShimmer` (off under reduced
motion), matching the Turn-2 ticket shimmer in Purchases.

## Deliberately NOT built (declined by the offline+realistic direction)

- Boss hit-shake (§2B-14): no boss battles exist; the Focus
  Starter in Life Intelligence stays a plain local timer.
- Loot chest mini-game (§2B-15): the Turn-2 store already has
  the loot-box reveal choreography as representation; no
  random-chest game was added.
- Skill-tree constellation (§2C-19): no skill points/perks
  exist; the 9-axis Ability Radar is the realistic analogue
  and is untouched.

## Verification (static only)

- String-aware scanner: 74 files (72 + 2 new), 0 unbalanced.
- Grep audit: all new symbols present; no TODO/placeholder;
  unused `tween`/`LinearEasing` imports pruned from HomeScreen.
- No compile here (no Java/Android SDK) — the Mac rebuild is
  the proof. The one API surface to watch in build output is
  `SwipeToDismissBox` (Material3 1.3): if it flags, send the
  exact lines and the row falls back to tap-only.
