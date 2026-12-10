# BUILD_FIX_V32.md — LifeQuest V32 build fix (same version 320 / 32.0.0-v32)

The user's Mac build of LifeQuestV32 failed with **76 errors**
(`:app:compileDebugKotlin`). This fix round corrects the errors that
could be determined by reading the code. **Nothing was compiled here**
(this machine has no Java/Android SDK), so every fix below is
"fixed by reading — needs a Mac build to confirm."

No version bump, no migration, no behaviour / game-rule / price /
visual change. DB stays v10. Wrapper stays Gradle 8.11.1.
Version stays versionCode 320 / versionName 32.0.0-v32.

## Root cause #1 — wrong qualification of `SuggestedQuest` (59 errors)

**Evidence.** `SuggestedQuest` is a TOP-LEVEL data class in
`core/engine/Brain.kt` line 35:

```kotlin
data class SuggestedQuest(val field: Field, val minutes: Int, val title: String)
```

It lives in package `com.lifequest.app.core.engine`, the same package
as `CoachEngine.kt`. It is NOT a member of `object BrainEngine`.

`CoachEngine.kt` lines 247 and 253 wrongly wrote
`BrainEngine.SuggestedQuest`, which does not exist. That one mistake
cascaded into all 59 CoachEngine errors reported by the user
("Unresolved reference 'SuggestedQuest'", "Cannot infer type",
unresolved `field` / `title` / `minutes` / `it`, argument type
mismatches).

**Fix.** In `app/src/main/java/com/lifequest/app/core/engine/CoachEngine.kt`,
both occurrences replaced with the unqualified name (same package, no
import needed):

- line 247: `private fun suggestionCandidates(input: CoachInput): List<SuggestedQuest>`
- line 253: `compareByDescending<SuggestedQuest> { it.field in liked }`

Re-grep confirms zero remaining `BrainEngine.SuggestedQuest` anywhere.
The whole `CoachEngine.kt` (683 lines) was re-read after the fix: no
other wrong qualification remains. The other `BrainEngine.*`
qualifications in the file are correct, because `CoachFact`,
`CoachSnapshot` and `RecommendationPick` ARE nested inside
`object BrainEngine`, and every `BrainEngine.*` member called
(`suggestQuest`, `smartQuestOptions`, `suggestedGoalFor`,
`styleThought`, `thoughtOfDay`, `coachMessage`, `recommendActivitiesForPlayer`,
`conciergePicks`, `coachFactItems`, `lostAdvice`, `clearedLine`,
`exchangeLine`, `questThought`, `storeThought`, `progressThought`,
`profileThought`, `createThought`, `clearedThought`, `dailyInsight`,
`coachFacts`, `thoughtFacts`, `lostThought`) was verified to exist
with a matching signature in `Brain.kt`.

**Files changed:** `CoachEngine.kt` only (2 lines).

## Root cause #2 — wrong argument name on `LQOptionCard` (2 errors)

**Evidence.** `LQOptionCard` is declared in `core/ui/Components.kt`
with parameter `supportingText: String?`. `SettingsScreen.kt` called
it with a non-existent argument name `blurb =` at two call sites.

**Fix.** In `app/src/main/java/com/lifequest/app/feature/profile/SettingsScreen.kt`:

- line 315: `blurb = style.blurb` → `supportingText = style.blurb`
- line 326: `blurb = null` → `supportingText = null`

Values are a `String` and `null` — type-correct, no behaviour change.
A named-argument audit of every shared-composable call site in the
project found no other wrong argument names.

**Files changed:** `SettingsScreen.kt` only (2 lines).

## Accounting: 61 of 76 errors explained — 15 NOT yet accounted for

