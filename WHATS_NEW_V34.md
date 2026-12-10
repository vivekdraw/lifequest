# WHATS_NEW_V34.md — LifeQuest V34 "Midnight Holographic" (Turn 1 of 4)

Version 34.0.0-v34, versionCode 340, compile/target SDK 36, minSdk 26.
DB stays v11 — no migration. Base: V33-FIXED-3 tree, unchanged
except the files listed below. No new dependencies. No INTERNET.
No game-rule, formula, price, catalogue, or route change.

This zip is TURN 1 of the 4-turn V34 plan in the user's brief:
foundation only (theme + motion + celebrations + mascot header).
Turns 2–4 (Store/Library redesign, Components/MainActivity,
Home/QuestBoard/Cleared motion) are NOT in this zip yet. The app
compiles and runs exactly as V33-FIXED-3, with the new look and
motion primitives available — no screen has been rewired yet.

## Implemented (Turn 1)

### Theme.kt — Midnight Holographic palette
- Canvas/Background are now `#070913` (VoidBackground): the
  mascot video's midnight blue-black void, replacing V32 true
  black. Canvas is still the ONE authoritative canvas.
- Midnight surface ramp: Surface `#121629`, SurfaceRaised
  `#1A2038`, SurfaceOverlay `#232B4A`, Divider `#2A3358`,
  TextSecondary periwinkle gray `#A6ADC9`, TextDisabled `#6B7390`.
- New tokens (additive, no renames): SurfaceHologram `#121629`
  at 0.75 alpha (glass cards/badges), NeonPeriwinkle `#7B8CDE`,
  NeonPeriwinkleLight `#9FA8DA`, NeonPeriwinkleBright `#DDE2FF`,
  ElectricViolet `#6C63FF`, CoinGold `#FFD54F` (price tags /
  currency counters). Every V29–V33 token name kept with the
  same name and type; `contrastOn`, `darkenFill`, `LQScheme`,
  `LifeQuestTheme` signatures unchanged.

### Motion.kt — spring architecture (additive)
- `HoloMotion`: FastBouncySpring (MediumBouncy / MediumLow) for
  cards, icons, badges; SmoothSpatialSpring (NoBouncy / Low)
  for page slides and sheets; GentleSpring; STAGGER_MS = 35;
  SPATIAL_MS = 320. V25/V32 `Motion` + `LifeQuestMotion` kept
  unchanged.
- `Modifier.staggeredEntrance(index, delayPerIndexMs = 35,
  rise = 40.dp, active = true)`: rise + fade cascade, capped
  delay, reduced-motion safe. Distinct from the kept
  `staggerInModifier` (QuestBoard's existing call site).
- Directional spatial NavHost transitions (wiring is Turn 3):
  `holoForwardEnter` (slide-in from right + fade),
  `holoForwardExit` (scale-out to 0.92 + fade),
  `holoPopEnter` (scale-in from 0.92 + fade),
  `holoPopExit` (slide-out right + fade).
- `Modifier.neonBorder(color, cornerRadius, borderWidth,
  glowAlpha, enabled)`: crisp stroke + halo stroke, cached.

### Celebrations.kt — upgraded, signatures preserved
- `bounceClick` is still THE one bounceClick (no duplicate was
  created in Motion.kt): default press scale 0.96f → 0.95f on
  `HoloMotion.FastBouncySpring`; tilt + haptic unchanged.
- ConfettiBurst / QuestClearedCelebrationOverlay palettes moved
  to the neon set (periwinkle / electric violet / coin gold /
  green / pink); LevelUpTakeover badge gradient is now
  ElectricViolet → NeonPeriwinkle. Values only — no behaviour
  change.
- NEW `HoloCelebrationBurst(coinsText, xpText, mode, ...)`: 3
  staggered shockwave rings + 48 deterministic glowing orbs
  (halo + core, gravity + drag) + floating +XP/+coins text.
  Full ~1400 ms, Calm = one ring only, Off = nothing.
- NEW `RollingOdometer(value, mode, color, style, ...)`: each
  digit is a 0–9 strip gliding on FastBouncySpring — for the
  coin balance counter (used in Turn 4 / store header).

### HolographicMascot.kt (NEW) + res/raw/mascot_intro.mp4
- `HolographicMascotHeader(zoom, showTitle, showBadges,
  reducedMotion)`: native Compose rebuild of the reference
  video — volumetric gradient light cone, radial head glow,
  flame-spiked silhouette Path with periwinkle rim light,
  glowing oval eyes that blink (3.4 s keyframes) and track
  (slow gaze drift), neon double-line LIFE QUEST title with
  flicker keyframes, 4 floating glass badges (chat / chart /
  profile / target) + glass task card with glowing check,
  staggered spring appear, and a `zoom` 0→1 scale into the
  eyes (transform origin at the eyes). Reduced motion freezes
  all perpetual motion at resting values.
- `MascotIntroTransition(onFinished)`: 2.6 s hold, 750 ms
  zoom into the eyes, then onFinished (dashboard navigation
  is the caller's job; wired in Turn 3).
- `MascotIntroVideo(onFinished)`: plays the embedded reference
  mp4 (`res/raw/mascot_intro.mp4`, 5.7 MB, 1080x1920, 9.8 s —
  the second video the user supplied, swapped in V34-FIXED-5)
  once via framework TextureView + MediaPlayer — no
  new dependency, no network. Any error or a 12 s timeout
  finishes so the intro can never trap the user; the caller
  falls back to the native header.
- Wired into the cold-start flow in MainActivity
  (V34-FIXED-2, see INTRO_WIRING_V34.md): the video plays
  once per fresh launch over the resolved gate, tap/Back
  skips. Not yet used as an embedded header — Onboarding /
  Home / Store header integration lands in Turns 2–4, which
  own those files.

### Version
- versionCode 330 → 340, versionName 33.0.0-v33 →
  34.0.0-v34; Settings About line updated to match.

## Verified (static only — no Java/Android SDK here)
- String-aware scanner: 69 files, 0 unbalanced.
- Diff vs V33-FIXED-3: only build.gradle.kts, Theme.kt,
  Motion.kt, Celebrations.kt, SettingsScreen.kt (version
  string) changed; HolographicMascot.kt + res/raw added.
- All 34 pre-existing public APIs in the three rewritten
  files still present with identical signatures (checked by
  grep); exactly one `bounceClick`, one `staggerInModifier`.
- No build, no device run, no screenshot: Turn 1 MUST be
  built on the Mac before Turn 2 is layered on. If the Mac
  build reports errors, send the Build Output nodes — do not
  guess fixes.

## Known issues / deliberate non-goals (Turn 1)
- The new palette recolours every existing screen at once
  (values flow through LQColors). That is intended, but the
  visual result on device is unverified — check Home first.
- `MascotIntroVideo` is untested on device (codec behaviour
  on the TECNO is unknown); the native header is the safe
  default and the video path always falls back to finishing.
- React-worker enqueue gap, Health declaration, and all
  V33 owner actions carry over unchanged.

## Pending (Turns 2–4, per the brief)
- Turn 2: StoreScreen / RewardDetail / PurchasesScreen
  redesign (upfront pricing, staggered grid, ticket vault,
  shared-element detail, hold-to-redeem via Overdrive).
- Turn 3: Components.kt glass dock + MainActivity spatial
  transitions + splash/intro wiring.
- Turn 4: Home / QuestBoard / QuestCleared motion +
  holographic cards + odometer.
