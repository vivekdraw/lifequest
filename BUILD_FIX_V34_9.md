# BUILD_FIX_V34_9.md — 19-error build failure (same version 340 / 34.0.0-v34)

The drawBehind fix (FIXED-8) cleared 37 -> 19 errors.
The remaining 19 had 4 root causes, all in Turn 1–2 code:

## 1. Components.kt — 13 errors, 1 cause

`AnimatedOdometerText` passed `sizeTransform =
SizeTransform(clip = false)` as a named argument to
`AnimatedContent`. That parameter does not exist on
`AnimatedContent` — it belongs inside `transitionSpec`,
on `togetherWith`. The bogus named argument poisoned
overload resolution, so `targetState`, `label`, the
transition lambdas and the content lambda all reported
mismatches too.

Fix: the `SizeTransform` now rides on `togetherWith`:

```kotlin
transitionSpec = {
    (slideInVertically { it } + fadeIn())
        .togetherWith(
            slideOutVertically { -it } + fadeOut(),
            sizeTransform = SizeTransform(clip = false)
        )
}
```

## 2. StoreScreen.kt — 3 errors, 1 cause

`transition.animateFloat(...)` in `affordableGlow` needs
`import androidx.compose.animation.core.animateFloat` —
a different import from `animateFloatAsState`, which was
the one present. The two "cannot infer type" errors were
its cascade (the `tween(1600)` had no expected type).

Fix: added the `animateFloat` import.

## 3. StoreScreen.kt + HolographicMascot.kt — 2 errors, 1 cause

`fillMaxHeight` was used but never imported in either
file (`StoreTileCore` card, shopkeeper counter banner).

Fix: added `import
androidx.compose.foundation.layout.fillMaxHeight` to both
files.

## 4. RewardDetail.kt — 1 error, 1 cause

`Random(seed)` with an Int seed: `java.util.Random`
takes a Long.

Fix: `Random(seed.toLong())` in `CoinBurstParticles`.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- No compile here (no Java/Android SDK) — the Mac rebuild
  is the proof. If errors remain after this build, send
  the lines; each wave so far has been missing imports /
  one misplaced argument, fixed the same way.
