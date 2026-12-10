# BUILD FIX — V50 (same 50.0.0-v50 / versionCode 500, DB v13)

User's Mac build of V50 failed with 2 errors, all `:app:compileDebugKotlin`,
both in `StoreScreen.kt` ("Assignment type mismatch: actual type is
'androidx.compose.animation.core.Animatable<kotlin.Float, ...>'").

## Root cause — 1 cause for 2 errors

The V50 My Tickets tile (`MyTicketsTile`, StoreScreen.kt) moved the badge
bounce verbatim from the old mode bar, but dropped the `.value` when the
bounce moved. The tile owns the animation directly:

```kotlin
val badgeScale = remember { Animatable(1f) }   // line 1496
```

and its badge read the `Animatable` itself where `graphicsLayer` needs a
`Float`:

```kotlin
.graphicsLayer { scaleX = badgeScale; scaleY = badgeScale }  // line 1547 — wrong
```

`scaleX` and `scaleY` are each a separate assignment, so the one missing
`.value` read as 2 errors. The sibling site in `StoreModePill` (:1391)
looks identical but is correct: there `badgeScale` is a `Float` parameter,
not an `Animatable`.

## Fix — 1 file, 1 line

`feature/store/StoreScreen.kt:1547` (MyTicketsTile badge only):

```kotlin
.graphicsLayer { scaleX = badgeScale.value; scaleY = badgeScale.value }
```

## Verification

- Scanner: 0 unbalanced over 101 files.
- Tree-wide check: no other `Animatable` is passed where a `Float` is
  expected. The other `graphicsLayer` scale sites use a `Float` param
  (`StoreModePill` :1391) or a `by animateFloatAsState` delegated `Float`
  (`pressScale` :1660) — both correct, untouched.
- Version still 50.0.0-v50 / 500, DB v13. No other file changed.
- Diff vs the V50 zip: exactly this 1 line + this note.

## Durable lesson

An `Animatable<Float, …>` is not a `Float`. `graphicsLayer { scaleX = … }`
takes a `Float`, so an `Animatable` read there needs `.value` — the same
trap as reading an `Animatable` in any plain arithmetic. When moving a
bounce from a site that passes `badgeScale.value` (Float param) to a site
that owns the `Animatable`, the `.value` must move with it.
