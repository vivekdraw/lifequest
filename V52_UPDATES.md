# V52 — Lost page defence in depth + Challenges restored + Add Steps fixed

52.0.0-v52, versionCode 520, DB v13 unchanged. Base: V51 (verified
byte-identical to `LifeQuest-Android-V51.zip`, 304 entries). No new
dependencies, no INTERNET permission, no new routes/screens (the
`challenges` route already exists), no engine/formula/price/unlock
changes. Hidden-worth and camera-only completion rules unchanged.

## Why this version exists — the parent's advanced analysis, in brief

The user reported two things on V51: (1) Quest History mentions Lost &
Recovery, but tapping it shows only the Refresh tile even with a recovery
quest, and the challenge part is missing; (2) the "+ Add step" tile on
Create Quest cannot be clicked.

The parent read the V51 tree end to end before this build and ruled out,
with file:line evidence:

- The `lost` route maps to `LostScreen` (`MainActivity.kt:610`); the
  QuestBoard card navigates to it (`QuestBoardScreen.kt:319`); the DAO
  query `SELECT * FROM QuestEntity WHERE status=:s` is correct; the entry
  refresh settles overdue quests (on app start `MainActivity:295`, on
  entry `LostScreen:160`, on Refresh `:168`) and assigns a challenge on
  DEAD.
- The V50 `staggeredEntrance` removal is complete (only the guard comment
  at `LostScreen:328` remains); the vignette is an edge-only radial
  gradient with a transparent centre; the shake ends at 0;
  `rememberReducedMotion` is a stable remember.
- The V50 `staggeredEntrance` theory is PROVEN insufficient: even in V49
  the body appears within ~1s (delay ≤700ms + 300ms tween; reduced-motion
  → visible immediately). The persistent blank page cannot be explained
  by that mechanism in any version.
- Remaining possible causes: a stale build on the phone (the V50-FIXED /
  V51 install was never confirmed) or a silent refresh failure (all
  exceptions swallowed).
- Add Steps: the `+ Add step` button's `onClick` silently does nothing
  when the field is empty (`if (newStep.isNotBlank())`). The field (a
  standard enabled `LQTextField`) and the button (a standard clickable
  `TactileButton`) both work — the tap is swallowed by the blank guard,
  so it reads as dead.

This version therefore fixes by defence in depth + observability, not by
re-litigating the entrance theory.

## Slice 1 — Lost page: body impossible to hide, failures visible
`feature/lost/LostScreen.kt` only.

- Shake removed: the `lostShake` Animatable + its `LaunchedEffect`
  keyframes + the `.graphicsLayer { translationX = lostShake.value }` on
  the scrolled Column are deleted. The body is now plain static layout.
  (`graphicsLayer` import kept: still used by the comeback button's
  `comebackPulse` scale.)
- Vignette removed: the `vignetteAlpha` computation (including its
  `rememberInfiniteTransition`/`animateFloat` branch) and the end-of-Box
  `Canvas` with the radial gradient are deleted. `defeatColor` kept —
  the defeat header and `CrackingShield` still use it.
- Refresh failures now VISIBLE: the entry refresh and `refreshNow()`
  used to swallow ALL exceptions. New transient state, plain `remember`
  (not data): `refreshError: String?` and `lastRefreshMs: Long?`
  (`:156-157`). On success both set `lastRefreshMs` + clear
  `refreshError`; on failure `refreshError` is set. Rendered directly
  under the subtitle + Refresh row (`:335-349`): failure →
  "Couldn't refresh — showing saved data." in `PenaltyRed`; no refresh
  yet → "Showing saved data." (quiet); success <60s ago → "Updated just
  now"; older → "Updated HH:MM" via the file's existing `fmtTime()`.
  Never crashes, never blocks the page on a refresh failure.
- Permanent counts line (`:353`), directly under the status line, above
  `CoachThought`, from the same flows the sections use:
  `"${pending.size} in recovery · ${dead.size} lost ·
  ${openChallenges.size} challenges owed"` — one line, ellipsis. The
  page's view of the data is now always visible, so a future screenshot
  shows whether the data or the rendering is at fault.
