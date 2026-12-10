# BUILD_FIX_V47 — Mac build failure, 6 errors, 1 root cause

- Version: **47.0.0-v47, versionCode 470, DB v13 unchanged** (same as V47).
- Mac build of V47 failed 2026-10-31 14:08 IST with 6 errors:
  `:app:kspDebugKotlin` 1 error (collapsed, details not shown) and
  `:app:compileDebugKotlin` 5 errors, all in `HolographicMascot.kt`:
  "Unresolved reference 'rememberSaveable'" at :50, :592, :593, and
  "'operator' modifier is required on 'FirNamedFunctionSymbol
  kotlin/compareTo' in 'compareTo'" at :640 and :694.

## Root cause (1 cause, 5 compile errors)

The V47 F-09 video fix (Slice D) added `rememberSaveable` uses to
`HolographicMascot.kt` with the import in the WRONG package:

```kotlin
import androidx.compose.runtime.rememberSaveable   // WRONG — no such symbol
```

`rememberSaveable` lives in `androidx.compose.runtime.saveable`, NOT in
`androidx.compose.runtime` (where plain `remember` lives). Every other file
in the tree uses the correct form (`ProfileScreen.kt:85`,
`MainActivity.kt:7`). The wrong import makes the symbol unresolved at the
import line itself (:50) and at both call sites (:592, :593).

The two `compareTo` errors are cascades of the same cause, not a second
bug: with `rememberSaveable` unresolved, `savedPositionMs` and
`startedAtMs` have error types, so the `>` comparisons built on them —
`if (remaining > 0)` at :640 and `if (savedPositionMs > 0)` at :694 —
fail in the compiler's FIR checker with the `compareTo` complaint.
No `compareTo` exists anywhere in the file.

## Fix (1 file, 1 line)

`core/ui/HolographicMascot.kt:50`:

```kotlin
import androidx.compose.runtime.saveable.rememberSaveable
```

Nothing else changed. No behaviour change: the video pause/resume,
once-guard, and rotation-position logic are exactly as V47 wrote them.

## The kspDebugKotlin error (1 error, collapsed)

Not fixed by this change and not visible in the screenshot: V47 changed
no entities/DAOs, so Room KSP received no new input. Most likely stale
incremental state (a collapsed ksp error with no detail also appeared
in the V22 build). After replacing the folder: **Build → Clean Project**,
then rebuild. If the ksp error is still there after a clean build, tap
it open in Android Studio and send the first error lines.

## Verification (here, no Java/Android SDK on this VM)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`): 0 unbalanced
  on 99 files.
- `rememberSaveable` import now the correct `saveable` package; zero
  remaining `import androidx.compose.runtime.rememberSaveable` (wrong
  package) tree-wide; the two usages at :592/:593 resolve against it.
- Version still 470 / 47.0.0-v47, DB v13, no other file differs from V47.
- NOT compiled/tested here — Mac rebuild required; do not call it passing.

## How to install

Replace the LifeQuestV47 folder with this one and rebuild. Do NOT
uninstall the app (local data must survive). Ignore the "Minor Gradle
Version Available" notice — it is not an error.
