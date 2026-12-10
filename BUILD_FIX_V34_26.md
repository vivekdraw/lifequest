# BUILD_FIX_V34_26 — one build error, one root cause

Build error (user screenshot, 2026-10-28): 3 errors, all in
`StoreScreen.kt`, all the same message — "Restricted suspending
functions can invoke member or extension suspending functions only
on their restricted coroutine scope" — at lines 1377, 1379, 1380.

Root cause: the Phase 5 press-scale code in `StoreTileCore`
hand-rolls pointer input with `awaitPointerEventScope` and calls
`pressSource.emit(...)` (a suspending member of
`MutableInteractionSource`) from inside that restricted scope.
Restricted scopes only allow suspending calls that belong to the
scope itself, so all three calls fail. The other
`awaitPointerEventScope` sites in the tree (Celebrations,
TouchTilt) call no `emit` and are unaffected.

Fix (StoreScreen.kt only, 3 call sites + 1 comment): `emit` ->
`tryEmit`, the non-suspending emission, which is legal inside the
restricted scope and is the standard way to feed an
InteractionSource from pointer input. The collector
(`collectIsPressedAsState`) is always active once composed, so
press/release/cancel delivery is unchanged. No behaviour change:
same 0.94f bouncy press scale, same un-consumed observation, same
card click. No other file changed.

Verified: no `.emit(` remains in StoreScreen.kt; balance scanner
0/0. Same version 34.0.0-v34 / versionCode 340, DB 12.
