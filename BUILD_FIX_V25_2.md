# BUILD FIX 2 — LifeQuest V25-FIXED-2

Your rebuild went from 29 errors down to 8, all in Celebrations.kt.
Those 8 come from just 2 causes, both fixed here.
Unzip, replace your LifeQuestV25 folder, rebuild the same way.
Everything from V25-FIXED is still inside, and no animation changed.

## Cause 1 — a missing import (7 of the 8 errors)

The level-up light rays and the shimmer row both use
`infinite.animateFloat(...)`, but Celebrations.kt never imported
`animateFloat`. Fix: added

    import androidx.compose.animation.core.animateFloat

That one missing line caused 7 errors, not 1: the two
"Unresolved reference 'animateFloat'" errors, plus the knock-ons —
because the compiler could not resolve `animateFloat`, it also could
not work out the types on those lines ("Cannot infer type" x4) and
the shimmer's `tx * wPx` line failed too. All of those clear once the
import is there.

## Cause 2 — clickable called the wrong way (1 error)

`clickableNoRipple` called
`androidx.compose.foundation.clickable(...)` using the full path.
`clickable` is an extension on Modifier, and extensions cannot be
called by full path without a receiver. Fix: imported `clickable`
and call it as `this.clickable(...)` instead. Same behaviour —
taps with no ripple, exactly as before.

## What did not change

Nothing else. All V25-FIXED fixes are intact, all animations behave
exactly as before, DB still v9, reminder fix still inside.

## Honest note

I missed these two in the last round: I checked the imports against
most usages but missed `animateFloat`, and I misjudged the qualified
`clickable` call. This time your error list was fully expanded, so
all 8 are accounted for here (7 + 1). This could not be compiled
here (no Android SDK on this machine) — please rebuild on your Mac.
