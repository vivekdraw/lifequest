# LifeQuest V29 — UI/UX, branding, launch, motion & product upgrade (on V28)

Version: **29.0.0-v29, versionCode 290** (V28 was 280). DB stays **v10 — no migration,
no schema change, no data wipe**. All new state (onboarding flag, haptics toggle,
dismissed concierge picks) lives in SharedPreferences. Fully offline; no new
permission except the existing CAMERA / POST_NOTIFICATIONS / boot ones, and no
INTERNET permission was added.

## 1. Design direction + most important improvements

- **One colour system, evolved, not replaced.** `LQColors` now carries the V29
  tokens: background near-black `#07070B` (surfaces stay distinguishable, not
  pure black), base surface `#101017`, raised card `#171522` / `#1C1728`,
  primary violet `#A259FF` family, gold `#FFC94D` (rewards/special only),
  success `#3DDC97`, warning `#FFB84D`, danger `#FF4D5E` (real risk/loss only).
  No second competing palette was created.
- **One stable primary bar** (Material 3 `NavigationBar`): Today / Quests /
  Create / Store / Progress on every top-level screen, with a 56dp violet
  centre Create action, a visible selected indicator + bold label, and
  content descriptions on every item. Tapping the selected destination stays
  put; other taps never push duplicates (`launchSingleTop` + `popUpTo("home")`
  with state saving). Child screens hide the bar and use system Back + their
  visible back action.
- **Today answers in seconds**: one merged HUD (unchanged V24 dedup), a new
  "Next up" hero (ACTIVE first, then soonest UPCOMING, then PENDING) placed
  before the anatomy, a danger module that appears ONLY when something is
  actually at risk, a visible Goals entry card when goals exist, then the
  existing Today's Quest list, Daily Activities, suggestion card, Next Treat
  strip and Coach — all present, nothing deleted.
- **Anatomy untouched where it matters**: same PNG art, same V13 node
  geometry (positions/sizes unchanged). Only the stage height was trimmed
  500dp → 440dp. Node-gap check at 440dp: left column spacing
  0.16 × 440 = 70.4dp, right column ~93dp — both above the 58dp column
  height, so columns still cannot overlap. Glow intensity was not increased.
- **Legibility**: every 7–10sp essential caption in the app was raised to
  11sp (69 occurrences). No 7–10sp font size remains in the codebase.
  Status is never colour-alone in new V29 surfaces (`StatusChip` pairs colour
  + icon + label).
- **Calmer motion + restrained haptics**: existing `Motion` tokens were
  already inside the V29 targets (press 150ms, small 250ms, screen 300ms,
  celebration 900ms) so they were kept, not retuned. All haptics now route
  through one helper (`Haptics` in `V29Prefs.kt`) honoured by a Settings
  toggle; QuestCleared additionally forces celebration OFF when the system
  animator-duration scale is 0 (read defensively via `Settings.Global`).

## 2. Screens / components / assets changed (file paths)

- `app/build.gradle.kts` — version lines only + the ONE new dependency
  `androidx.core:core-splashscreen:1.0.1`.
- `app/src/main/AndroidManifest.xml` — `android:allowBackup="false"` (see §7);
  launcher Activity theme → `Theme.LifeQuest.Starting`.
