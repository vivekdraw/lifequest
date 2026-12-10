# LifeQuest V51 — Audit-comment fixes (verify-first)

Version: 51.0.0-v51, versionCode 510, DB v13 unchanged, no new
dependencies, no new routes/screens. Base: LifeQuestV50, verified
byte-identical to `LifeQuest-Android-V50-FIXED.zip` (303 entries) before
copying. LifeQuestV50 untouched after.

Method: every point in the user's pasted audit comment was checked
against the real tree first. A fix was built ONLY where the claim
verified true. Where the comment's premise was wrong, nothing was
changed and the evidence is recorded below. This is a retry: the
previous identical attempt was stopped before any work was done.

## Verify-true / verify-false table

### Slice A — Release hygiene (§2.2, §4.1, §4.2)

| Comment point | Verdict | Evidence |
|---|---|---|
| Duplicate launcher icon assets — delete the unused set | FALSE, no change, nothing deleted | The two "sets" are one chain, not alternatives. `mipmap-anydpi-v26/ic_launcher.xml:3-4` and `ic_launcher_round.xml:3-4` → `@drawable/ic_launcher_background` + `@drawable/ic_launcher_foreground`; `mipmap-anydpi-v33/ic_launcher.xml:7-9` → background + foreground + `@drawable/ic_launcher_monochrome`; `drawable/ic_launcher_foreground.xml:14` → `@drawable/ic_launcher_foreground_raster` (a `<bitmap>` wrapper); `drawable/ic_launcher_background.xml:8` → `@drawable/ic_launcher_background_raster`. `SettingsScreen.kt:643` also loads `ic_launcher_foreground_raster` directly via `painterResource` (the wrapper XML cannot be loaded that way — see `BUILD_FIX_V33_2.md`). No set is provably unused. |
| Manifest declares READ_MEDIA_IMAGES / READ_MEDIA_VIDEO / READ_EXTERNAL_STORAGE — remove them | FALSE, no change | `AndroidManifest.xml:4-7` declares exactly CAMERA, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED (+ `uses-feature camera, required="false"`). No media/storage permission present. Tree-wide gallery grep (`PickVisualMedia`, `takePersistableUriPermission`, `contentResolver`, `READ_MEDIA`, `ACTION_PICK`, `GetContent`) found zero gallery usage; the only `contentResolver` hit is reduced-motion detection in `V29Prefs.kt:67`. |
| R8/ProGuard keep rules missing for serialized classes | FALSE, no change | `proguard-rules.pro` already has `-keep class com.lifequest.app.core.database.** { *; }`. Grep for `@Keep`, `@Serializable`, `Gson`, `kotlinx.serialization`, `Json.encode/decode`, `ObjectMapper`, `Moshi` across `app/src/main`: zero hits. JSON in the tree is manual `org.json` parsing only (`RewardSeed.kt`, `StatusRefresh.kt`, `ChallengeMeta.kt`, `Reminders.kt`), which needs no keep rules. No `Class.forName` anywhere. WorkManager workers are referenced directly and covered by WorkManager's own consumer rules. |

