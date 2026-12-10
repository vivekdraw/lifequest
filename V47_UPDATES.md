# LifeQuest V47 — Phase 5 ONLY: Solid and Safe bug fixes + Launch Ready

- Version: **47.0.0-v47, versionCode 470** (version x 10 rule)
- Baseline: LifeQuestV46, verified byte-identical to `LifeQuest-Android-V46.zip` (292 entries, `diff -r` = 0) before copying. LifeQuestV46 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- Decision (2026-10-31 13:53 IST, user tapped "Bug fixes too"): fresh explicit go-ahead reviving the audit bug-fix scope for Phase 5. This overrides the 2026-10-30 "leave it" abandonment for THIS attempt only.
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build + phone checks required; do not call it passing.

## What happened to the refused slices (read first)

Two of the five work slices were **refused by a safety policy before doing any work** (the same scope was refused twice as V41 on 2026-10-30). Per the brief, the refused slices were STOPPED, not retried, reworded, or routed around — through no other helper, method, or wording. The coordinator verified the tree: the refused slices left **zero edits** (diff vs the V46 zip contains none of their files). The findings they covered are listed below as STILL OPEN, and the QA rows for them are marked EXPECTED TO FAIL. If the user asks again in a later turn, one retry attempt is permitted; it is not attempted here.

- **Refused Slice B** — rotation state (F-20), camera-result window (F-21), QuestDetail evidence decode (F-23b).
- **Refused Slice C** — DEAD-quest guard (F-17), ChallengeCatalog.load() on Main (F-22), camera review bitmap (F-23a).

## Per-finding table

### FIXED in V47

| Finding | Fix | File:line |
|---|---|---|
| F-01 HIGH — Cleared screen had no vertical scroll; buttons unreachable on short/landscape/2.0x-font devices | Added `.verticalScroll(rememberScrollState())` to the content Column; staged celebration + stored-values breakdown untouched | `feature/cleared/QuestClearedScreen.kt:331` |
| F-03 HIGH — CompactQuestRow fixed 84dp clipped its badge line at 1.3x | Fixed height → `.heightIn(min = 84.dp)`; still 84dp at default scale | `feature/home/HomeScreen.kt:927` |
| F-07 successor MEDIUM — the 5-chip strip (successor of the deleted segment bar) had fixed `height(44.dp)` while the active chip holds two lines (~59dp at 2.0x) | `.heightIn(min = 44.dp)` + label ellipsis; still 44dp at default scale | `feature/home/ChronoQuarterBanner.kt:255` |
| F-11 LOW — anatomy node labels overflowed 58dp boxes; leftmost node clipped ~1dp at 320dp | Label box 58dp → 76dp (offset −29dp → −38dp, stays centred), 11sp → 10sp + ellipsis. Widest label "Creativity · L10" ≈ 69dp vs 76dp box (~7dp slack). Node positions/sizes UNTOUCHED (left y 0.18/0.34/0.50/0.66/0.82, right y 0.18/0.3933/0.6067/0.82, ellipse rx 0.41, circles 46dp + 54dp halo) | `core/ui/Components.kt` (anatomy label Column) |
| F-12 MEDIUM — dock labels/badges overflowed at large font scales | Labels 10sp → 9sp + maxLines 1 + ellipsis; badges `.size(16.dp)` → `.sizeIn(minWidth = 16.dp, minHeight = 16.dp).padding(horizontal = 4.dp)` (still 16dp at default scale, grows for "99+" at 2.0x). Dock geometry FROZEN: 116dp height, slot weights 1/1/1.4/1/1, 68dp centre circle — none touched | `core/ui/Components.kt` (DockTabItem) |
| F-26 LOW — quarter counting: Home reckoning undercounted Delta at the 06:00 rollover | Required `completedAt`'s local date == rollover day, which dropped the previous evening's completions (Delta spans 22:00 yesterday–06:00 today). Replaced with a window interval using existing helpers. Banner counting was already window-membership-aware — no change there. Counting only; verdict wording untouched; "wasted" appears nowhere | `feature/home/HomeScreen.kt:272–284` |
| F-18 MEDIUM — rollover pill could double-shift on double-tap | `rolloverBusy` in-flight guard: pill `clickable(enabled = !rolloverBusy)` + early return + `try/finally` reset, so a failure can't leave it stuck disabled | `feature/home/HomeScreen.kt:875,958–971` |
| F-09 MEDIUM — intro video R1 gap | (a) Pause/resume on lifecycle: player handle hoisted (`playerRef`), `DisposableEffect` + `LifecycleEventObserver` (same idiom/imports already used in QuestDetail/CameraScreen; `lifecycle-runtime-compose:2.8.4` already a dependency). ON_PAUSE pauses only if playing and saves position; ON_RESUME restarts only if it was playing and not finished. `onPrepared` never starts audio while backgrounded. Safety proof: pause/resume touches no finish path — `finishOnce`, 12s timeout, completion/error listeners, MainActivity `introDone` all untouched. (b) Skip bypass fixed: stage owns an exactly-once `finishStageOnce` guard; Skip, tap-anywhere, completion, error, timeout all funnel through it. (c) Rotation restart fixed: `savedPositionMs` + `startedAtMs` are `rememberSaveable`; rebuilt player seeks to saved position; 12s timeout measured from first composition. ON_PAUSE saves position before `onSaveInstanceState` (surface destroyed later is too late). No ViewModel. Crossfade deliberately NOT added — the video→app switch is a hard `if/else` in MainActivity.kt (outside the video file), so a fade inside the stage would not crossfade into the app. Player, asset, duration, TextureView + framework MediaPlayer + `prepareAsync()` unchanged | `core/ui/HolographicMascot.kt:592–593, 599, 601–637, 638–642, 690–706, 778–786, 813` |

