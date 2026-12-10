# BUILD_FIX_V34_17.md — V34-FIXED-16 build failure (same version 340 / 34.0.0-v34)

Build on the user's Mac (2026-10-28 09:30 IST) failed at
`:app:compileDebugKotlin` with **3 errors, all in
HomeScreen.kt, 1 root cause**. Only 1 line changed (1 added
import). The FIXED-16 fixes (tilt import, swipe opt-in) are
confirmed working — no errors in TouchTilt.kt or the swipe
code this round.

## Root cause — missing `positionInWindow` import

Two errors: `Unresolved reference 'positionInWindow'` at line
291 (root Box frame) and line 591 (reminder-row frame). Both
are the Phase-2 floating "+5" spawn-point measurements.

`positionInWindow()` DOES exist — but it is an EXTENSION
function on `LayoutCoordinates`, declared in
`androidx.compose.ui.layout` (verified against the official
API reference: it sits in the "Extension functions" section
of the LayoutCoordinates page, alongside `positionInRoot()`
and `positionInParent()`). Extension functions must be
imported; HomeScreen.kt imported `onGloballyPositioned` from
that package but not `positionInWindow`, so both call sites
failed.

Fix: added `import androidx.compose.ui.layout.positionInWindow`.
No call site changed; both measurements keep their exact
semantics (window coordinates, root origin subtracted).

## The third error

The middle diagnostic ("Argument type mismatch: actual type
'kotlin.String', but Offset was expected", line hidden in the
screenshot) sits on the same broken operator chain as the
line-591 call — `coords.positionInWindow() - rootOrigin +
Offset(...)`. Every Offset/String argument in the new code
was re-audited by grep: the `CombatText` call matches its
data-class order (id, start, text), all `Offset(...)` calls
take two Floats, and no String flows into an Offset
parameter anywhere in the file. It is a knock-on diagnostic
of the unresolved call, and resolves with the import. If it
survives the rebuild, it is a new cause — send its full line
number and message.

## Verification (static only)

- String-aware scanner: 74 files, 0 unbalanced.
- Grep audit: the import is present; both `positionInWindow()`
  call sites resolve to it; zero remaining references to the
  name outside those sites; no TODO added.
- No compile here (no Java/Android SDK) — the Mac rebuild is
  the proof.