- Guard comment updated (`:305-317`): the V50 `staggeredEntrance`
  comment now also names the shake/vignette removal and why — they were
  the last things that could move or veil the body. No entrance animation
  was re-added.
- Everything else byte-identical in behaviour: `CoachThought`, defeat
  header (still gated on `showDefeatHeader`), Recover-now section +
  empty state, Lost-quests history + empty state, Recovery tools (shield
  + challenges cards), the 30s ticker, the heatmap + "XP lost in total"
  tail. `StatusRefresh` logic, the DAO, and refresh call sites outside
  this file untouched.

## Slice 2 — "Your Challenges" restored on Quest History
`feature/questboard/QuestBoardScreen.kt` only.

- New `LazyColumn` item directly after the Lost & Recovery card item and
  before the Goals section (`:375-427`), in the same header +
  compact-row pattern the Goals section uses.
- Header row: `LQSectionHeader("Your Challenges")` + `TextButton`
  "View all →" navigating to the existing `challenges` route (`:385`).
- Content: open challenges only (`status == "OPEN"`), from
  `db.challenges().observeAll()` loaded the same way the page already
  loads `quests`/`goals` (`:187-191`) — no second loading path, no new
  DAO method. Each row is a compact `LQFilledCard` (NEUTRAL): title (1
  line, ellipsis) + "Worth N coins back" caption + compact "Done"
  action.
- Done mirrors `LostScreen`'s `completeLostChallenge` exactly:
  per-id busy guard, `StatusRefresh.completeChallenge(db, c)`, success →
  "Challenge done — +N coins back." (green), failure → the reason (red),
  rendered as a line under the header (`:388`). The completed challenge
  leaves the list automatically when the flow re-emits.
- Empty state: one quiet line reusing `LostScreen`'s wording verbatim:
  "No challenges owed. Every quest you save keeps the backlog down."
- Deviation: Done is a `TextButton`, not `LostScreen`'s filled green
  button — the page's compact style (the neighbouring Goals header uses
  a `TextButton` for its action); behaviour is identical.
- Untouched: Lost & Recovery card, Goals section, search, quest list,
  `ChallengeEntity`, the catalog, assign/complete rules; no new route.

## Slice 3 — Add Steps, systematic fix
`feature/quest/CreateQuestScreen.kt` + `core/ui/Components.kt`
(`LQTextField` parameter only).

- Root cause: the button's `onClick` silently did nothing on an empty
  field, so the tap read as dead.
- Honest enabled state: the "+ Add step" `LQSecondaryButton` now passes
  `enabled = newStep.isNotBlank()` (`:619`) — greyed out (existing
  `TactileButton` disabled rendering: `SurfaceOverlay` face +
  `TextDisabled` text) when empty, active with text. The `onClick`
  guard stays as second defence.
- One shared action: new local `fun addStep()` (`:153`) — blank guard
  inside, appends the trimmed step, clears the field. Used by BOTH the
  button `onClick` (`:620`) and the field's keyboard Done action
  (`:615`). No duplicated logic.
- Keyboard Done: `LQTextField` had no keyboard-action parameter, so an
  optional `onDone: (() -> Unit)? = null` was added (`Components.kt:1918`),
  wired to the inner `TextField` (`:1929-1930`) with `KeyboardOptions`
  + `KeyboardActions`. `imeAction` is `Done` only when `onDone` is
  non-null, else `Default` — so the other 30 `LQTextField` call sites
  (all passing no `onDone`) keep byte-identical behaviour.
- Verified: step rows render directly under the input Row (`:623-633`)
  with a remove × per row; field clears on add; `steps`/`newStep` stay
  `rememberSaveable` (rotation-safe); `Subtasks.serialize` wiring
  (`:709`), Commit Quest button, `isSaving` guard, and all other fields
  untouched. No auto-scroll added (out of scope).

## Deliberately NOT changed

- F-22 (`ChallengeCatalog.load()` on Main, `StatusRefresh.kt:119`) —
  still open, LOW, refused 4 times.