### MOOT (already gone before V47 — not fixed by V47)

- **F-02** — the 180dp capsule + 52sp % ring were deleted in V44. Current % display is the HUD pill (`HomeScreen.kt:341,406`): `weight(1f)` width, `maxLines = 1` + ellipsis, in a 56dp row; at 2.0x the line is ~40dp + 12dp padding = 52dp < 56dp, so it fits.
- **F-07 original segment bar** — the V40 64dp segment bar was deleted in V44 (only comments remain). Its successor chip strip was fixed instead (see F-07 above).
- **F-18 "Add it" half** — the Suggestion "Add it" flow was deleted from Home in V44; nothing re-added.

### RESOLVED EARLIER (not by V47)

- **F-06 tabular figures** — `tnum` verified present at all 4 sites in V47 (CountUpText `Celebrations.kt:193`, AnimatedOdometerText `Components.kt:2403`, quarter countdown `ChronoQuarterBanner.kt:443`, Focus timer `FocusRoomScreen.kt:371`). No site regressed.
- **F-13** habitat-dots gating — resolved in V42. **F-14** FocusBattleRing pulse gating — resolved in V42.

### STILL OPEN — refused slices (NOT fixed in V47)

- **F-17 HIGH** — `completeQuest` still has no status guard: `Engines.kt` still rejects only COMPLETED/missing. A DEAD quest can still be completed and paid. (Slice C refused.)
- **F-20 HIGH** — `rememberSaveable` at only 15 sites (MainActivity 3, ProfileScreen 7, HolographicMascot 5 — the last 5 are Slice D video-intro state, NOT F-20 conversions). Create (all fields + mid-save), Onboarding (7 steps), Focus Room timer, QuestBoard filters, Store/Purchases dialogs, Goals/Forge/Reflection drafts, Profile/Settings edits, Check-in drafts are still plain `remember` and still lost on rotation. (Slice B refused.)
- **F-21 MEDIUM/LOW** — camera-result cancellation window still exists (remove before file check + DB write). (Slice B refused.)
- **F-22 LOW** — `ChallengeCatalog.load()` file I/O + JSON still on Main. (Slice C refused.)
- **F-23 MEDIUM/LOW** — camera review bitmap still decoded on the composition thread; QuestDetail evidence decode still unsampled. (Slices B/C refused.)

### OUT OF SCOPE (still open by design)

- **F-04** streak maintenance — needs a product decision (nothing increments `streakDays`; no rule invented). **F-24** React worker enqueue — needs a product decision (worker audited, not enqueued). **F-25** recurring-spawn dedup atomicity. **F-05** edge-to-edge/WindowInsets visual change. **F-08** loader/bucket move (not a defect). **F-10** launcher icon safe-zone art. **F-15/F-16** dead code — TouchTilt.kt, ConfettiBurst, HoloCelebrationBurst deliberately left in place.

## Launch-readiness docs (`release/`)

