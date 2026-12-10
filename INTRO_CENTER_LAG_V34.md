# INTRO_CENTER_LAG_V34.md — Video off-centre + lag (same version 340 / 34.0.0-v34)

User report (V34-FIXED-3 run): the intro video is not in the
middle of the screen, and the app becomes laggy. Two separate
causes, both fixed here. **Nothing was compiled or run here**
(no Java/Android SDK) — needs a Mac rebuild + cold-start run.

## 1. Off-centre — one-shot Matrix transform replaced by layout

V34-FIXED-3 positioned the picture with a `Matrix` transform
computed ONCE inside `onPrepared` from the TextureView's size
at that instant. Any size the view reported then (pre-layout,
pre-inset, stale after rotation) froze the picture off-centre
for the whole playback, with no recomputation — the size-change
callback was a no-op.

Fix (`MascotIntroVideo` only): the TextureView is now sized by
`BoxWithConstraints` — the 720x1280 frame (real size verified
with ffprobe) is fitted inside the window, centred, keeping
aspect, using layout constraints. Layout recomputes on every
size change, so rotation and insets can never leave the video
off-centre. The Matrix code is deleted; the TextureView simply
stretches the picture to its own aspect-matched bounds. The
texture is marked opaque (`isOpaque = true`) since the video
has no transparency.

## 2. Lag — the app no longer renders underneath the video

V34-FIXED-2 composed the full NavHost + Home screen UNDERNEATH
the full-screen video: two full render loads at once (video
texture updates + the whole animated Home), which this budget
phone felt as lag for the entire intro.

Fix (`MainActivity.setContent` only): the video and the app are
now exclusive — while the intro shows, ONLY the video composes;
`LifeQuestNav` composes after the video ends or is skipped.
Nothing waits on that composition: the gate, seeding, refresh
and reminder re-arm all run from `onCreate` independently, so
the app appears immediately when the intro ends. Loading and
error gates are unaffected (they never show the intro). The
only behaviour change: a notification deep link lands up to
~10 s later (after the intro, or sooner if the user taps to
skip) — the tap-to-skip makes that a non-issue in practice.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: no `Matrix`/`setTransform` code left (comments only);
  `BoxWithConstraints` + aspect constants present;
  MainActivity composes `MascotIntroVideo` xor `LifeQuestNav`;
  no other file touched for this fix.
- A Mac cold-start run is still the confirmation: video dead
  centre with equal bars, smooth playback, app smooth after.

## Durable lesson

Position video by layout, never by a one-shot transform
computed from a view's size at an arbitrary callback time —
sizes lie early and change later. And never compose a full
animated app underneath a full-screen video on budget
hardware: show one full-screen thing at a time.
