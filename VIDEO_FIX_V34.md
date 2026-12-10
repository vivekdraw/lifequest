# VIDEO_FIX_V34.md — Intro video black screen (same version 340 / 34.0.0-v34)

User report (2026-10-27, V34-FIXED-2 cold-start run): the intro
played SOUND but the screen stayed black — no picture. The
previous run's Logcat had already shown `MediaPlayerNative
info/warning (3, 0)` (video rendering started), so playback was
running; only the picture never reached the display.

## Root cause — VideoView's surface lives below the window

`MascotIntroVideo` used framework `VideoView`, which is a
`SurfaceView`. A SurfaceView's picture is drawn on a separate
surface composited BELOW the app window, showing through a
transparent "hole" in the view hierarchy. Inside Compose, the
opaque canvas background (`#070913`, drawn by the single
Compose view) covers that hole — so the audio played and the
player reported rendering, but every video frame stayed hidden
behind the background. Black screen + sound, exactly as
reported, on every launch. This is a known VideoView-in-Compose
failure mode, not a codec or file problem.

The file was ruled out first: `ffprobe` on the embedded asset
shows a healthy `H.264 720x1280` video stream + `AAC` audio.

## Fix — TextureView + MediaPlayer (same file, same contract)

`MascotIntroVideo` (only function changed, same signature) now
drives a framework `TextureView` with a plain `MediaPlayer`:
the raw resource is opened via `openRawResourceFd`, set on the
player with its offset/length, attached to the TextureView's
surface, and started on prepared. A TextureView draws its
picture INSIDE the window like any other view, so the Compose
background can never cover it. No new dependency; still fully
offline; the player is stopped + released when the surface is
destroyed, and any error still ends the intro into the app.

The picture keeps its aspect ratio: on prepared, a fit +
centred `Matrix` transform is set from the real video size
(720x1280) vs the view size — no stretching, void-coloured
bars on wider screens. Tap-to-skip, the "Tap to skip" hint,
completion handling, and the 12 s timeout are unchanged.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: zero `VideoView` code references left (one KDoc
  comment explains the switch); `TextureView`,
  `MediaPlayer`, `Surface`, `Matrix` imports all used.
- A Mac cold-start run is still the confirmation: picture
  visible from the first frame, sound in sync, tap skips,
  video ends into the app.

## Durable lesson

Never put a SurfaceView (VideoView, CameraX PreviewView in
surface mode) inside Compose and expect it to show through
opaque Compose content — the surface sits below the window
and Compose draws over the hole. For video in Compose, use
TextureView + MediaPlayer (or an ExoPlayer TextureView
surface). If only sound plays with a black screen, suspect
the surface layer first and the file last — and verify the
file with ffprobe before touching the player.
