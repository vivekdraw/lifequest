# BUILD_FIX_V34_16.md — V34-FIXED-15 build failure (same version 340 / 34.0.0-v34)

Build on the user's Mac (2026-10-28 01:24 IST) failed at
`:app:compileDebugKotlin` with **4 errors, 2 root causes**.
Only 2 lines changed in total (1 deleted import, 1 added
opt-in + 1 added import).

## Root cause 1 — TouchTilt.kt, 1 error

`Unresolved reference 'awaitPointerEventScope'` at the import
line. The code imported it from
`androidx.compose.foundation.gestures`, where no such
top-level function exists. Verified against the official API
reference: `awaitPointerEventScope` is a MEMBER of the
`PointerInputScope` interface
(`androidx.compose.ui.input.pointer`) — it is listed under the
interface's own public functions, apart from the extension
functions. Members are used through the receiver scope and
must never be imported.

Fix: deleted the import line. The call inside `pointerInput`
resolves through the receiver scope. A NOTE in the file's KDoc
records this so the import is never re-added. No behaviour
change: the tilt still observes without consuming.

## Root cause 2 — HomeScreen.kt, 3 errors

The 3 errors were the 3 swipe APIs used by the new
`SwipeableQuestRow`, one error each: `rememberSwipeToDismissBoxState`,
`SwipeToDismissBox`, `SwipeToDismissBoxValue`. In Material3
1.3.0 (this project's BOM 2024.09.00) all three are
`@ExperimentalMaterial3Api`, and using them without the opt-in
is a compile error per API. The APIs themselves exist with
exactly the signatures used (verified against the current
Material3 API reference: state + backgroundContent + enables +
gesturesEnabled + content, and the remember function's
initialValue/confirmValueChange/positionalThreshold) — nothing
about the swipe design needed to change.

Fix: `@OptIn(ExperimentalMaterial3Api::class)` on
`SwipeableQuestRow` plus its import. The opt-in is scoped to
that one function; no other file uses the swipe APIs.

## Verification (static only)

- String-aware scanner: 74 files, 0 unbalanced.
- Grep audit: the bad import is gone from the whole tree; the
  opt-in and all swipe call sites are present; no TODO added.
- No compile here (no Java/Android SDK) — the Mac rebuild is
  the proof. If any error remains, it is a new cause: expand
  the file node in Build Output and send the exact lines.
