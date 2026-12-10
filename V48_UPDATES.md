# LifeQuest V48 — Retry of the REFUSED findings ONLY (one retry)

- Version: **48.0.0-v48, versionCode 480** (version x 10 rule)
- Baseline: LifeQuestV47, verified byte-identical to
  `LifeQuest-Android-V47-FIXED.zip` (294 entries, `diff -r` = 0) before
  copying — including `BUILD_FIX_V47.md` and the corrected
  `androidx.compose.runtime.saveable.rememberSaveable` import at
  `HolographicMascot.kt:50`. LifeQuestV47 and older folders untouched.
  (`BUILD_FIX_V47.md` is kept in the V48 tree as V47 history.)
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build +
  phone checks required; do not call it passing.

## Retry authorisation

The user said "next" in a later turn after the V47-FIXED delivery. The
V47 note records that as permitting exactly ONE retry attempt of the
refused findings. This is that retry: scope is ONLY F-17, F-20, F-21,
F-22, F-23. If any slice of this attempt was refused, it was STOPPED —
not retried, reworded, or routed around — exactly as V47 was partial.

## Per-finding table

### FIXED in V48

- **F-17 HIGH — DEAD-quest guard.** `core/engine/Engines.kt:69–82`:
  inside the `db.withTransaction` in `completeQuest`, immediately after
  the existing COMPLETED duplicate check, `fresh.status ==
  QuestStatus.DEAD` now returns
  `CompletionResult.Failure(FailureKind.EXPIRED, "This quest is lost —
  its recovery window has closed, so it can no longer be completed.")`.
  New kind added at `Engines.kt:53`
  (`enum class FailureKind { DUPLICATE, MISSING, EXPIRED,
  STORAGE_ERROR }`); KDoc updated. No call-site change needed:
  `QuestDetailScreen.kt:192–201` (single call site) already checks the
  result before navigating — `Success` navigates to `cleared/{id}`,
  `Failure` resets `finishing = false` and shows `outcome.reason` in
  words. PENDING completion untouched (intended recovery path). The
  audit's sub-point about deciding explicitly for UPCOMING was NOT
  taken: the end-camera flow cannot reach an UPCOMING quest without
  start evidence, so refusing it would be a behaviour change outside
  this scope. This is the ONLY engine change in V48.
