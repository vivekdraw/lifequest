# BUILD_FIX_V34_8.md — 37-error build failure (same version 340 / 34.0.0-v34)

## What the user saw

Mac build (Android Studio, TECNO LJ7 target) failed at
`:app:compileDebugKotlin` with **37 errors, 31 in
`Components.kt`**: `Unresolved reference 'drawBehind'`,
`'drawRoundRect'`, `'toPx'`, `'size'` at the `TactileButton`
(~1958) and `TactileCard` (~2040) draw blocks from Turn 1.

## Root cause: 1 missing import line

`Components.kt` imported `alpha`, `clip`, `drawWithContent`
and `shadow` from `androidx.compose.ui.draw` — but never
`drawBehind`. `drawBehind` is its own import and is NOT
covered by the sibling imports. With `drawBehind`
unresolved, its lambda had no DrawScope receiver, so every
draw-scope name inside (`drawRoundRect`, `toPx`, `size`)
also reported unresolved. One missing line read as 31
errors. (Durable lesson recorded in `AGENTS.md`.)

## Fix (this zip only)

`core/ui/Components.kt`, one added line:

```kotlin
import androidx.compose.ui.draw.drawBehind
```

No other code changed. The other files touched in Turns 1–2
(`Motion.kt`, `Theme.kt`, `HolographicMascot.kt`,
`StoreScreen.kt`, `RewardDetail.kt`, `PurchasesScreen.kt`,
`build.gradle.kts`) were audited symbol-by-symbol after the
failure: every import their new code needs is present
(pager, composed, drawBehind, PathEffect, Canvas,
Animatable, keyframes, drawText, rememberTextMeasurer,
anticipationShake, holographicShimmer, rememberReducedMotion
— all verified by grep). If the rebuild still shows
errors, they are a second, separate cause: please send the
remaining error lines and they will be fixed the same way.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- No compile here (no Java/Android SDK) — the Mac rebuild
  is the proof. If it passes, the Turn 1 + Turn 2 features
  are all in this build (nothing was removed or reverted).
