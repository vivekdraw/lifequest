# BUILD FIX — V23 (1 error)

## The error
`ProfileScreen.kt` — "None of the following candidates is applicable:
fun Modifier.background(brush: Brush...) / fun Modifier.background(color: ...)"
Build stopped at `:app:compileDebugKotlin` with exactly 1 error.

## The cause (in simple words)
The badge circles in the badge cabinet used one background that was sometimes a
gold gradient and sometimes a flat raised colour:

```kotlin
.background(
    if (b.earned) Brush.linearGradient(listOf(gold, orange))
    else LQColors.SurfaceRaised
)
```

Android has two different `background()` versions — one takes a gradient, one
takes a flat colour — and when the two choices are different kinds, it cannot
pick one, so the build fails. (The same badge pattern in ProgressScreen was
already written the correct way, with both choices as gradients.)

## The fix (ProfileScreen.kt, badge cabinet only — nothing else changed)
The flat-colour choice is now also a gradient, made of the same colour twice,
so it looks exactly the same as before:

```kotlin
.background(
    if (b.earned) Brush.linearGradient(listOf(Color(0xFFFFC94D), Color(0xFFFF8A5C)))
    else Brush.linearGradient(listOf(LQColors.SurfaceRaised, LQColors.SurfaceRaised))
)
```

## Checked
- Every other `background(if ...)` in the project was checked: all are
  colour-vs-colour, which is fine. This was the only gradient-vs-colour mix.
- Bracket balance of ProfileScreen.kt re-verified after the edit.
- Version unchanged: 23.0.0-v23, DB v9. No other file changed.

## How to use
Unzip, replace the LifeQuestV23 folder, run again. The warnings about Gradle
versions are only notices, not errors.
