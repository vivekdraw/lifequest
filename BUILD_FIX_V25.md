# BUILD FIX — LifeQuest V25-FIXED

Your V25 build failed with 29 errors. This zip fixes the real causes.
Unzip, replace your LifeQuestV25 folder, rebuild the same way.
Nothing else changed: same features, same animations, DB still v9,
and the V24-FIXED reminder fix is still inside.

## Root cause 1 — a name that does not exist in Compose

The code used `FastOutLinearEasing`. That easing does not exist.
The real name is `FastOutLinearInEasing` (checked against the
official Compose docs). Fixed in:

- `core/ui/Motion.kt` — import + the `exit` motion token
- `MainActivity.kt` — import + exit + pop-exit screen transitions

This was all 3 of MainActivity's errors, plus part of Motion's.

## Root cause 2 — animateFloatAsState has no initialValue

`animateFloatAsState` in Compose only takes a target value — there is
no `initialValue` parameter (again, checked against the official docs).
V25 passed `initialValue` in 6 places, and each one failed:

- `core/ui/Celebrations.kt` — checkmark pop (scale + draw),
  XP count-up, ghost XP bar
- `feature/store/StoreScreen.kt` — season node pop
- `feature/questboard/QuestBoardScreen.kt` — completed-row check pop

Fix (same visible result, legal code): each animation now starts from
its start value and flips to its final value with a small `go` flag
switched on by `LaunchedEffect` — so the checkmark still pops from
small, the XP number still counts up from 0, the bar still fills from
0, and the node still pops from 0.7. Behaviour is unchanged.

## Root cause 3 — stagger list passed two values, not one

`staggerInModifier` in `Celebrations.kt` called
`animateFloatAsState(0f, 1f, ...)` as if it took a start and an end
value. It only takes one target value. Rewritten with named
`targetValue` + `animationSpec` arguments and the same `go` flag.
List rows still fade and rise in staggered, exactly as before.

## Cleanup

Removed the unused `Motion.playful()` / `Motion.routine()` helpers
(nothing in the app called them) and their now-unused imports, so no
dead code can cause errors.

## What did not change

No animation was removed or weakened. No feature, formula, reward,
voucher rule, season milestone, loyalty rule, or screen was touched.
The V24-FIXED reminder fix (`setExpedited` removal) is intact.

## Honest note

This could not be compiled here (no Android SDK on this machine),
so please rebuild on your Mac. The error groups for Celebrations.kt
and Motion.kt were collapsed in your screenshot, so if anything still
fails after this fix, expand those two groups and send me the exact
error text — I will fix the rest the same way.
