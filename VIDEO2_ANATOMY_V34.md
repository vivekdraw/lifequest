# VIDEO2_ANATOMY_V34.md — New intro video + light-purple anatomy (same version 340 / 34.0.0-v34)

User message (2026-10-27): "use this video instead and make the
anatomy base color light purple from green". Two changes, same
version. **Nothing was compiled or run here** (no Java/Android
SDK) — needs a Mac rebuild + cold-start run.

## 1. New intro video

The embedded `res/raw/mascot_intro.mp4` is now the second video
the user supplied (desk scene, LIFE QUEST title, floating
badges, zoom into the eyes). Verified with ffprobe before
swapping: **H.264 1080x1920 + AAC, 9.77 s, 5.68 MB**. Same 9:16
aspect as the first video, so the BoxWithConstraints fit logic
is unchanged in behaviour; the `INTRO_VIDEO_W/H` constants now
read 1080/1920 to match the real asset. The 12 s timeout still
covers the full 9.8 s playback, and the tap-skip / error /
video-alone composition contract from V34-FIXED-4 is untouched.
Cost: the APK grows by ~3.9 MB (5.7 MB video vs 1.8 MB before)
— the user's explicit choice of video.

## 2. Anatomy base colour: green -> light purple

The healthy figure is now light purple (SoftViolet `#C09AFF`):

- `res/drawable-nodpi/anatomy_home.png` — recolored by hue
  rotation in float HSV space (dominant green 130.8° shifted
  +134.2° to 265°; saturation/value preserved, so the glow,
  shading and muscle detail are untouched; alpha copied
  byte-for-byte, verified identical, so the red/yellow
  clipRect reveal alignment is unchanged). The result was
  viewed and confirmed before installing. The green original
  is preserved in earlier version trees (V33 and below).
  `anatomy_red.png` / `anatomy_yellow.png` are NOT touched —
  the caution/at-risk/lost climb still shows gold to red.
- `AnatomyState.HEALTHY` colour `0xFF3DDC97` (ClearedGreen) ->
  `0xFFC09AFF` (SoftViolet), so the scanline tint and the
  status text under the figure match the figure. CAUTION /
  AT_RISK / LOST / PAUSED colours are unchanged.
- `AnatomyStage` ambience follows the figure: the soft glow
  behind the figure, the drifting smoke wisps and the rising
  particles are now SoftViolet instead of ClearedGreen.

Deliberately LEFT green (semantic "done / success" green, not
the anatomy base): the Today's Progress arc + its ground glow
at the figure's feet, the status-kind badges/pills, the
completion colours in quest cards, and `LQColors.ClearedGreen`
itself. If the user wants those purple too, that is a separate
app-wide colour decision — say so and it will be done.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: no remaining `ClearedGreen` in the anatomy aura/scanline
  path; `anatomy_red`/`anatomy_yellow` untouched (hashes match
  the V33 tree); new video asset in the zip verified by size
  (5,684,478 bytes) and ffprobe on the extracted asset.
- A Mac cold-start run is still the confirmation: new video
  plays centred, and the Home figure + its glow read light
  purple with the gold-to-red climb unchanged when quests
  are missed.
