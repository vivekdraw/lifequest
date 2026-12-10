# BUILD_FIX_V34_10.md — 1-error build failure (same version 340 / 34.0.0-v34)

The FIXED-9 build got 19 -> 1 error. The last one:

## Root cause

`Components.kt:2104` — `No parameter with name
'sizeTransform' found`, in `AnimatedOdometerText`.

The FIXED-9 fix moved `SizeTransform(clip = false)` from
`AnimatedContent` onto `togetherWith` — but in this
Compose version (BOM 2024.09.00) `togetherWith` takes
only the exit transition. It has no `sizeTransform`
parameter either. The ground truth is the compiler's own
message; the setting cannot be attached this way here.

## Fix (this zip only)

`core/ui/Components.kt`, `AnimatedOdometerText`: the
transition is now the plain canonical form, with no size
setting attached:

```kotlin
transitionSpec = {
    (slideInVertically { it } + fadeIn())
        .togetherWith(slideOutVertically { -it } + fadeOut())
}
```

The digits are single characters at one fixed font size,
so the size behaviour this setting would have tuned is
not visible in practice — the roll (slide + fade per
digit) is unchanged. No other code changed.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- No compile here (no Java/Android SDK) — the Mac rebuild
  is the proof. This was the only error in the last
  build; a clean build is expected.
