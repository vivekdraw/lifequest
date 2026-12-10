# MASCOT_AND_ICON_V34.md — mascot figure replaces the anatomy figure; new app icon (same version 340 / 34.0.0-v34)

User-supplied artwork (2026-10-28): a full-body mascot (dark
silhouette, spiky flame hair, glowing cyan oval eyes, transparent
background) and a face tile (black rounded square, two periwinkle
oval eyes, sparkle, white corners).

## The anatomy figure is gone; the mascot takes its place

- New assets in `res/drawable-nodpi/`, built by the preserved script
  `tools/v34_mascot_icon_render.py`: `mascot_home.png`,
  `mascot_red.png`, `mascot_yellow.png` — all 720x1280 RGBA, the
  same canvas size as the old anatomy PNGs, with the figure's feet
  and hair top aligned to the old figure's bbox, so the ring, the
  node positions, the ground rings, the scanline and the water-glass
  fill fractions all behave exactly as before. Alpha is
  byte-identical across the three variants (asserted in the script),
  so the bottom-up clipRect reveal can never misalign.
- `mascot_home.png`: body recoloured to black `(6,6,9)` — the user's
  instruction — with the cyan eyes and their glow fringe kept
  exactly as supplied (pixels brighter than the flat body are never
  recoloured, so the eyes stay glowing in every variant).
- `mascot_red.png` / `mascot_yellow.png`: body in the exact sampled
  fill colours of the old assets (`#FF4D62` / `#FFBA4D`), eyes
  still cyan. The health-fill climb, the four fading yellow slices
  above the waterline, and the AnatomyState mapping are untouched.
- All 12 drawable references swapped (`anatomy_home/red/yellow` →
  `mascot_home/red/yellow`) in AnatomyStage, the Home static frame,
  the Profile paused hero and the BiometricStatus mapping. The old
  anatomy PNGs are deleted; zero references remain (grep-verified,
  including tests and res XML). Ring/nodes/progress arc/ground
  glow/particles/smoke/tap-to-Progress are all unchanged, as are
  the scanline/status-text colours (SoftViolet healthy accent).
- The Canvas-drawn mascot (HolographicMascot states, intro video)
  is a separate thing and is untouched — this change is the Home /
  Profile figure slot and the launcher icon only.

## App icon = the supplied face tile

- Adaptive icon: foreground raster = the face tile at 432x432 with
  the white corners keyed to transparency; background raster =
  opaque black. Same resource names, same adaptive XMLs, so the
  splash screen (which uses `@mipmap/ic_launcher`) shows the new
  face automatically, as do the onboarding/About brand images
  (which load the foreground raster).
- Legacy PNGs regenerated at all five densities (48–192) plus
  round variants (true circular crop). The notification icon
  (`ic_notification.xml`) is a separate small monochrome mark and
  is untouched.
- Themed-icon monochrome vector rewritten: the crest/shield/star/
  banner paths are replaced by the two eye ovals measured from the
  supplied tile (centres 33/74.7, 53.9; rx 15.5, ry 23.9).

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Both new artworks were composited and viewed before shipping
  (black mascot + cyan eyes on the app canvas; face tile with
  transparent corners). Foreground corner alpha verified 0.
- No compile here (no Java/Android SDK) — the Mac rebuild is the
  proof. Proof spots: Home shows the black mascot with the field
  ring; losing/recovering a quest today still climbs the red/gold
  fill up the mascot; the launcher icon is the face tile.