Manifest permission list after the change (unchanged):
- `android.permission.CAMERA`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.RECEIVE_BOOT_COMPLETED`
- `uses-feature android.hardware.camera, required="false"`; no INTERNET permission.

Deleted launcher assets: none.

Follow-ups recorded, not changed: release already has
`isMinifyEnabled = true` (`app/build.gradle.kts:19`) but
`isShrinkResources` is not enabled anywhere — enabling it is a
decision, not a change made here. Legacy density PNGs
`mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` and
`ic_launcher_round.png` (10 files) look like dead weight with
`minSdk = 26` (the anydpi-v26 adaptive XMLs cover every supported
device), but they were outside the slice's owned files and were not
grep-verified as unused, so they were left for a later decision.

### Slice B — Quest creation guards (§3, Quest Creation rows)

| Comment point | Verdict | What changed |
|---|---|---|
| Blank / whitespace-only title must not save | TRUE (partial guard), fixed | The insert was already gated (`CreateQuestScreen.kt:682` — `if (title.isBlank()) { titleError = true } else if (!isSaving) scope.launch { … }`), so a blank title could never reach the insert. But the Save button stayed enabled on a blank title. Fix: `:742` `enabled = !title.isBlank() && !timePassed && !isSaving && !seriesIdError`. The `:682` check stays as a second line of defence. |
| Double-tap Save must not double-insert | TRUE (Forge had no guard; Create's guard did not survive rotation), fixed | Create: `isSaving` was plain `remember` (`:158`) while the whole form uses `rememberSaveable` — a rotation mid-save reset it and re-enabled Commit. Fix: `:158` now `rememberSaveable`. Reset paths (`:700` failure, `:731` success) untouched. Forge: `addRowAt`/`addAllRows` had no guard at all. Fix: one `isAdding` boolean, `rememberSaveable` (`ForgeScreen.kt:132`); early-return if `isAdding`, set before `scope.launch`, reset in `try/finally`; per-row Add `enabled = row.title.isNotBlank() && !isAdding` (`:476`); Add-all `enabled = !isAdding` (`:494`). `insertForgeRow` untouched. No debounce helper added. |
| Keyboard overlapping dialog/sheet | FALSE, no change | Both screens already have it: `CreateQuestScreen.kt:259` and `ForgeScreen.kt:237` — `verticalScroll(rememberScrollState()).imePadding()` on the root Column. |

Known edge (Slice B caveat, not papered over): both
rotation-surviving guards (`isSaving`, `isAdding`) restore as `true`
if the process itself is killed mid-save/mid-add, leaving the
button(s) disabled until the user leaves and re-enters the screen.
Narrow process-death-during-insert window; any auto-reset on
re-composition would defeat the rotation survival the fix requires.

Untouched: 60-minute edit window, lock rule, all formulas, every
insert field.

### Slice C — Photo system (§3, Photo System rows)

| Comment point | Verdict | Evidence |
|---|---|---|
| Gallery URI expires after restart — add `takePersistableUriPermission` or copy to `filesDir` | FALSE, no change | Tree-wide grep for `PickVisualMedia`, `GetContent`, `ACTION_PICK`, `takePersistableUriPermission`, `content://` across `app/src`: zero hits. No gallery path exists. Camera-only flow confirmed: CameraX `ImageCapture` writes to `filesDir/evidence` as `tmp_` files, renamed on "Use this photo" (`CameraScreen.kt:103`); result returns via `SavedStateHandle` as `"kind\|path"` (`QuestDetailScreen.kt:195-229`); UI copy states "No gallery photos" (`CreateQuestScreen.kt:659`), "never from the gallery" (`QuestDetailScreen.kt:533`). |
| High-res camera photo lag — downsample | FALSE, no change | `BitmapFactory` appears only inside the two sampled helpers; no unsampled decode remains. `CameraScreen.kt:103-113` `decodeSampled(path, maxPx)`, called at `:347` as `withContext(Dispatchers.IO) { decodeSampled(it, 1080) }`; `QuestDetailScreen.kt:98-109` same helper, called at `:710` inside `ProofPhoto`. Both sampled at 1080, off the composition thread (the V48 pattern). `decodeStream`, `ImageDecoder`, `AsyncImage`, `Coil`: zero hits. |
| Orphaned photo files on quest/photo delete | FALSE, no change | `EvidenceCleanupWorker` (`Reminders.kt:858-893`) deletes both paths + nulls them for COMPLETED quests with `completedAt` older than 30 days, skips DEAD by design. The single-quest delete (`QuestDetailScreen.kt:650`, `db.quests().delete(target)`) is gated to `UPCOMING && !isLocked()` (`:607`), and evidence paths can only become non-null on the transition to ACTIVE (start photo attached with `status = ACTIVE`, `:229`; end photo only on an active quest, `:244`; repeat spawns created with both paths null, `Engines.kt:326`). No quest reachable through this delete path can ever hold an evidence file, so the orphan cannot occur. The Settings wipe-all path (`SettingsScreen.kt:149`) also `deleteRecursively()`s the whole `evidence` dir. 30-day rule and DEAD rule untouched. |

### Slice D — Streak midnight boundary (§3, Quest Rollover row)

| Comment point | Verdict | Evidence |
|---|---|---|
| Day boundary must use `LocalDate`, not raw `24 * 60 * 60 * 1000L` ms math | TRUE in the streak code already; FALSE as a defect, no change | `LifeIntelligence.dayString` / `dayStringDaysAgo` (`LifeIntelligence.kt:69-75`) are LocalDate-based (`Instant…atZone(ZoneId.systemDefault()).toLocalDate()`). `completeQuest` uses them (`Engines.kt:143-144`); `streakAfterCompletion` (`:31-48`) is pure string comparison (same day unchanged / yesterday +1 / blank-or-older restart at 1); `StatusRefresh` reset uses them (`:79-80`, `:82` string comparison; V50 per-item try/catch intact). Full tree hit list classified: every `86_400_000L` hit is a (b) duration (recovery windows, rolling 7d/14d/30d ledger windows, voucher expiry, countdown display, cleanup cutoff), not a day boundary. No migration added; DB v13. |

