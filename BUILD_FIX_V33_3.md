# BUILD_FIX_V33_3.md — LifeQuest V33 crash fix, round 3 (same version 330 / 33.0.0-v33)

The user's Mac build of V33-FIXED-2 compiled, installed, launched,
and ran (onboarding opened, taps/scrolls worked, the CameraX screen
opened), then crashed on returning from the camera with a photo.
This round corrects the one root cause. **Nothing was compiled or
run here** (this machine has no Java/Android SDK), so the fix below
is "fixed by reading + crash-log evidence — needs a Mac run to
confirm."

No version bump, no migration, no behaviour / game-rule / price /
visual change. DB stays v11. Wrapper stays Gradle 8.11.1.
Version stays versionCode 330 / versionName 33.0.0-v33.

## The crash (verbatim from the user's Logcat)

```
FATAL EXCEPTION: main
java.lang.ClassCastException: java.lang.String cannot be cast to java.lang.Void
    at ...QuestDetailScreenKt$QuestDetailScreen$2$1$1.emit(QuestDetailScreen.kt:139)
    at kotlinx.coroutines.flow.StateFlowImpl.collect(StateFlow.kt:396)
    at kotlinx.coroutines.flow.ReadonlyStateFlow.collect(Share.kt:2)
```

The Logcat timeline proves the trigger: the camera opened at
16:58:30, the photo flow ran, and the crash fired at 16:58:42 on
the tap that returned to Quest Detail with a captured result.

## Root cause — `getStateFlow` with a bare `null` infers the wrong type

`QuestDetailScreen.kt:139` read the camera result off the navigation
entry's `SavedStateHandle` like this:

```kotlin
handle.getStateFlow(CAMERA_RESULT, null).collect { cameraResult = it }
```

`getStateFlow(key, initialValue)` is generic in the value type, and
with a bare `null` and no expected type Kotlin infers the wrong
type parameter (the emitted values are then cast to `Void` at the
collector). The flow sits quiet while the value is null, so the
screen renders fine — but the moment the camera screen stores its
result, a `String` (`"start|/path"` / `"end|/path"`, see
`CameraScreen.kt:314`), the first emission throws
`ClassCastException: String cannot be cast to Void` inside `emit`.

This is the only `getStateFlow` call in the whole tree, and the
setter side was already correct (it stores a String and the
consumers already remove it with an explicit `remove<String>`).

## Fix

One explicit type argument — the value is a nullable String:

```kotlin
handle.getStateFlow<String?>(CAMERA_RESULT, null).collect { cameraResult = it }
```

No other line changed. The camera-result flow is otherwise
unchanged: consume-first removal, file validation on disk, start /
end handling, and the double-tap guard all stay exactly as they
were. A tree-wide sweep confirms zero remaining bare-`null`
`getStateFlow` calls.

## Verification (static only)

- String-aware scanner (`tools/v32_scanner.py`): 68 files,
  0 unbalanced, `()=0 {}=0 []=0`.
- Greps: `getStateFlow` occurs exactly once (the fixed line, now
  with `<String?>`); DB still v11; version still 330.
- The fix is proven only by the crash log's own contract (a
  `StateFlow<String?>` cannot throw String-to-Void on emission).
  A device run of start-evidence + end-evidence capture is still
  the confirmation.

## Durable lesson

Never call `SavedStateHandle.getStateFlow(key, null)` with a bare
`null`. Without an explicit type argument (or a typed null), the
inferred type is wrong and the crash waits silently until the
first real value is written — which is exactly the happy path
(camera returns with a photo). Always write
`getStateFlow<String?>(KEY, null)` (or the real value type) and
grep for bare-`null` `getStateFlow` calls before shipping any
navigation-result flow.