59 (root cause #1) + 2 (root cause #2) = 61. **15 errors remain
unaccounted for.** Extensive audits (below) found no further compile
error by reading. The remaining 15 are most likely in file(s) whose
Build Output node was collapsed in the screenshot the user sent (only
the CoachEngine.kt node was visible/expanded).

**What to photograph next (please):** in Android Studio, open the
Build Output panel for the failed `:app:compileDebugKotlin` task and
expand every file node BELOW `CoachEngine.kt` (the nodes that were
collapsed). Photograph the file names plus the first error line under
each. That list names the remaining root cause(s) exactly — do not
guess from the count alone.

## Audits performed (no further fixes needed — all clean)

- **Brain.kt API map:** every `BrainEngine.*` reference project-wide
  checked against the members actually inside `object BrainEngine`;
  top-level classes (`SuggestedQuest`, `CoachTone`, `CoachMessage`)
  must not be qualified — only the two fixed spots were wrong.
  `storePickLine` was deleted in V32; zero callers remain (only a
  harmless KDoc mention in `CoachEngine.kt:39`, comments don't compile).
  `priceOfReward` is private with zero external callers.
- **CoachSheet.kt** (197 lines, read in full) and **ChallengeMeta.kt**
  (58 lines, read in full): clean.
- **Components.kt** new/changed components (lines 1162–1840): all
  `@Composable` annotations present; signatures verified
  (`LQFilledCard` incl. `onClick`, `LQPrimary/Secondary/DestructiveButton`,
  `LQFilledChip` incl. `selectedFill`, `LQFieldChip`, `LQStatusBadge`,
  `LQMetricTile`, `LQCoachPanel`, `LQTextField` incl. `isError` /
  `errorText` / `singleLine`, `LQBottomSheet` ColumnScope content,
  `LQConfirmDialog`, `LQOptionCard`, `LQWrappingChip`, `LQRarityBadge`,
  `LQPricePill`, `LQRewardIconTile`, `LQErrorCallout`, `LQDivider`,
  `LQProgressBar`, `LQEmptyState` / `LQLoadingState` / `LQErrorState`,
  `LQSectionHeader`). Two `StatusChip` overloads resolve unambiguously
  by first-parameter type.
- **Theme.kt** (read in full): Canvas/Background both `#000000`;
  `contrastOn` / `darkenFill` signatures valid; Gold opaque.
- **Import audit** (scripted, all `.kt` files): 13 suspects, all false
  positives (fully-qualified usages). No missing import found — the
  V30 `Box` / V31 `border` pattern does not recur.
- **Named-argument audit** (scripted, all shared composables): only
  the two `blurb` errors above.
- **Dangling-reference audit** (V31 declarations vs V32): 2 candidates,
  both false positives (deleted local vals `accent` / `counts`; V32
  usages are independent locals/params).
- **Diff review V31 → V32, every changed file** (MainActivity,
  Motion, Celebrations, QuestClearedScreen, FieldDetailScreen,
  CameraScreen, OnboardingScreen, GoalsScreen, ChallengesScreen,
  RewardDetail, LostScreen, ProfileScreen, ProgressScreen, StoreScreen,
  CreateQuestScreen, QuestDetailScreen, SettingsScreen,
  PurchasesScreen, QuestBoardScreen, HomeScreen, Brain.kt, Icons.kt,
  Theme.kt, build.gradle.kts, themes.xml): added lines checked against
  the APIs they call — DAO methods, engine members
  (`PurchaseEngine`, `StoreEconomy`, `ProgressionEngine`,
  `RecurringEngine`, `ReminderScheduler`, `NotificationPrefs`,
  `DailyActivityScheduler`, `CelebrationPrefs`, `PersonalizationPrefs`),
  `Formulas` signatures, enum entries, exhaustive `when` branches,
  ColumnScope/RowScope `weight()` use, semantics imports, and
  removed-import leftovers (MainActivity `border`/`Button`/`Brush`,
  FieldDetailScreen `Card`/`Brush`, QuestClearedScreen `Button` /
  `AlertDialog` / `TextButton` / `Color`). All clean.
- **CoachEngineTest.kt** (611 lines, test source — compiles
  separately under `compileDebugUnitTestKotlin`, so NOT part of the
  76 main-source errors): API usages verified against
  CoachEngine/BrainEngine/Models; helper constructors correct. No
  test-source fix needed.

## Verification done here (static only — no compile possible)

- String-aware char scanner (`tools/v32_scanner.py`, skips string /
  char literals and comments): **43 files, 0 unbalanced, 0/0/0**
  on `app/src/main` after the fixes.
- Greps: `screenGlow` 0; `Log.` 0; `cancelUniquePeriodicWork` 0;
  gallery/photo-picker APIs 0; `BrainEngine.SuggestedQuest` 0.
- Manifest: permissions unchanged (CAMERA, POST_NOTIFICATIONS,
  RECEIVE_BOOT_COMPLETED only); the single `INTERNET` match is the
  comment "No INTERNET permission in V1" — the app stays offline.
- Catalogue JSONs untouched; anatomy PNGs/geometry untouched;
  `Models.kt` / `Entities.kt` untouched by this fix round.

## How to build (unchanged from V32)

Replace the project folder, rebuild (do NOT uninstall — local data
must survive). Gradle JDK 21 (≤ 23), Gradle wrapper 8.11.1,
Android SDK API 36. If the build still fails, photograph the expanded
Build Output nodes described above and send them back.