- `app/src/main/res/values/themes.xml` — new `Theme.LifeQuest.Starting`
  (SplashScreen API, `#07070B` background, refined icon, then `Theme.LifeQuest`).
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` (new) +
  `app/src/main/res/mipmap-anydpi-v33/ic_launcher.xml` (new) — themed icon for
  API 33+. The foreground vector itself is unchanged (V24 concept kept), so
  the existing legacy PNGs still match and were NOT regenerated.
- `app/src/main/java/com/lifequest/app/MainActivity.kt` — rewritten nav:
  stable bar, splash install, onboarding gate, 720dp centred max-width content
  on wider screens, evidence-cleanup scheduling, launch-time notification
  permission request REMOVED.
- `app/src/main/java/com/lifequest/app/core/ui/Theme.kt` — tokens evolved in place.
- `app/src/main/java/com/lifequest/app/core/ui/Components.kt` — appended only:
  `LQSpacing` (4/8/12/16/24/32dp rhythm, 16–20dp radii), `StatusChip`,
  `LQSectionHeader`. V28 uniform blocks and `AnatomyStage` untouched.
- `app/src/main/java/com/lifequest/app/core/ui/V29Prefs.kt` (new) — onboarding
  flag, haptics toggle, dismissed concierge ids, `Haptics` helper,
  `isSystemAnimationOff()`.
- `app/src/main/java/com/lifequest/app/core/engine/V29Logic.kt` (new) — pure
  logic: `findOverlap` + next-free-slot, `computeWeeklyReview`,
  `shouldShowOnboarding`.
- `app/src/main/java/com/lifequest/app/feature/onboarding/OnboardingScreen.kt` (new)
  — 3 skippable steps, progress indicator, Back/Skip, no account, no network.
- `app/src/main/java/com/lifequest/app/feature/profile/SettingsScreen.kt` (new)
  — Preferences, Notifications, Accessibility & motion, Privacy & data, About,
  Tools links, Danger zone (double-confirm wipe).
- `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` — Next-up
  hero, danger module (risk-only), Goals entry card, stageHeight 440dp.
- `app/src/main/java/com/lifequest/app/feature/quest/CreateQuestScreen.kt` —
  NON-BLOCKING overlap warning with a tappable "start at … instead" chip
  (never auto-changes the plan), commitment summary before the CTA
  (schedule, edit/lock window, recovery window; XP/coins stay hidden), save
  guard (`isSaving`, button disabled while saving), `imePadding()`, and a
  contextual notification-permission ask after a successful save.
- `app/src/main/java/com/lifequest/app/feature/progress/ProgressScreen.kt` —
  Weekly review card (completed count, strongest/neglected fields, one
  practical next step, linked goal), remembered derivation, calm wording.
- `app/src/main/java/com/lifequest/app/feature/store/StoreScreen.kt` — still a
  `LazyColumn` root with remembered lists and capped cascade (V26-FIXED perf
  intact); concierge renamed "On-device Concierge Picks" with on-device copy,
  per-pick dismiss (✕, 48dp hitbox) persisted in prefs, wishlist heart
  hitbox raised to 48dp via padding, "My Purchases →" link (nav param added
  with a default so existing call sites still compile), "Recommended for You"
  copy now says computed on this phone. Section order reconciled, not
  rebuilt: Concierge → Forge → For You Now (affordable) → Almost Yours →
  Dream Rewards (locked) → Wishlist → Browse (all categories) → Memory Album.
  No duplicate sections were created.
- `app/src/main/java/com/lifequest/app/feature/cleared/QuestClearedScreen.kt` —
  "Smart pick for your break (on-device)" copy + system reduced-motion OFF.
  One focal success point and skippable celebration were already present.
- `app/src/main/java/com/lifequest/app/feature/profile/ProfileScreen.kt` —
  Tools section (Goals, Challenges, Purchases, History, Lost, Settings,
  Restart tour) + privacy copy now states no cloud backup.
- `app/src/main/java/com/lifequest/app/feature/lost/LostScreen.kt`,
  `.../lost/ChallengesScreen.kt`, `.../engine/Brain.kt` (strings only),
  `.../engine/StatusRefresh.kt` (comment only) — "doom" language rephrased to
  supportive "backlog / recovery load" wording; mechanics unchanged. The only
  remaining "doom" tokens are internal identifiers (`doomOpen`, `doomTier`)
  and a comment stating the banned-words rule.
- `app/src/main/java/com/lifequest/app/core/ui/Celebrations.kt` — all 7 direct
  `performHapticFeedback` calls (including `bounceClick`) now go through
  `Haptics.perform`; the only remaining direct call is inside the helper.
- `app/src/main/java/com/lifequest/app/core/database/Daos.kt` — added
  `@Query DELETE FROM …` `deleteAll()` methods only (schema unchanged; the
  reward catalogue is deliberately NOT wiped — it is seed data, so the Store
  still works immediately after a wipe).
- `app/src/main/java/com/lifequest/app/core/notifications/Reminders.kt` —
  appended `EvidenceCleanupWorker` + `EvidenceCleanupScheduler` (daily).
- `app/src/main/java/com/lifequest/app/feature/questdetail/QuestDetailScreen.kt` —
  comment-only proof note; visible camera behaviour unchanged (see §5).
- Font bump touched `GoalsScreen`, `QuestBoardScreen`, `PurchasesScreen`
  (font sizes only) and every other screen listed above.

### Final route map (all reachable, nothing deleted)

- Primary bar: `home` (Today) · `quests` · `create` · `store` · `progress`.
  `profile` keeps the bar (it has no in-screen back action; hiding it would
  strand the user — documented adaptation).
- Avatar (top-right header action on Today) → `profile` → Tools → all of:
  `goals`, `challenges`, `purchases`, `quests` (History), `lost`, `settings`,
  `onboarding` (restart tour).
- Quests screen links → `goals`, `challenges`, History. Store screen link →
  `purchases`. Today danger module (risk-only) → `lost`. Detail routes:
  `quest/{questId}`, `cleared/{questId}`, `field/{fieldName}` — all hide the
  bar, all reachable from their existing entry points.
- New routes: `onboarding` (gated, see §3), `settings`.

## 3. New features vs intentional backlog

NEW in V29: stable primary navigation; SplashScreen launch; first-run
onboarding (gated: flag unset AND no quests AND no XP AND no coins — returning
updaters never see it; restartable from Settings); Settings hub; haptics
toggle; concierge dismiss; Create overlap warning + commitment summary +
save guard + contextual permission ask; Today Next-up hero + risk-only danger
module + Goals entry card; Progress weekly review card; `allowBackup=false`
+ Privacy section; daily evidence cleanup for COMPLETED quests (30 days
post-settlement); double-confirm "Delete all local data" (cancels WorkManager
work, clears user tables + prefs + evidence files, returns to onboarding);
themed monochrome launcher icon; 720dp centred max-width on wide screens;
11sp minimum for essential captions; system reduced-motion support.

BACKLOG (explicitly NOT built, with reasons): full local export/import (too
risky for evidence privacy + migration correctness in this release); weekly
planning calendar view; home-screen widgets / notification actions; full
tablet/foldable rail layouts (only the low-risk max-width rule was applied);
dedicated routine overview (already covered by the V27 Routines filter —
duplicating it would create a second recurrence surface).

## 4. Build / test results (exact commands, verified vs static)

BASELINE BUILD ATTEMPT (before redesigning, as required):
- `echo $ANDROID_HOME` → empty. `ls ~/Android/Sdk` → no such directory.
  `ls /opt/android*` → no such directory. `ls gradlew` in the project →
  no such file (the wrapper directory contains only
  `gradle-wrapper.properties`; no `gradlew` script was ever shipped in V28).
- Result: **no build could be attempted on this machine — no Android SDK and
  no Gradle wrapper script.** This is an environment limitation, not a code
  result. **NO build or test success is claimed for V29.**
- Test setup: none exists (`app/src/` contains only `main/`). No tests were
  added and no test results are fabricated. The new pure logic in
  `V29Logic.kt` (`findOverlap`, `computeWeeklyReview`,
  `shouldShowOnboarding`) is written to be unit-testable without Android.

STATIC VERIFICATION (actually run):
- String-aware brace/bracket/paren scanner (skips string/char literals,
  comments, Kotlin raw strings) over all 33 `.kt` files: **0 problems**
  (re-run after every span edit).
- `diff` vs LifeQuestV28: changes limited to the files in §2. `Models.kt`
  IDENTICAL, `Engines.kt` IDENTICAL, `LifeQuestDb.kt` IDENTICAL (version 10,
  no new migration). `Brain.kt` diff is exactly 2 user-facing strings +
  1 doc comment — no scoring change.
- Greps: `setExpedited` = 0; `FastOutLinearEasing` (excluding the legal
  `FastOutLinearInEasing`) = 0; `initialValue` on `animateFloatAsState` = 0
  (the one hit is a comment stating the rule; `InfiniteTransition`
  `animateFloat` legally keeps `initialValue`); `@Ignore` = 0 in code (one
  pre-existing comment warning against it); `INTERNET` in the manifest = 0
  uses (one comment stating there is none); `verticalScroll` in StoreScreen
  = 0 (LazyColumn root intact); `versionCode 290` /
  `versionName "29.0.0-v29"` confirmed; new dependencies = core-splashscreen
  only.
- Feature survival greps: `repeatRule`, `seriesStreak`, `DailyActivityPrefs`,
  `Routines`, `Follow Tomorrow`, `recommendActivitiesForPlayer`,
  `conciergePicks`, `UniformGridTile`, `Aegis Shield Forge`,
  `AbilityRadarPolygon` all still present. Every route in the §2 map is
  registered in `MainActivity.kt`.
- No screenshots: none can be produced here (no device/emulator/SDK), and
  none are fabricated.

## 5. Remaining limitations / known bugs / manual on-device checks

1. **NOT COMPILED HERE.** The first on-device build is the real gate: watch
   for (a) the splash theme (`Theme.LifeQuest.Starting` /
   `Theme.SplashScreen` parent — needs core-splashscreen on the classpath),
   (b) `NavigationBarItem` + `popUpTo("home")` behaviour from Profile,
   (c) the new `mipmap-anydpi-v33` icon, (d) `SettingsScreen` DAO
   `deleteAll()` calls, (e) the Create overlap block's `remember(...)`
   keys. If any fails, it is a V29-only regression surface — V28 code paths
   it touches are otherwise unchanged.
2. **Onboarding gate timing**: the gate reads the DB once on first
   composition; if the DB read throws, the gate defaults to "do not show"
   (safe for updaters, but a genuinely new user with a failing DB read
   would skip onboarding — check on a fresh install).
3. **Notification permission is contextual at Create and via Profile's
   settings links, but NOT yet wired to the Home daily-activity toggles.**
   Toggling a daily activity on without the permission means its ping
   silently does not arrive; the Settings Notifications section explains
   the recovery route. Wire the toggle path in a follow-up if wanted.
4. **QuestDetail camera explanation is partial**: capture/retake/cancel
   states and the private-storage behaviour already exist in code, and the
   privacy text now covers them, but no new visible explainer block was
   added on the detail screen (a visible block was judged riskier than the
   gain without a device to check layout). A permission-denied path with a
   settings recovery route should be verified on device: currently a denied
   camera still surfaces as "Camera cancelled" messaging, which does not
   distinguish denial from cancellation.
5. **Evidence cleanup gap (documented, by design)**: the daily worker covers
   COMPLETED quests only (`completedAt` is unambiguous). DEAD quests are
   skipped because no single settlement timestamp exists for them; their
   photos remain deletable from the quest detail page and via the Settings
   "Delete settled evidence photos" control (which also covers COMPLETED
   only — DEAD-quest photos need the per-quest button). Full export/import
   remains backlog for the same privacy reason.
6. **Wipe + immediate relaunch**: after a wipe, the reward catalogue is kept
   (seed data), so the Store works at once; the player row is recreated by
   `LifeQuestApp` on the NEXT launch, and the onboarding gate then shows
   onboarding again. Within the same session after a wipe, Home observes a
   null player (existing null-safe paths) until relaunch.
7. **Font scaling / TalkBack / larger screens were reasoned about, not run**:
   no emulator exists here. On-device checks needed: 11sp captions inside
   fixed-height uniform tiles at the largest font scale; TalkBack order on
   the new bar, hero and Settings hub; the 720dp max-width on a tablet;
   Store open time (should be unchanged — LazyColumn structure untouched).
8. **Shimmer**: `holographicShimmer` is still used in exactly one place
   (`Components.kt` special card) — a single focal element, which the brief
   allows; it was not removed because that card's design depends on it.
9. **Profile keeps the bottom bar** (see §2) — a deliberate deviation from
   "child screens hide the bar", because Profile has no in-screen back
   action. If a back action is later added to Profile, the bar can be hidden
   there too.
10. **V25.1 / V26 / V27 build results are still unreported** from earlier
    versions; any latent compile issue in untouched V28 code would surface
    in the V29 build too and is not a V29 regression.
11. **Launcher PNGs**: not regenerated because the foreground vector is
    byte-identical to V24's; if the icon is ever re-tuned, the PNGs must be
    regenerated from the vector at that point.

## 6. No screenshots

No screenshots are included: no Android SDK, emulator, or device is available
in this environment, so none could be produced. None are fabricated.