- **F-20 HIGH — rotation state.** Plain `remember` → `rememberSaveable`
  for user-entered state across 12 files (~143 converted sites;
  tree-wide `rememberSaveable` occurrences 15 → 174): Create
  (`CreateQuestScreen.kt`, 19 sites incl. title, minutes, pickHour/
  pickMinute, field, difficulty, repeat rule/days, steps, notes),
  Focus Room (`FocusRoomScreen.kt`, 8 sites incl. timerState,
  remainingMs, deadlineMs — KDoc corrected: it previously claimed
  rotation resetting the timer was intended), Onboarding
  (`OnboardingScreen.kt`, 14 sites incl. step + all 7 steps' fields),
  Forge (`ForgeScreen.kt`, 7), Goals (`GoalsScreen.kt`, 9), Reflection
  (`ReflectionScreen.kt`, 5), QuestBoard (`QuestBoardScreen.kt`, 7 incl.
  filter, quarterFilter, searchQuery), Store (`StoreScreen.kt`, 21 +
  3 id-backed entity accessors), Purchases (`PurchasesScreen.kt`, 14 +
  3 id-backed accessors), Profile (`ProfileScreen.kt`, 9 incl. name/
  ageBand/interests/hobbies), Settings (`SettingsScreen.kt`, 25),
  Check-in (`CheckInSheet.kt`, 5). Every import is the CORRECT
  `androidx.compose.runtime.saveable.rememberSaveable` (zero
  wrong-package imports tree-wide). Custom file-local savers:
  `RepeatDaysSaver`, `OnboardingFieldsSaver`/`GoalFieldsSaver`/
  `SettingsFieldsSaver`, `ForgeRowsSaver`, `LocalDateSaver`,
  `NullableLocalDateSaver`, `LongSetSaver`. Enums save directly
  (Serializable). `RewardEntity`/`PurchaseEntity` dialogs use id-backed
  accessors (only the id is saved; the entity is re-derived from the
  observed list). No ViewModels introduced. Create `steps` changed from
  `mutableStateListOf` to `var steps by rememberSaveable {
  mutableStateOf<List<String>> }` (call sites now use `steps = steps +
  …` / `filterIndexed`). Deliberately left as plain `remember`:
  in-flight busy guards (restoring `true` with the save coroutine
  cancelled by rotation would stick the UI disabled forever), DB/prefs-
  derived state re-read on rotation, animation/ticker/transient state,
  and Create `clockState` (no saveable API for the picker; the
  `showClock` flag survives and the picker re-initialises from the
  surviving pickHour/pickMinute). Pager/NavHost restoration:
  UNVERIFIED by reading — `rememberPagerState` (library saver) and
  `rememberNavController`/`NavHost` exist, but the NavHost is only
  composed once the seed gate leaves Loading, so rotation landing
  mid-gate-restore cannot be proved by reading; needs a device
  rotation/process-death test. No change made there.
- **F-21 MEDIUM/LOW — camera-result window.** `feature/questdetail/
  QuestDetailScreen.kt:176–266`: the removed result is now stashed in
  `rememberSaveable` (`pendingCameraResult`) and drained on re-entry
  (the audit's second option). `remove()` still happens synchronously,
  before the first suspension — the FIXED-18/19 invariant is preserved
  literally. A `processingCameraResult` flag (plain `remember`, so a
  drained retry is never blocked by a stale `true`) dedups the two
  triggers (`LaunchedEffect(questId)` + ON_RESUME observer). The stash
  is cleared on every terminal outcome, so a finished result is never
  replayed. The stale-`finishing` early return in the end branch was
  replaced by overwriting `finishing = true` (re-running is safe —
  engine completion is idempotent). Invariants preserved: direct
  `savedStateHandle.get()` on resume, remove before any suspension,
  fresh `getById` row, `CompletionResult` checked before navigating.
  Completion flow and navigation behaviour unchanged.
- **F-23 MEDIUM/LOW — bitmap decode.** `feature/camera/CameraScreen.kt:
  ~336–348`: the review bitmap moved off the composition thread
  (`LaunchedEffect(reviewPath)` + `withContext(Dispatchers.IO)` +
  `decodeSampled(it, 1080)`); a brief "Loading preview…" state appears
  with "Use this photo" disabled until decoded; failed decode still
  shows the existing retake message. `feature/questdetail/
  QuestDetailScreen.kt:93–108, ~710`: new private `decodeSampled(path,
  maxPx)` (bounds pass + power-of-two `inSampleSize`, mirroring
  `CameraScreen.decodeSampled`) and `ProofPhoto` now uses
  `decodeSampled(path, 1080)` instead of bare
  `BitmapFactory.decodeFile(path)` — still decoded off-thread via the
  existing `LaunchedEffect` + `Dispatchers.IO` (V33), now sampled to
  the displayed size. No unsampled `decodeFile` remains outside the two
  `decodeSampled` helpers. No new libraries, no Coil/Glide.

### STILL OPEN — refused (this retry)

- **F-22 LOW — `ChallengeCatalog.load()` file I/O + JSON still on Main**
  (`core/engine/StatusRefresh.kt:119`). The F-22 slice was refused by
  a safety policy before doing any work — the 4th refusal of this
  scope overall (V41 twice, V47 slices B/C, V48 F-22). STOPPED, not
  retried, reworded, or routed around. Zero edits: `StatusRefresh.kt`
  is byte-identical to V47. QA row 134 is marked EXPECTED TO FAIL.

### CORRECTION — which slice was refused (coordinator error, owned here)

During the run, the coordinator twice misidentified the refused slice
in interim messages — first as F-21/F-23, then as F-20 — based on
spawn-order assumptions and a tree check taken while the F-20 slice
was still running. Both were wrong. The tree is the ground truth and
it proves the refused slice was F-22: F-20's 12 files carry the
conversions, F-21/F-23's two files carry the stash and sampled
decodes, and `StatusRefresh.kt` is untouched. The interim messages
were corrected in the final report; this note states the verified
outcome only.

### Already resolved (unchanged in V48)

- V47 fixes: F-01, F-03, F-07-successor, F-11, F-12, F-26, F-18
  rollover guard, F-09 video. Moot: F-02, F-07 original, F-18 "Add
  it" half (deleted in V44). Resolved earlier: F-06 tnum, F-13/F-14
  (V42).

### OUT OF SCOPE (by design, unchanged)

F-04 streak (needs a product decision — do not invent the rule), F-24
React enqueue (needs a product decision — do not enqueue), F-25, F-05,
F-08, F-10, F-15/F-16 dead-code deletion, any Matiks/token/motion/
font/dock-geometry change, any engine change beyond the F-17 guard,
streak/React/Forge-auto work, shared-element, hidden-worth and
camera-only completion rules.

## Launch docs

- **KNOWN_ISSUES.md** — title updated to V48 with a V48 status
  preamble (V47 §§H–J kept verbatim as history). §A items 2 and 5
  gained V48 sub-bullets (migration still blocked; version-code
  history now 310/320/330/350/360/370/380/400/470 + 480). Appended
  §K closed in V48 (F-17/F-20/F-21/F-23, source-closed, device check
  pending) and §L still open in V48 (F-22 only, refusal noted;
  out-of-scope carried; Pager/NavHost UNVERIFIED; carried-forward
  flags).
- **MANUAL_QA_MATRIX.md** — V48 appendix, rows 127–136, all PENDING,
  none marked passed. Rows 1–126 untouched. Row 134 (ChallengeCatalog
  load) EXPECTED TO FAIL; row 135 (Pager/NavHost rotation + process
  death) UNVERIFIED. Row 136 (data survives V47→V48 populated update)
  added as the documented fallback evidence for the still-blocked
  migration test.
- **RELEASE_CHECKLIST.md** — new V48 entry (V48.1–V48.8) above the V47
  entry.
- **PRIVACY_POLICY_DRAFT / PLAY_STORE_LISTING_DRAFT /
  DATA_SAFETY_ANSWER_SHEET** — verified unchanged, left untouched (no
  new permission/dependency in V48, so no statement became wrong).
  Flag carried forward: the drafts still say "DB v11" while the tree
  is DB v13 (label-only staleness).

## Still blocked / owner actions

- Migration test STILL BLOCKED — no `app/schemas/`; schema JSONs are
  generated at compile time on the Mac. Never hand-write schema JSONs.
- Play Console version-code history (310/320/330/350/360/370/380/400/
  470 + now 480): owner action. Privacy-policy hosting and the Health
  apps declaration: owner actions.

## Files changed (19 vs V47-FIXED zip)

`app/build.gradle.kts` (480 / 48.0.0-v48),
`app/src/main/java/com/lifequest/app/core/engine/Engines.kt` (F-17),
`app/src/main/java/com/lifequest/app/feature/quest/CreateQuestScreen.kt`,
`feature/focus/FocusRoomScreen.kt`,
`feature/onboarding/OnboardingScreen.kt`,
`feature/forge/ForgeScreen.kt`, `feature/goals/GoalsScreen.kt`,
`feature/reflection/ReflectionScreen.kt`,
`feature/questboard/QuestBoardScreen.kt`,
`feature/store/StoreScreen.kt`, `feature/store/PurchasesScreen.kt`,
`feature/profile/ProfileScreen.kt`,
`feature/profile/SettingsScreen.kt`,
`feature/lifeintelligence/CheckInSheet.kt` (F-20, 12 files),
`feature/questdetail/QuestDetailScreen.kt` (F-21 + F-23),
`feature/camera/CameraScreen.kt` (F-23),
`release/KNOWN_ISSUES.md`, `release/MANUAL_QA_MATRIX.md`,
`release/RELEASE_CHECKLIST.md`, plus this note (`V48_UPDATES.md`,
added). No other files differ from the V47-FIXED zip. LifeQuestV47
still diffs 0 against its zip; nothing outside LifeQuestV48 was edited.

## Verification (coordinator, independent, after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the
  whole LifeQuestV48 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 480`, `versionName = "48.0.0-v48"` in
  `app/build.gradle.kts`; DB `version = 13`.
- `QuestStatus.DEAD` in `Engines.kt`: 1 occurrence (the new guard,
  line 77); `FailureKind.EXPIRED` at lines 53 (enum) and 79 (guard).
- `rememberSaveable` occurrences tree-wide: 15 → 174, across 16 files
  (12 F-20 files + MainActivity + HolographicMascot + QuestDetailScreen
  F-21 site + ProfileScreen pre-existing). Zero wrong-package `import
  androidx.compose.runtime.rememberSaveable`. Zero `ViewModel`
  references in the converted screens.
- `getStateFlow`: 0 tree-wide. `pendingCameraResult` stash present in
  `QuestDetailScreen.kt:188`. `decodeSampled` present in both
  `CameraScreen.kt:103` and `QuestDetailScreen.kt:98`; no unsampled
  `decodeFile` remains outside the two helpers.
- `StatusRefresh.kt` byte-identical to V47 (refused F-22 slice, zero
  edits); `ChallengeCatalog.load(ctx)` still at line 119.
- Hex set identical to V47 (19 values, none new/removed). Mascot PNG
  md5 identical to V47: home `bd8968ec5f09eddf70a131ead1d3b46e`, red
  `ad99508025ccae396bb55cd29feb8923`, yellow
  `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- `diff -r` vs the V47-FIXED zip: exactly the 19 files listed above.
  LifeQuestV47 still diffs 0 against its zip.
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First
  Mac step: `./gradlew testDebugUnitTest`, then install and check the
  proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Rotate Create mid-typing — every field stays (title, minutes,
   field, difficulty, repeat, notes).
2. Rotate Focus Room — the timer keeps counting from where it was.
3. Rotate QuestBoard with a filter set — the filter stays.
4. Rotate Store/Purchases with a dialog open — the dialog state stays.
5. Complete a DEAD quest — refused, nothing awarded, reason shown in
   words, no navigation to Cleared.
6. Rotate during end-photo submit — the photo is kept and submits
   (no lost photo, no double submit).
7. Camera review loads without jank; evidence photos display sampled.
8. EXPECTED TO FAIL (open finding — check to confirm it still fails,
   do not expect a fix): ChallengeCatalog load still runs on Main
   (F-22 open — no user-visible symptom expected; observable only in
   profiling).
9. Data survives: replace the folder and rebuild — do NOT uninstall.
   Quests, coins, XP, purchases, and settings from V47 must still be
   there (DB v13, no migration).
