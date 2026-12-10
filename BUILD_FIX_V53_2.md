# BUILD_FIX_V53_2 — 1 error, 1 root cause (2026-11-13)

Same version 53.0.0-v53 / versionCode 530, DB v14 unchanged.
Base: the V53-FIXED tree (LifeQuest-Android-V53-FIXED.zip).

## The user's Mac build failure

Screenshot 2026-11-13 08:26 IST: "Build LifeQuest-Android-V53-FIXED: failed …
with 1 error" — `:app:compileDebugKotlin`, 1 error, all in
`feature/plan/PlanTodayTab.kt:134`:

> Smart cast to 'com.lifequest.app.core.database.DailyReviewEntity' is
> impossible, because 'review' is a delegated property.

The "New Minor Gradle Version Available" notice in the same screenshot
is NOT an error — ignore it, do not upgrade Gradle.

## Root cause (1 for 1 error)

`PlanTodayTab.kt:108` declares

```kotlin
var review by remember { mutableStateOf<DailyReviewEntity?>(null) }
```

`review` is a **delegated property** (`by`). Kotlin cannot smart-cast a
delegated property after a null check, because the getter could return a
different value on every read. The check-in seeding effect at :132–137
did exactly that:

```kotlin
if (review != null && !checkinSeeded) {
    checkinText = review.checkinText   // <- :134, the reported error
```

## Fix (1 file, 1 hunk)

`PlanTodayTab.kt:132–137` — capture the delegated value into a plain
local `val` first, then null-check and read the local:

```kotlin
LaunchedEffect(review) {
    val r = review
    if (r != null && !checkinSeeded) {
        checkinText = r.checkinText
        checkinSeeded = true
    }
}
```

Behaviour is identical: the seeding still runs once, from the same
saved review. The other `review` uses in the file need no change
(:119 uses safe calls `review?.mit1Id` — no smart cast; :110/:329/:391/
:633 are plain assignments). The other new Plan screens were checked:
their `if (x != null)` sites are on plain local vals, which Kotlin
smart-casts fine.

## Durable lesson

**Never smart-cast a delegated property** (`by remember`, `by
collectAsState`, `by mutableStateOf`, …). A null check on one does not
carry to the next read — the compiler rejects it. Capture it into a
plain local `val` first, then check and use the local. Recorded in
`~/AGENTS.md`.

## Verification

- String-aware scanner over the whole tree: 0 unbalanced.
- Version 530 / 53.0.0-v53; DB 14; no other file changed.
- NOT compiled/tested here (no Java/Android SDK on this VM) — Mac
  build + phone checks required. First step: `./gradlew
  testDebugUnitTest`, then rebuild.
- Replace the LifeQuestV53-FIXED folder with this one and rebuild.
  Do NOT uninstall — your data stays.