Flagged genuine findings outside Slice D's owned files — NOT fixed,
routed to the parent for a decision (recorded here, not silently
dropped):
1. `LifeIntelligence.kt:599` — genuine day error, preview label only.
   `tomorrow = dayString(nowMs + 86_400_000L)` adds 24h elapsed, then
   takes the local date. On a spring-forward DST day it is wrong
   (e.g. now 23:30 Sat before the transition → +24h = 00:30 Mon, so
   the MOVE preview says "Monday" instead of "Sunday"). Correct form:
   local date `.plusDays(1)`. Low severity, and it can never fire in
   the user's timezone (Asia/Calcutta has no DST).
2. `HomeScreen.kt:1014` and `QuestDetailScreen.kt:444` — "Move to
   tomorrow" rollover, same mechanism (`scheduledStart + 86_400_000L`).
   The resulting date is wrong only in the same narrow case (start
   within ~1h before midnight the night before a spring-forward day);
   otherwise only the local time drifts ±1h on DST days. The fix form
   is `LocalDateTime.plusDays(1)` preserving local time, not the
   day-string comparison — left untouched for the same routing reason.
3. `CoachEngine.kt:569` — (a)-adjacent, not a boundary: `daySeed` is a
   UTC epoch-day index, so the daily coach pick flips at 05:30 IST,
   not local midnight. Fix would be seeding from `dayString(nowMs)`.
   Cosmetic; left untouched.

Streak rule, transition table, recovery windows, and all formulas
untouched.

### Slice E — Reward system (§3, Reward System rows)

| Comment point | Verdict | Evidence |
|---|---|---|
| Double-tap Redeem must not redeem twice | FALSE, no change | `PurchaseEngine.buyVoucher` (`PurchaseEngine.kt:37-61`) runs balance check → deduction → voucher grant → ledger row inside one `db.withTransaction { … }`, re-reading the player fresh inside (`:44`), validated by `StoreEconomy.validatePurchase` (`StoreEconomy.kt:238`, fails on `coins < currentPrice`). Room serializes concurrent transactions, so a second call re-reads the post-first balance and fails. Only two `buyVoucher` call sites exist (`StoreScreen.kt:820`, `QuestClearedScreen.kt:257`); no direct `purchases().insert` outside the engine. Both sites also already have UI in-flight guards (`StoreScreen.kt:199` `purchaseBusy`, `:812-815`; `QuestClearedScreen.kt:253-254` `clearedBusy`). Redeem path `markEnjoyed` (`:134-151`) re-reads the voucher in-transaction and refuses when `redeemedAt` is already set (`:142-144`); only call site `PurchasesScreen.kt:566`. |
| Negative-balance exploit via unchecking a completed quest | FALSE, no change | No un-complete action exists anywhere. Grep `undo\|uncheck\|reopen\|un-complete\|markIncomplete\|revert` (case-insensitive, tree-wide) returned only copy text ("cannot be undone", a mascot line) and Switch styling. All QuestStatus writes: `Engines.kt:189` writes INTO COMPLETED only (already-COMPLETED returns early, no re-award; DEAD refused); `Engines.kt:325` new recurring occurrence as UPCOMING; `StatusRefresh.kt:99-113` UPCOMING/ACTIVE → PENDING/DEAD, PENDING → DEAD; `QuestDetailScreen.kt:138` deadline transitions, `:229` quest start → ACTIVE; `LostScreen.kt:305` Aegis Shield PENDING → ACTIVE recovery, guarded. No write ever sources COMPLETED into another status. No undo feature built. |

### Slice F — Notifications (§3, Notifications row)

| Comment point | Verdict | Evidence |
|---|---|---|
| POST_NOTIFICATIONS runtime request on Android 13+ must be graceful | FALSE, no change | Already graceful. Request is contextual, once only, never at launch: `CreateQuestScreen.kt:162` (launcher), `:720-732` — after a successful first quest save, only if SDK ≥ 33, not granted, and `permissionAsked()` is false; the asked-flag is set before launching; denial never re-asks and never blocks quest creation (`:723-727`); the schedule call and the whole block are in `try/catch`. Settings (`SettingsScreen.kt:706-747`) re-asks only from an explicit tap, otherwise opens system notification settings; status text covers granted / declined-once / permanently-denied; test button checks the grant first. Profile (`ProfileScreen.kt:517-536`) same grant-first check. No request in onboarding or MainActivity. Denial cannot crash scheduling: `ReminderScheduler.schedule()` enqueues WorkManager work (no permission needed); `notify()` without the grant silently drops on API 33+ (documented Android behaviour); every schedule call site is in `try/catch`. |
| Exact alarms need `canScheduleExactAlarms` on API 34 | FALSE, no change | Tree-wide grep for `AlarmManager \| setExact \| setExactAndAllowWhileIdle \| canScheduleExactAlarms \| SCHEDULE_EXACT_ALARM \| USE_EXACT_ALARM \| setWindow \| setInexact` across all of `app/`: zero matches. No exact-alarm call site anywhere; all reminders are WorkManager-based (`Reminders.kt:62, 108, 125`). Manifest declares no exact-alarm permission either. |

