# INTRO_WIRING_V34.md — Mascot video intro wiring (same version 340 / 34.0.0-v34)

Wired at the user's request ("Wire the video intro now") on top
of V34-FIXED (the Motion.kt build fix). Same version, no
migration, DB stays v11. **Nothing was compiled or run here**
(no Java/Android SDK) — needs a Mac rebuild + cold-start run
to confirm.

## What happens now at startup

1. The system splash shows while the gate resolves (unchanged:
   splash keep-condition is gate == Loading).
2. The moment the gate resolves to onboarding or home, the
   mascot video (`res/raw/mascot_intro.mp4`) plays full-screen
   ALONE (V34-FIXED-4: the NavHost is not composed underneath
   — composing it under the video lagged the phone). Seeding,
   refresh and reminder re-arm already ran from `onCreate`, so
   the video adds no startup work.
3. When the video ends (or is skipped), the app composes and
   appears (onboarding for a new user, Today for a returning
   user). Tap anywhere skips it; Back also skips it instead of
   exiting the app. Any playback error or a 12 s timeout ends
   it straight into the app — the intro can never trap the
   user, and the error screen is never covered by it.

## Behaviour rules

- **Once per fresh launch.** `rememberSaveable` holds the
  done flag, so rotating the phone mid-intro does not replay
  it; killing the app and relaunching (saved state cleared)
  plays it again. Every cold start shows it — that is the
  point of a splash intro, and it is what makes the wiring
  verifiable on the first test run.
- **Video keeps its aspect ratio** (no cropping of the mascot
  artwork). Tall screens show void-coloured `#070913` bars
  above/below the video, matching the canvas.
- **Reduced motion / celebration OFF do not gate the video.**
  It is a one-shot branded intro, not a perpetual animation,
  and tap-to-skip is always available.
- **Fallback contract change (vs WHATS_NEW_V34.md Turn 1
  note):** a video error goes straight to the app, not to the
  native `MascotIntroTransition`. The native header remains
  available for the Turn 3 splash design and for the
  Onboarding/Home/Store headers in Turns 2–4.

## Files changed (only these)

- `MainActivity.kt`: imports (`BackHandler`, `rememberSaveable`,
  `MascotIntroVideo`); `setContent` wraps `LifeQuestNav` in a
  full-size `Box` and layers `MascotIntroVideo` on top when
  the gate is resolved and not an error; `BackHandler` skips
  the intro instead of exiting. No gate, splash, nav-graph,
  bar, or deep-link logic touched.
- `core/ui/HolographicMascot.kt` (`MascotIntroVideo` only):
  TextureView picture (was VideoView — see VIDEO_FIX_V34.md); transparent
  tap-to-skip catcher + "Tap to skip" hint over the video;
  KDoc updated. `HolographicMascotHeader` /
  `MascotIntroTransition` untouched.

## If the user wants it changed later (one-line each)

- First-launch-only: persist a "intro seen" flag in
  `V29Prefs` and skip when set (ask before adding — the
  current every-launch behaviour is deliberate for now).
- Crop-to-fill instead of bars: replace the `AndroidView`
  sizing with a center-crop scale (artwork edges would crop
  on tall screens — not recommended).

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: exactly one `MascotIntroVideo` call site
  (MainActivity); `BackHandler` + `rememberSaveable` imported
  and used; no other file references the intro composables.
- A Mac cold-start run is still the confirmation: video
  plays, tap skips, rotation does not replay, Back skips,
  error screen (if forced) shows with no video.
