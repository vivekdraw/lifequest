# BUILD_FIX_V34.md — LifeQuest V34 build fix (same version 340 / 34.0.0-v34)

The user's Mac build of V34 failed `:app:compileDebugKotlin`
with **4 errors, all in Motion.kt**. This round corrects the 2
root causes. **Nothing was compiled or run here** (this machine
has no Java/Android SDK), so the fix below is "fixed by reading
+ build-output evidence — needs a Mac rebuild to confirm."

No version bump, no migration, no behaviour / visual change.
DB stays v11. Version stays versionCode 340 / 34.0.0-v34.

## The 4 errors (verbatim from the Build Output screenshot)

```
Unresolved reference 'slideIntoContainer'. :24
Unresolved reference 'slideOutOfContainer'. :25
Argument type mismatch: actual type is 'SpringSpec<Float>' (x2)
```

## Root causes — 2, not 4

1. **Wrong imports (2 errors).** `slideIntoContainer` and
   `slideOutOfContainer` are NOT top-level functions in
   `androidx.compose.animation` — they are member functions of
   `AnimatedContentTransitionScope`. Importing them as top-level
   names cannot resolve. Fix: both imports deleted. Inside the
   `AnimatedContentTransitionScope<NavBackStackEntry>` extension
   functions the calls resolve to the scope's own members, so
   no import is needed at all.

2. **Wrong spec type (2 errors).** The slide functions animate
   an `IntOffset` (a pixel offset), so their `animationSpec`
   must be a `FiniteAnimationSpec<IntOffset>`. Turn 1 passed
   `HoloMotion.SmoothSpatialSpring`, a `SpringSpec<Float>` —
   a type mismatch at both call sites. Fix: new
   `HoloMotion.SmoothSpatialOffsetSpring`, a
   `spring<IntOffset>` with the SAME damping/stiffness
   (NoBouncy / Low) plus an explicit `IntOffset(1, 1)`
   visibility threshold, used by `holoForwardEnter` and
   `holoPopExit`. The Float spring is untouched and still
   used by every Float animation.

## Verification (static only)

- String-aware scanner (`tools/v32_scanner.py`): 69 files,
  0 unbalanced, `()=0 {}=0 []=0`.
- Greps: zero remaining `slideIntoContainer`/`slideOutOfContainer`
  imports; both slide call sites now use
  `SmoothSpatialOffsetSpring`; no other call site uses the
  offset spring or the slide functions.
- The fix is proven only by the compiler's own contract
  (member resolution + IntOffset spec). A Mac rebuild is
  still the confirmation — and a clean V34 build is the
  gate before Turn 2 is layered on.

## Durable lesson

`slideIntoContainer` / `slideOutOfContainer` live ON
`AnimatedContentTransitionScope` — never import them.
And a spring spec's type parameter must match what is being
animated: Float specs for alpha/scale, IntOffset specs for
slide offsets. When a slide transition is written, define
the offset spring next to the float spring and name it so
the two can never be swapped.