## Deliberately NOT built

- PNG → WebP conversion (out of scope per the brief; mascot PNG md5s
  identical to V50 — see verification).
- `mascot_intro.mp4` playback / Skip / release changes (out of scope;
  existing pause/resume + Skip guard verified only, unchanged).
- Edge-to-edge / `WindowInsets` restyle (§4.3 — verify-only per the
  brief; recorded here as not restyled).
- §5 features: Firebase/Crashlytics, In-App Updates, In-App Review,
  Glance home-screen widget, backup/export, shareable milestone cards.
- An undo/un-complete feature (no such action exists; nothing to fix).
- `isShrinkResources` / `minifyEnabled` changes (release already has
  `isMinifyEnabled = true`; shrink is a follow-up decision).
- Legacy density `mipmap-*/ic_launcher*.png` deletion (flagged as a
  follow-up, not grep-verified as unused by the owning slice).
- The three Slice D DST findings above (flagged, routed for decision).

## Files changed (3 + note)

- `app/build.gradle.kts` — version only: 510 / 51.0.0-v51 (no new
  dependencies).
- `app/src/main/java/com/lifequest/app/feature/quest/CreateQuestScreen.kt`
  — 2 lines: `isSaving` `remember` → `rememberSaveable` (`:158`); Save
  `enabled` adds `!title.isBlank()` (`:742`).
- `app/src/main/java/com/lifequest/app/feature/forge/ForgeScreen.kt`
  — `isAdding` guard (`:132`, `rememberSaveable`), early-returns +
  `try/finally` reset in `addRowAt` (`:194-205`) and `addAllRows`
  (`:213-229`), Add `enabled` (`:476`), Add-all `enabled` (`:494`).
- `V51_UPDATES.md` (this note).

Files deleted: none. LifeQuestV50 still diffs 0 against its zip.

## Verification (coordinator, re-run after all slices)

- Scanner over whole tree: **101 files, 0 unbalanced**.
- Greps: versionCode 510 / versionName 51.0.0-v51; DB version 13;
  `getStateFlow` 0; wrong-package `rememberSaveable` import 0; no new
  local get()/set() accessors in changed files; hex set identical to
  V50 (17 values); mascot PNG md5 identical to V50 (home
  `bd8968ec5f09eddf70a131ead1d3b46e`, red
  `ad99508025ccae396bb55cd29feb8923`, yellow
  `eb4d3ae58f9caf5e88eab6adc370d9b0`); no new dependencies.
- Manifest permissions after the change: CAMERA, POST_NOTIFICATIONS,
  RECEIVE_BOOT_COMPLETED (unchanged).
- Diff vs V50-FIXED zip: exactly the 3 files above + note (4 entries).
  Nothing outside LifeQuestV51 edited.
- I read the Create/Forge diffs directly — the changes are exactly as
  the slice reported (2 lines in Create, the `isAdding` guard in Forge).

## Honest statement

**NOT compiled/tested here** (no Java/Android SDK on this VM) — do not
call it passing. Mac build (`./gradlew testDebugUnitTest` first) +
phone checks required.

## Proof spots (check order)

1. Create a quest with a spaces-only title — the Save button is
   disabled; nothing is created.
2. Tap Save twice fast on Create — exactly one quest is created.
3. Tap Add twice fast on a Forge row, and Add-all twice fast — each row
   is added once.
4. Rotate the phone mid-save on Create and mid-add on Forge — the
   button stays disabled until the insert finishes, then re-enables.
5. Open the keyboard on Create/Forge on a small screen — the Save/Add
   button is never hidden behind it.
6. Let a quest's recovery window close across midnight — it settles to
   PENDING/DEAD and appears on Lost & Recovery; the streak counts the
   day by the local date.
7. Tap Buy/Redeem twice fast in the Store with coins for exactly one —
   exactly one voucher is granted, balance never goes negative.
8. Notifications still fire (quest reminders, daily activities);
   denying the notification permission never blocks creating a quest.
9. Launcher icon unchanged on the phone.
10. Data survives — replace the folder, do NOT uninstall.