- Any engine/formula/price/unlock/DB change; palette, theme,
  motion-timing, dock geometry, HUD, quarter, or store-layout change;
  the mascot stage; shared-element; hidden-worth and camera-only rules.
- The 3 DST findings from V51 (still follow-ups, not this version).
- No new feature of any kind.

## Verification (coordinator, re-run after all slices)

- Scanner over whole tree: **101 files, 0 unbalanced**.
- Greps: versionCode 520 / versionName 52.0.0-v52; DB version 13;
  `getStateFlow` 0; wrong-package `rememberSaveable` import 0; no new
  local get()/set() accessors in changed files (the only hits are
  `center = Offset(...)` named arguments in draw calls); no new hex
  values (hex sets V51 vs V52 identical); mascot PNG md5 identical to
  V51 (home `bd8968ec5f09eddf70a131ead1d3b46e`, red
  `ad99508025ccae396bb55cd29feb8923`, yellow
  `eb4d3ae58f9caf5e88eab6adc370d9b0`).
- LostScreen: `staggeredEntrance` 1 occurrence (guard comment only),
  `lostShake` 0, `vignette` 1 occurrence (guard comment only); the only
  remaining `Canvas` is `CrackingShield` (separate composable);
  `refreshError`/`lastRefreshMs` present (`:156-157`); counts line
  present (`:353`); `nowMs` (`:153`) and `fmtTime` (`:755`) in scope at
  their use sites; removed imports (`Animatable`, `keyframes`,
  `LocalDensity`, `Brush`, `Offset`) have 0 remaining uses.
- QuestBoard: "Your Challenges" header (`:384`) +
  `navigate("challenges")` (`:385`); `completeChallenge` handler with
  busy guard + Success/Failure handling (`:240-256`); imports present.
- Create: single `fun addStep()` (`:153`) used by button (`:620`) and
  Done (`:615`); `enabled = newStep.isNotBlank()` (`:619`); `onDone`
  parameter in `Components.kt:1918` with conditional `Done` action.
- Diff vs V51 zip: exactly 5 files + this note —
  `app/build.gradle.kts`, `core/ui/Components.kt`,
  `feature/lost/LostScreen.kt`, `feature/quest/CreateQuestScreen.kt`,
  `feature/questboard/QuestBoardScreen.kt`. LifeQuestV51 still diffs 0
  against its zip; nothing outside LifeQuestV52 edited.

## Honest statement

**NOT compiled/tested here** (no Java/Android SDK on this VM) — do not
call it passing. Mac build (`./gradlew testDebugUnitTest` first) +
phone checks required.

## Proof spots, in check order

**FIRST — confirm the installed version is 52.** The version shows in
Settings (or the app-info screen on the phone). If the Lost page still
shows only Refresh on an OLDER installed version, that is a stale
install, not this build — the spots below assume V52 is installed.
Replace the folder and rebuild; do NOT uninstall, so data survives.

1. Open Lost & Recovery from Quest History: headline + counts line
   ("N in recovery · N lost · N challenges owed") + status line
   ("Updated just now") + CoachThought + Recover-now + Lost history +
   Recovery tools all show immediately, with the recovery quest listed
   and its Recover button working. If the counts line says "1 in
   recovery" but no row shows, screenshot the whole page — the counts
   line proves the data arrived.
2. Tap Refresh: the status line updates to "Updated just now". (If the
   refresh ever fails, a red "Couldn't refresh — showing saved data."
   line appears instead of a silent blank.)
3. Quest History: the "Your Challenges" section sits right after the
   Lost & Recovery card; tapping a challenge's Done completes it, pays
   the coins back, and the row leaves the list; "View all →" opens the
   challenges page.
4. Create Quest: with the step field empty, "+ Add step" is greyed out;
   type a step and it becomes active; tapping it (or Done on the
   keyboard) adds the step row below with a remove ×; the field clears;
   rotate the phone and typed steps stay.
5. Data survives: replace folder, do NOT uninstall.
