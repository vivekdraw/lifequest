# BUILD_FIX_V34_24 — one build error, one root cause

Build error (user screenshot, 2026-10-28): `Unresolved reference 'clickable'`
in `CharacterSheetScreen.kt:218`, the only error in the FIXED-23 build.

Root cause: the Phase 4 mascot-line insertion in the Character Sheet
called `clickable` by its fully-qualified path
(`androidx.compose.foundation.clickable(Modifier.fillMaxWidth(), ...)`),
written that way to avoid an import edit. `clickable` is a Modifier
extension function and cannot be called that way without a receiver —
the same bug fixed in V25-FIXED-2. The Home copy of the same line
compiled because Home already imports `clickable`.

Fix (2 lines, `feature/character/CharacterSheetScreen.kt` only):
- Added `import androidx.compose.foundation.clickable` beside the
  other foundation imports.
- Line 218 now reads exactly like Home's line 527:
  `Modifier.fillMaxWidth().clickable(onClickLabel = "Next mascot line") { mascotTapIndex.value++ }`

Verified: no other fully-qualified `clickable` call remains in the
tree (grep); the file's other fully-qualified calls (`remember`,
`mutableStateOf`, `MascotLines.pick`, `TextAlign.Center`,
`LocalTime.now`) are regular functions/properties, not extensions,
and are legal as written. Balance scanner 0/0. Same version
34.0.0-v34 / versionCode 340, DB 12, no other change from FIXED-23.