- **KNOWN_ISSUES.md** — title updated to V47 with a V47 status preamble; §A items 2 (migration) and 5 (version-code history) updated; new §§H–J appended: §H closed in V47 (the FIXED list above, source-closed, device check pending), §I moot, §J still open (the refused + out-of-scope lists). V33 body retained as history, nothing deleted.
- **MANUAL_QA_MATRIX.md** — V47 appendix added (rows 117–126), all PENDING, none marked passed. Rows 1–88 and V33 rows 89–116 untouched. The F-20/F-17/F-21 rows are marked EXPECTED TO FAIL (those findings are open). PENDING count 89 → 100.
- **RELEASE_CHECKLIST.md** — new V47 entry (V47.1–V47.8) at the top; V33 sections untouched.
- **PRIVACY_POLICY_DRAFT.md, PLAY_STORE_LISTING_DRAFT.md, DATA_SAFETY_ANSWER_SHEET.md — VERIFIED, UNTOUCHED.** Checked against the V47 tree: `AndroidManifest.xml` declares NO INTERNET permission (only the comment stating none); exactly the same 3 permissions (CAMERA, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED); `app/build.gradle.kts` dependencies identical to the V33 sheet (Compose BOM 2024.09.00, Room 2.6.1, CameraX 1.3.4, WorkManager 2.9.0 — no analytics/ads/network SDK); V43–V47 added only theme default, Today/Store/QuestBoard/Progress layout, motion timing, bug fixes, and video lifecycle — no new data collection, permission, account, or network use. Every statement still matches.
- **Flag (not fixed, recorded as follow-up in RELEASE_CHECKLIST V47.8):** the three drafts still say "schema is at version 11" / "DB v11" while the tree is DB v13 (migrations 11→12 and 12→13 predate V43). The substantive claims were verified still true (e.g. `QuestEntity` has no `deadAt`/`settledAt`, so DEAD photos are still not auto-deleted). The drafts are V33-dated documents throughout, so only the version label is stale — left for a deliberate refresh, not edited unilaterally.

## Still blocked / owner actions

- **Migration test: STILL BLOCKED** — `app/schemas/` does not exist in the V47 tree; schema JSONs are generated at compile time on the Mac. Do NOT hand-write schema JSONs.
- **Play Console version-code history** — owner action; now 310/320/330/350/360/370/380/400 + 470.
- **Privacy-policy hosting** and **Health declaration determination** — owner actions, unchanged.

## Files changed (9 vs V46 zip)

`app/build.gradle.kts` (470 / 47.0.0-v47), `app/src/main/java/com/lifequest/app/core/ui/Components.kt`, `app/src/main/java/com/lifequest/app/core/ui/HolographicMascot.kt`, `app/src/main/java/com/lifequest/app/feature/cleared/QuestClearedScreen.kt`, `app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt`, `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt`, `release/KNOWN_ISSUES.md`, `release/MANUAL_QA_MATRIX.md`, `release/RELEASE_CHECKLIST.md`, plus this note (`V47_UPDATES.md`, added). No other files differ from the V46 zip. LifeQuestV46 still diffs 0 against its zip; nothing outside LifeQuestV47 was edited.

## Verification (coordinator, independent)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the whole LifeQuestV47 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 470`, `versionName = "47.0.0-v47"` in `app/build.gradle.kts`; DB `version = 13`.
- `verticalScroll`: 2 hits in QuestClearedScreen.kt (import + use). `heightIn(min = 84.dp)` at HomeScreen.kt:927. `getStateFlow`: 0 tree-wide. `rememberSaveable`: 15 sites (MainActivity 3, ProfileScreen 7, HolographicMascot 5).
- Hex set identical to V46 (no new hex values — slices reported none; coordinator spot-checked the diffs contain no new colour literals).
- Mascot PNG md5 identical to V46: home `bd8968ec5f09eddf70a131ead1d3b46e`, red `ad99508025ccae396bb55cd29feb8923`, yellow `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- Dock untouched: geometry (116dp, weights, 68dp circle) not in the diff; only label/badge sizing changed in DockTabItem.
- `diff -r` vs the V46 zip: exactly the 9 files listed above. LifeQuestV46 still diffs 0 against its zip. Refused slices left zero edits (none of their files appear in the diff).
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First Mac step: `./gradlew testDebugUnitTest`, then install and check the proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Cleared screen scrolls on a short screen / landscape / 2.0x font — every button reachable (F-01 fixed).
2. Quest row badges do not clip at 1.3x font; quarter chips do not clip at 2.0x font (F-03, F-07 fixed).
3. Anatomy node labels fit their boxes; leftmost node does not clip at 320dp wide (F-11 fixed). Node positions look exactly as V44–V46.
4. Dock labels/badges fit at 2.0x font; dock looks exactly as V44–V46 otherwise (F-12 fixed, geometry frozen).
5. Quarter counts are right after the 06:00 Delta rollover — yesterday evening's completions still count (F-26 fixed).
6. Double-tap the rollover pill — it shifts once, no double toast (F-18 fixed).
7. Intro video: background the app mid-intro and return — it resumes, does not restart; rotate mid-intro — it continues from the same spot; tap Skip — intro does not replay (F-09 fixed).
8. EXPECTED TO FAIL (open findings — check to confirm they still fail, do not expect a fix): rotate Create mid-typing — fields are lost (F-20 open); rotate Focus Room — timer resets (F-20 open); complete a DEAD quest — it still pays (F-17 open); rotate during end-photo submit — photo can be lost (F-21 open).
9. Data survives: replace the folder and rebuild — do NOT uninstall. Quests, coins, XP, purchases, and settings from V46 must still be there (DB v13, no migration).
