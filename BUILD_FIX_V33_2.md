# BUILD_FIX_V33_2.md — LifeQuest V33 crash fix, round 2 (same version 330 / 33.0.0-v33)

The user's Mac build of V33-FIXED compiled, installed, and launched,
then crashed on the first screen with a fatal exception. This round
corrects the one root cause. **Nothing was compiled or run here**
(this machine has no Java/Android SDK), so the fix below is "fixed
by reading + crash-log evidence — needs a Mac run to confirm."

No version bump, no migration, no behaviour / game-rule / price /
visual change. DB stays v11. Wrapper stays Gradle 8.11.1.
Version stays versionCode 330 / versionName 33.0.0-v33.

## The crash (verbatim from the user's Logcat)

```
FATAL EXCEPTION: main
java.lang.IllegalArgumentException: Only VectorDrawables and
rasterized asset types are supported ex. PNG, JPG, WEBP
    at androidx.compose.ui.res.PainterResources_androidKt.loadVectorResource(...)
    at androidx.compose.ui.res.PainterResources_androidKt.painterResource(...)
    at com.lifequest.app.feature.onboarding.OnboardingScreenKt.OnboardingScreen(OnboardingScreen.kt:280)
```

The app got past the splash, the startup gate, and navigation, then
crashed drawing the onboarding brand image — so this was a
first-screen crash on a fresh install (onboarding path), not a
database, splash, or permission failure.

## Root cause — `painterResource` cannot load a `<bitmap>` wrapper

Compose's `painterResource()` loads only two kinds of drawable:
vector drawables and real raster files (PNG/JPG/WEBP). The V33
launcher foreground, `R.drawable.ic_launcher_foreground`, is an XML
`<bitmap>` wrapper around the raster layer — a third kind. Passing
it to `painterResource()` throws the IllegalArgumentException above
on every device, every time that composable draws.

Two call sites used it, both rendering the brand crest inside a
72dp circle on a charcoal background:

- `feature/onboarding/OnboardingScreen.kt:280` (the crashed line)
- `feature/profile/SettingsScreen.kt:583` (About section — would
  crash the same way the first time Settings opened)

## Fix

Both sites now load the real raster file directly:

```kotlin
painter = painterResource(R.drawable.ic_launcher_foreground_raster)
```

`ic_launcher_foreground_raster.png` (432x432 RGBA, in
`res/drawable-nodpi/`) is the crest-only PNG the `<bitmap>` wrapper
points at — the same gold crest, on transparency, so it renders
identically inside the existing circles. The launcher adaptive icon
itself is untouched: the `<bitmap>` wrapper is valid there (launcher
and splash load drawables through Resources, not painterResource),
and the splash/startup path was never the problem — the Logcat
proves the app reached the NavHost before crashing.

A tree-wide sweep confirms: zero remaining
`painterResource(R.drawable.ic_launcher_foreground)` usages, zero
other Kotlin references to the launcher drawables, and every other
`painterResource` call in the tree loads a real PNG (the three
anatomy assets) or an anatomy drawable id chosen from those same
PNGs. No `imageResource`/Coil image loading exists in the tree.

## Verification (static only)

- String-aware scanner (`tools/v32_scanner.py`): 68 files,
  0 unbalanced, `()=0 {}=0 []=0`.
- Greps: `ic_launcher_foreground_raster` used at exactly the 2
  fixed sites; raster PNG present and openable (432x432 RGBA);
  DB still v11; version still 330.
- The fix is proven only by the crash log's own contract
  (painterResource + a real PNG cannot throw this exception).
  A device run of onboarding + Settings is still the confirmation.

## Durable lesson

A drawable that is valid in one loading path is not valid in all
of them. `<bitmap>` wrappers and `<adaptive-icon>` XML are fine for
the launcher, the splash theme, and notification builders, but
Compose `painterResource()` accepts only vectors and raster files.
In-app brand images must point at the raster PNG itself
(`*_raster`), never at the launcher layer drawable. When a brand
image is added, grep every `painterResource` call site for
launcher-layer drawables before shipping.
