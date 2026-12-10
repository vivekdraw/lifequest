# LifeQuest V33 — Baseline Audit (slice a: audit + version bump + app-icon assets)

**Scope:** §1-style full-repository baseline for the LifeQuest V32→V33 build, read
2026-10-27 from the tree at `~/workspace/lifequest/LifeQuestV33` **as found**,
before any V33 edit by this slice. Every count, version, route, and catalogue
figure below was re-read or re-counted from source in this pass; no figure was
copied from an older label without re-verification. Where an older doc and the
source disagree, the source wins and the disagreement is recorded in §9.

**Baseline identity as found:** versionCode **320**, versionName
**`32.0.0-v32`** (V32-FIXED-2 code: `CoachEngine` top-level `SuggestedQuest`
fix and the `role`/`Icons` import fixes are present in source), Gradle wrapper
**8.11.1**, Room **v10**, 54 `.kt` files. The folder is named `LifeQuestV33`
but the code inside it was V32 until this slice's bump (§11).

**Method / honesty limits:** static source review only. This VM has **no Java
and no Android SDK** (verified: `which java` empty, no `/usr/lib/jvm`,
`JAVA_HOME`/`ANDROID_HOME`/`ANDROID_SDK_ROOT` all unset), so **nothing was
compiled, run, or screenshot/device-tested here**. The bracket scanner and
greps in §8 prove bracket balance and string presence only. Nothing in this
document is marked PASS on the basis of work done here. "SOURCE-CLOSED"
below means only that the fixing code is present in source and was read;
device verification for that behaviour is still pending via the QA matrix.

**Slice ownership (this pass):** this slice (a) owns the baseline audit, the
version bump, and the icon/splash resources. It edited **no Kotlin business
logic**, no historical `WHATS_NEW_V*.md`, no `release/` doc, and no
`BUILD_FIX_*.md` file. `WHATS_NEW_V33.md` is owned by a later docs agent and
was not written here. `BUILD_FIX_V32.md` / `BUILD_FIX_V32_2.md` are history,
untouched.

---

## 1. Repository status (as found)

| Item | As found |
|---|---|
| Root docs | `README.md`, `ARCHITECTURE.md`, `ROADMAP.md`, `AUDIT_V32.md`, `WHATS_NEW_V32.md` + historical `WHATS_NEW_V4/V22–V31.md`, `BUILD_FIX*.md` (V8, V22–V26, V30, V32, V32_2), `RESEARCH_BENCHMARK.md` (context only, never QA proof) |
| Release docs | `release/` — 8 files (§9 reconciles every item in each) |
| Main Kotlin | **43** `.kt` files under `app/src/main/java/com/lifequest/app/` (2 top-level + 4 database + 8 engine + 1 model + 2 notifications + 8 ui + 18 feature). Total main source ≈ 17,334 lines (`wc -l` over the 43 files + `MainActivity.kt`) |
| Tests | **7** JVM unit-test files + **4** instrumented-test files = 11; grand total **54** `.kt` files (the "50 files" figure in `AUDIT_V32.md` §I was the slice-(a) count before the coach/camera files landed; `WHATS_NEW_V32.md` §6 correctly says 54) |
| Assets | `app/src/main/assets/rewards_catalog.json`, `challenges_catalog.json` (recounted §6; JSONs untouched in V32 and in this pass) |
| Resources | `res/drawable/` (4 vector XMLs), `res/drawable-nodpi/` (3 anatomy PNGs), `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/` (launcher + round PNGs each), `res/mipmap-anydpi-v26/` (launcher + round XMLs), `res/mipmap-anydpi-v33/` (launcher XML with monochrome), `res/values/themes.xml` |
| Tools | `tools/v31_icon_render.py` (V31 vector rasteriser), `tools/v32_scanner.py` (string-aware balance scanner, re-run §8); new in this pass: `tools/v33_icon_render.py` (§11) |
| Missing (pre-existing, owner actions) | **No `gradle-wrapper.jar`** (only `gradle-wrapper.properties`); **no `app/schemas/`** and **no `app/src/androidTest/assets/`** (migration test blocked, §7); no keystore/signing config in tree (correct — never commit one) |
| Stray files in source tree | `app/src/main/java/com/lifequest/app/BUILD_FIX_V8.md` and `WHATS_NEW_V10.md` sit inside the Java source tree (pre-existing; harmless, left alone) |
| Gradle files | Root `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, hand-written `gradlew`/`gradlew.bat` |

## 2. Build configuration (as found, read from `app/build.gradle.kts` + root)

| Item | Value | Source |
|---|---|---|
| Package / namespace / applicationId | `com.lifequest.app` | `app/build.gradle.kts` (`namespace`, `applicationId`); manifest package implied by `android:name=".LifeQuestApp"` |
| versionCode / versionName | **320 / `32.0.0-v32`** as found → **330 / `33.0.0-v33`** after this slice (§11) | `app/build.gradle.kts:14–15` |
| compileSdk / targetSdk / minSdk | **36 / 36 / 26** | `app/build.gradle.kts` |
| AGP / Kotlin / KSP | 8.10.0 / 2.0.20 / 2.0.20-1.0.25 | root `build.gradle.kts` |
| Gradle wrapper | **8.11.1** (`gradle-8.11.1-bin.zip`) | `gradle/wrapper/gradle-wrapper.properties` |
| JVM target | Java 17 (`sourceCompatibility`/`targetCompatibility`/`jvmTarget` = 17); owner run instruction is JVM 21 (any JDK ≤ 23; Java 25 breaks Gradle 8.11.x sync) | `app/build.gradle.kts`; `WHATS_NEW_V32.md` §8 |
| Compose BOM / Room / WorkManager / CameraX | 2024.09.00 / 2.6.1 / 2.9.0 / 1.3.4 (core, camera2, lifecycle, view) | `app/build.gradle.kts` |
| Other production deps | core-ktx 1.13.1, activity-compose 1.9.2, core-splashscreen 1.0.1, material3, material-icons-extended, navigation-compose 2.7.7, lifecycle 2.8.4 (viewmodel/runtime-compose), datastore-preferences 1.1.1, kotlinx-coroutines-android 1.8.1 | `app/build.gradle.kts` |
| Test-only deps | junit 4.13.2, `org.json:json:20240303` (JVM classpath only), room-testing 2.6.1, ui-test-junit4 + ui-test-manifest (BOM), runner 1.6.2, ext:junit 1.2.1; `testInstrumentationRunner = AndroidJUnitRunner`; KSP `room.schemaLocation = $projectDir/schemas` | `app/build.gradle.kts` |
| **No new dependencies in V32; none added in this pass** | Dependency list is the V31 set, verified by reading the file in full | — |
| Release hardening | `isMinifyEnabled = true`, `proguard-android-optimize.txt` + `proguard-rules.pro` (`-keep class com.lifequest.app.core.database.** { *; }`) | `app/build.gradle.kts`, `app/proguard-rules.pro` |

### Manifest (read verbatim, `app/src/main/AndroidManifest.xml`)

- Permissions: `CAMERA`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` only.
  **No `INTERNET` permission** (only a comment stating so, plus one comment
  in `CameraScreen.kt`). `camera` feature `required=false`.
- `android:allowBackup="false"`, `android:label="LifeQuest"`,
  `android:theme="@style/Theme.LifeQuest.Starting"`,
  `android:icon="@mipmap/ic_launcher"`,
  `android:roundIcon="@mipmap/ic_launcher_round"`, `android:name=".LifeQuestApp"`.
- `MainActivity` `exported=true`, `launchMode="singleTop"`, MAIN/LAUNCHER.
  Receivers `DailyActivityDoneReceiver` and `BootReceiver` both
  `exported=false`. No intent-filter deep links; notification routing uses
  `lq_route` extras + explicit immutable `PendingIntent`s.
- Splash theme (`res/values/themes.xml`): `Theme.LifeQuest.Starting` (parent
  `Theme.SplashScreen`), background `#000000`, animated icon
  `@mipmap/ic_launcher`, icon background `#000000`,
  `postSplashScreenTheme = Theme.LifeQuest` (parent
  `android:Theme.Material.Light.NoActionBar` — Compose theme covers content;
  splash handoff still device-unverified).

## 3. Data schema

- **Room version 10**, `exportSchema = true`, 9 entities:
  `PlayerEntity`, `QuestEntity`, `TransactionEntity`, `RewardEntity`,
  `PurchaseEntity`, `AbilityEntity`, `GoalEntity`, `ChallengeEntity`,
  `WishlistEntity` (`Entities.kt`, 145 lines). No schema change in V32; none
  in this pass. **DB stays v10 in V33 slice (a).**
- Migrations registered in `LifeQuestDb.kt`: 1→2, 2→3, 3→4, 4→5, 5→6, 6→7,
  7→8, 8→9, 9→10 (`MIGRATION_9_10` adds `repeatRule`, `repeatDays`,
  `seriesId`, `seriesStreak`, `subtasks` to `QuestEntity`). No
  `fallbackToDestructiveMigration`, no `allowMainThreadQueries` (grep §8).
  Builder: `Room.databaseBuilder(..., "lifequest.db")` + all migrations.
- `QuestEntity` computed helpers are **functions** (`lockAt()`, `isLocked()`,
  `endTime()`) — never `@Ignore` properties (the 2026-10-20 compile lesson).
  No `deadAt`/`settledAt` column exists: DEAD-quest evidence has no settlement
  timestamp, so DEAD auto-cleanup is impossible without a schema change
  (by-design limitation, §9).
- 9 DAOs (`Daos.kt`, 106 lines): Player, Quest (incl. `hasAnyQuest()` EXISTS
  gate query, `count()`, `completedSince()`, `hardDone`/`hardOnTime`/`bossDone`),
  Ledger, Reward (incl. `purgeExcept`), Wishlist, Purchase, Ability, Goal,
  Challenge. No `@Dao` anchor was edited in V32 or here.
- SharedPreferences files (5, all local, wiped by the 11-step wipe):
  `lifequest_prefs` (celebration mode/shields/pause/favourites),
  `lifequest_daily_activities`, `lifequest_v29_prefs` (onboarding flag,
  haptics, dismissed concierge), `lifequest_v30_prefs` (notifications),
  `lifequest_v31_prefs` (coach style/time range/reminder window + coach
  feedback key sets). No new prefs file in V32 (coach feedback reuses
  `lifequest_v31_prefs`); none in this pass.
- Evidence storage: private `filesDir/evidence/` only, CameraX capture →
  temp file → rename on "Use this photo"; no gallery import anywhere (grep §8).
  COMPLETED photos auto-delete 30 days post-`completedAt` via daily
  `EvidenceCleanupWorker`; DEAD photos manual-delete only (quest detail).

## 4. Routes (read from `MainActivity.kt` NavHost, 452 lines)

**16 `composable(...)` destinations, all present, none added/removed in V32
or here:**

| # | Route | Screen |
|---|---|---|
| 1 | `onboarding` | `OnboardingScreen` (4-step; finish → `create`, `popUpTo("onboarding")` inclusive) |
| 2 | `home` | `HomeScreen` (Today) |
| 3 | `quests` | `QuestBoardScreen` |
| 4 | `field/{fieldName}` | `FieldDetailScreen` (String arg, `Field.valueOf` with `OTHER` fallback) |
| 5 | `create` | `CreateQuestScreen` |
| 6 | `quest/{questId}` | `QuestDetailScreen` (Long arg) |
| 7 | `camera/{questId}/{kind}` | `CameraScreen` (Long + String args) |
| 8 | `cleared/{questId}` | `QuestClearedScreen` (Long arg) |
| 9 | `lost` | `LostScreen` |
| 10 | `challenges` | `ChallengesScreen` |
| 11 | `store` | `StoreScreen` |
| 12 | `purchases` | `PurchasesScreen` (takes optional `nav` param for "Visit Store") |
| 13 | `progress` | `ProgressScreen` |
| 14 | `goals` | `GoalsScreen` |
| 15 | `profile` | `ProfileScreen` |
| 16 | `settings` | `SettingsScreen` |

- Bottom bar (`StableBar`): 5 destinations home/quests/create/store/progress;
  visible on `BAR_ROUTES = {home, quests, create, store, progress, profile}`.
  `launchSingleTop` + `popUpTo("home")` + `saveState`/`restoreState` on tab
  taps; content centred, 720dp max width.
- Gate: `GateState` Loading/ShowOnboarding/ShowHome/ShowError, resolved off
  the main thread; bounded 15s seed wait (`LifeQuestApp.SeedState`
  LOADING/READY/FAILED + `retrySeed()`); gate reads player + `hasAnyQuest()`
  EXISTS (loads zero quests); DB failure → distinct error screen + Retry,
  never misread as new user. Splash kept until gate leaves Loading.
- Deep links: `lq_route` extra, `quest/{id}` verified against the DB before
  navigating (missing quest → `home`); cold + warm paths converge; Back from
  a deep-linked detail returns to Today.
- Coach route gaps (by design, documented in `WHATS_NEW_V32.md` §3): no
  create-prefill route and no reward deep-link; coach bodies say so honestly.
  No new routes were added in V32; none in this pass.

## 5. Engines inventory (all read in this pass)

| Engine / unit | File | What was verified |
|---|---|---|
| `BrainEngine` | `core/engine/Brain.kt` (918 lines) | Local rules/templates over on-device data: thoughts, `smartQuestOptions` (time-range centre reorder, `TimeRange.centreMinutes`, VARIES keeps order), `suggestedGoalFor`, `styleThought` (SUPPORTIVE original / DIRECT hedging-stripped / MINIMAL first sentence), `conciergePicks`, `recommendActivitiesForPlayer`, `priceOfReward` private duplicate (§9 G.2). `storePickLine` deleted in V32 (only a comment mention remains in `CoachEngine.kt`). Top-level `SuggestedQuest` (not `BrainEngine.SuggestedQuest`) — the V32-FIXED root-cause fix is present |
| `CoachEngine` | `core/engine/CoachEngine.kt` (683 lines) | Pure Kotlin, no Android/Compose/network. 8 intents with verbatim labels (TEN_MINUTES, MAKE_EASIER, ANOTHER_IDEA, RECOVER_URGENT, WHY_THIS, AFFORDABLE, MOVE_TO_GOAL, NOT_USEFUL); `availableIntents` gating; one `CoachAction` per response on existing routes only; style transform applied once in `respond()`; prices via `Formulas.rewardPrice(..., 0)`; feedback key helpers (`quest-suggestion:<FIELD>`, `quest:<id>`, `reward:<id>`); no freeform chat, no LLM/cloud claims |
| `ProgressionEngine` | `core/engine/Engines.kt` (226 lines) | `completeQuest` transactional (`db.withTransaction`, fresh re-read, already-COMPLETED → DUPLICATE success returning stored awards, MISSING/STORAGE_ERROR typed failures); goal +10% boost; ability delta; side effects (reminder cancel, `spawnNext`) only after a fresh committed success |
| `RewardEngine` / `Subtasks` / `RecurringEngine` | `Engines.kt` | `dailyDynamic` deterministic date-seeded category-spread; `RecurringEngine.spawnNext` with `seriesId`-or-own-id fallback + dedup; subtask helpers |
| `StoreEconomy` | `core/engine/StoreEconomy.kt` (235 lines) | Single authoritative `priceOf()` = `Formulas.rewardPrice(base, rarity, 0)` (STATIC pricing; demand input never fed history); `weekendPrice()` −20% only override; `validatePurchase`; wallet `classify` (at-expiry = Ready); `displayDescription` UI fallback listing the 14 blank ids; `matchesCategory` (incl. "Outings" branch — see §9 F-P2-02) |
| `PurchaseEngine` | `core/engine/PurchaseEngine.kt` (192 lines) | Atomic `buyVoucher` (shown-price revalidation, weekend-override check, exactly one purchase + one COIN ledger row), `exchangeCoinsToXp`/`exchangeXpToCoins` (spare-XP floor), `forgeShield` (150 coins, COIN ledger row — see §9 correction), `markEnjoyed` (transactional re-read) |
| `StatusRefresh` / `ChallengeCatalog` | `core/engine/StatusRefresh.kt` (148 lines) | Startup refresh UPCOMING/ACTIVE → PENDING → DEAD + challenge assignment + `spawnNext`; `completeChallenge` transactional with duplicate-proof + ledger row; `ChallengeDef`/`load()` still read only 6 fields (difficulty/duration dropped at load — display lookup in `ChallengeMeta.kt` compensates, §9 G.1) |
| `LedgerReconcile` | `core/engine/LedgerReconcile.kt` (57 lines) | Pure helper: sums COIN+SEASON only; XP excluded; EXCHANGE excluded-and-counted; header comment still describes the Forge gap as live — **stale** (see §9); the −150 shape applies only to pre-fix forges |
| `Formulas` / models | `core/model/Models.kt` (55 lines) | Level `500(L-1)+50(L-1)(L-2)`; XP `60×√(T/30)×D×F×S` (streak capped); Coins `30×(1+√(T/60))×Dc×Fc×Lb×P` (Lb ≤1.50, P 1.10/0.70); penalty ≈⅓; recovery 2h/4h/8h/12h/24h; difficulty unlocks Easy L1/Med L3/Hard L6/Boss L10+8H(5 on-time)/God L15+4B; `rewardPrice` demand table (input always 0 in practice — comment wording stale, §9); voucher expiry 3/5/7/14/30 days by rarity |
| `V29Logic` | `core/engine/V29Logic.kt` (99 lines) | `findOverlap`, `computeWeeklyReview`, `shouldShowOnboarding` (pure) |
| Reminders / schedulers | `core/notifications/Reminders.kt` (628 lines) | 3 channels (quest HIGH, daily DEFAULT, streak LOW); quest alerts always fire (quiet window defers daily/streak only); `cancelUniqueWork` everywhere (no `cancelUniquePeriodicWork`); deferred-work names cancelled alongside base names; daily-activity `markDone` atomic +5 with ledger row (notification action pays identically); `EvidenceCleanupWorker` 24h periodic, 30-day cutoff; `BootReceiver` re-arm; hide-titles honoured by all 4 builders (`VISIBILITY_SECRET`); `ic_notification` small icon on all builders + Mark-done action |
| `NotificationPrefs` | `core/notifications/NotificationPrefs.kt` (85 lines) | `lifequest_v30_prefs`: toggles, quiet window (default 22–8, off by default), hide-titles default ON, permission-asked flag, per-quest modes ALL/START_ONLY/OFF (uncapped), `isInQuietWindow` (wraps midnight; start==end = no window) |
| Personalization | `core/ui/PersonalizationPrefs.kt` (167 lines) | `lifequest_v31_prefs`: `CoachStyle`/`TimeRange` (centres 10/22/45/75)/`ReminderWindow` + `applyReminderWindow` (quiet = complement; NONE turns toggles off); coach feedback key sets with defensive copies |
| UI system | `core/ui/{Theme,Components,Motion,Celebrations,Icons,ChallengeMeta,V29Prefs}.kt` | Pitch-black tokens (`Canvas`/`Background` `#000000`, surfaces `#101010`/`#171717`/`#1F1F1F`, `Gold` opaque `#FFFFC94D`, `contrastOn`/`darkenFill`); filled component library; 240/200ms motion + `rememberReducedMotion()`; `ChallengeMeta` shared display-time JSON lookup; `CascadeEntrance` + `holographicShimmer` dead/gated (zero call sites for shimmer) |
| Startup | `LifeQuestApp.kt` | `SeedState` + `retrySeed()` (FAILED-only); seeds player row + catalogue top-up (`RewardSeed.seedIfEmpty` — name stale, behaviour is top-up + `purgeExcept`, §9) |

## 6. Catalogue recount (re-counted from the JSONs in this pass, not copied)

| Check | Result |
|---|---|
| `rewards_catalog.json` rows | **129** (JSON array; keys: id, name, category, subcategory, basePrice, rarity, levelGate, energyImpact, tags, cooldownDays, description) |
| Reward categories (distinct `category`) | **16**: Music & media 10, Creative making 10, Curiosity & play 10, Rest & senses 10, Play & movement 2, Social connection 8, Everyday Fun 14, Treat Bundles 6, Rest 5, Food & Drink 10, Fun 9, Self-Care 8, Outings 9, Small Luxuries 7, Learning 6, Social 5 |
| Duplicate reward ids / invalid rarities / prices ≤ 0 / blank names | **0 / 0 / 0 / 0** (rarities: COMMON 43, UNCOMMON 50, RARE 20, EPIC 10, LEGENDARY 6) |
| Blank descriptions | **14**, exactly: `e006, e013, e017, e018, e019, e025, e026, e027, e028, e030, e031, e032, e033, e034` (same ids as V30; UI fallback only, JSON untouched) |
| `challenges_catalog.json` rows | **50** (keys: id, title, field, difficulty, duration, instructions, completion, coins); duplicate ids 0; every row carries a duration; difficulties 7×1, 34×2, 9×3 |
| JSONs edited in V32 / this pass | **None** |

## 7. Test coverage (counted by `@Test` annotations in this pass)

| Suite | Files | `@Test` count |
|---|---|---|
| JVM unit tests | `BrainPersonalizationTest` 15, `CatalogueJsonTest` 9, `CoachEngineTest` 40, `FormulasTest` 15, `LedgerReconcileTest` 6, `RecurringEngineTest` 9, `StoreEconomyTest` 12 | **106** (66 pre-V32 + 40 coach; the "38 coach tests" figure in the V32 brief does not match the file — 40 is the counted figure) |
| Instrumented tests | `AppFlowUiTest` 9, `MigrationTest` 1, `StoreUiTest` 4, `TestSetup` 0 (helpers only) | **14** |
| **Total** | 11 files | **120** |

- **None of the 120 tests was run here** (no Java/SDK). Counts are static
  `@Test` annotation counts only.
- **Migration test BLOCKED (unchanged):** `MigrationTest.kt` header states
  NOT RUN / blocked until real v9+v10 schema JSONs exist; `app/schemas/` and
  `androidTest/assets/` do not exist in this tree. Never hand-write them.
  Unblock steps are in `release/RELEASE_CHECKLIST.md` §5 (verbatim, but
  naming the V31 folder / 8.11 — stale, §9).
- UI-test first-failure risks carried forward unchanged: "Browse all (129)"
  label, bottom-bar/Tab semantics, Home infinite anatomy animation vs test
  idle (`waitUntil`, animator-scale-0 fallback).

## 8. Static verification re-run in this pass (this VM only)

| Check | Result |
|---|---|
| `tools/v32_scanner.py` over `app/src/main` + `app/src/test` + `app/src/androidTest` | **54 files OK, 0 unbalanced, totals `()=0 {}=0 []=0`, exit 0** |
| `INTERNET` | Manifest: comment only. Code: 1 comment (`CameraScreen.kt`, "no INTERNET permission"). **0 permissions** |
| `Log.` in main source | **0** |
| `screenGlow` | **0** (shim deleted in V32; zero call sites) |
| `cancelUniquePeriodicWork` / `setExpedited` / `TakePicturePreview` / gallery pickers / `fallbackToDestructiveMigration` / `allowMainThreadQueries` | **0 each** (`cancelUniqueWork` used at 8 sites in `Reminders.kt`) |
| `Brush.` sites in main source | **11** (plus 3 imports): anatomy scene radial glows/smoke/particles/scanline + 46dp field-node fill (8 in `Components.kt`), gated `holographicShimmer` sweep (`Motion.kt`, zero call sites), `ShimmerRow` sweep (`Celebrations.kt`, gated), transient `LevelUpTakeover` badge gradient (`Celebrations.kt`). **None is a page canvas** |
| `#07070B` / `#241254` in live code | **0** (historical mentions remain in comments only) |
| `composable(` destinations | **16** (§4) |
| `storePickLine` | **0 code sites** (comment mention only, `CoachEngine.kt`) |
| TODO/FIXME in main source | 1 comment mention ("the V2 TODO is resolved", `Engines.kt`) — no open TODO/FIXME |
| Dead/gated APIs kept deliberately | `CascadeEntrance` (zero call sites), `holographicShimmer` (zero call sites) |
| Compile-risk candidates (from reading, NOT errors) | Carried from V32 §7/§10 unchanged: `LQTextField` `TextFieldDefaults.colors` params; `LQBottomSheet` `ColumnScope` forwarding; chip `semantics` ordering vs `clickable` (TalkBack-unverified); `darkenFill` float `Color` constructor; Settings local functions capturing state; Home `setActivityEnabled`; Room `withTransaction` resolution; deep-link `popUpTo("home")` + `launchSingleTop`; Room EXISTS→Boolean mapping. **New in this pass:** the V33 bitmap-drawable icon wrappers (§11) must be confirmed on a real build/emulator (adaptive-icon + themed-icon rendering), and the V33 foreground matting must be eyeballed at launcher size on device. Count root causes, not error lines |

## 9. Reconciliation — every release-doc item vs current source

Verdicts: **SOURCE-CLOSED** = fixing code present in source and read here
(device check still pending); **OPEN-DEVICE** = only a build/device/owner run
can close it; **OPEN-SOURCE** = gap still present in source; **STALE-TEXT** =
doc wording outdated while behaviour is closed (docs agent owns the fix —
this slice must not edit `release/`); **BY-DESIGN** = deliberate limitation,
documented. "V32 status" summarises what V32 claimed; "V33 evidence" is what
this pass actually read/grepped.

### 9A. `release/KNOWN_ISSUES.md` (V31 list, items 1–30)

| # | Item | V32 status | V33 evidence (this pass) | Verdict |
|---|---|---|---|---|
| 1 | No build/test/device run in docs env | Open (baseline failure recorded) | Same here: `./gradlew --version` fails, no Java/SDK (§10). Nothing compiled/run | OPEN-DEVICE |
| 2 | Migration test blocked on schema JSONs | Open | `app/schemas/` + `androidTest/assets/` still absent; `MigrationTest` header still BLOCKED | OPEN-DEVICE |
| 3 | UI-test first-failure risks (129 label, semantics, anatomy/idle) | Open | Tests unrun; risks unchanged; catalogue still 129 | OPEN-DEVICE |
| 4 | Wrapper jar missing | Open | `gradle/wrapper/` holds only `gradle-wrapper.properties`; no jar | OPEN-DEVICE (owner step) |
| 5 | Play Console version-code history for 310 unchecked | Open | Uncheckable here; **330 now also unchecked** — owner must check 310 *and* 320 *and* 330 histories before any upload (§11) | OPEN-DEVICE (owner) |
| 6 | Privacy-policy URL + owner details missing | Open | Draft still OWNER TODO, no URL/identity supplied or invented | OPEN-DEVICE (owner) |
| 7 | Mandatory closed test (if applicable, 12 testers/14 days) | Open | Console/owner task; no code change can close it | OPEN-DEVICE (owner) |
| 8 | Notification timing/quiet/reboot/Mark-done on OEM skins | Open | Source mechanisms verified (§5) but no device run | OPEN-DEVICE |
| 9 | Camera permission/CameraX/rotation/flash/Settings-return on real phone | Open | Source states verified by reading; no device run | OPEN-DEVICE |
| 10 | API-36 edge-to-edge / Android 16 behaviour on real device | Open | No device run | OPEN-DEVICE |
| 11 | R8/minify safety (release build) | Open | `isMinifyEnabled=true` still set; no release build run | OPEN-DEVICE |
| 12 | DB upgrade from populated V30 on device | Open | Migration test blocked (item 2); no on-device update check | OPEN-DEVICE |
| 13 | Splash classpath / handoff on device | Open | Theme values read (§2); no device run. V33 splash art changes with the new mipmap PNGs — re-check handoff on device | OPEN-DEVICE |
| 14 | `popUpTo("home")` from Profile on device | Open | Code present (`MainActivity`, Settings restart-tour); no device run | OPEN-DEVICE |
| 15 | Monochrome v33 icon under masks / light-dark launchers | Open, and **superseded in form**: V33 replaces the V31 orbit/star/steps mark with the crest artwork (§11). Mask/light-dark behaviour is again device-unverified, now for the new mark | OPEN-DEVICE |
| 16 | Settings 11-step wipe end-to-end incl. failed-step + Retry | Open | Wipe code present with per-step reporting + Retry (`SettingsScreen.kt:110–166`); no device run | OPEN-DEVICE |
| 17 | Create overlap warning + next-free-slot chip on device | Open | No device run | OPEN-DEVICE |
| 18 | Fresh-install onboarding gate + DB-error screen on device | Open | Gate code verified (§4); no device run | OPEN-DEVICE |
| 19 | 11sp captions at largest font; TalkBack order incl. chip semantics | Open | Shared chips carry `Role.Button` (13 sites, §8); custom boxes remain (§9B F-P2-08); no TalkBack run | OPEN-DEVICE |
| 20 | Store open time on low-end phone (unmeasured) | Open | Heatmap fix does not touch Store; no timing measurement exists | OPEN-DEVICE |
| 21 | P1 Profile "Save Profile" has no failure path (F-P1-08) | **Fixed in V32 sweep** (per `WHATS_NEW_V32.md` §1 row 17) — KNOWN_ISSUES text is stale | Verified in source: `ProfileScreen.kt` save is `try/catch` with `saveIsError`, values preserved, busy guard (§8 evidence in working notes: lines ~529–560) | STALE-TEXT (behaviour SOURCE-CLOSED; device check still pending) |
| 22 | P2 stale comments (demand pricing, `seedIfEmpty`, "Outings") | Open | All three still present: `Models.kt` demand comment; `RewardSeed.seedIfEmpty` (behaviour is top-up+purge); `StoreEconomy.matchesCategory` "Outings" branch still present (note: "Outings" is now also a real catalogue category with 9 rewards, so the branch is not purely dead — wording only) | OPEN-SOURCE (comments only) |
| 23 | P2 duplicate price path in `QuestClearedScreen.buyPick` | Partly (V32 narrowed it) | Still present and wider: `Formulas.rewardPrice` recomputed at `HomeScreen:643,647`, `QuestClearedScreen:129,319,386`, `CoachEngine:200`, plus private `Brain.priceOfReward` (`Brain.kt:715`). Same value today; drift risk only | OPEN-SOURCE (drift risk) |
| 24 | P2 heatmap composes 364 cells at once (F-P2-06) | **Resolved in V32 source** (single Canvas) | Verified: `ProgressScreen.kt:465+` `V23YearHeatmap` is one `Canvas`, one remembered counts pass, one today-cell `Animatable`, FULL-only pop | STALE-TEXT (SOURCE-CLOSED; device timing unmeasured — no perf win claimed) |
| 25 | P2 clickable `Box` chips lack `Role.Button` (F-P2-08) | Mostly resolved (shared chips) | Shared chips carry semantics; custom clickable boxes remain (Create difficulty/goal rows, Profile tools rows, QuestBoard timeline rows, Progress calendar cells) + `StatusChip` plain rows + semantics-before-clickable ordering unverified | OPEN-SOURCE (partial) + OPEN-DEVICE (TalkBack) |
| 26 | P2 `holographicShimmer` unbounded, ungated (F-P2-09) | Resolved (enabled gate, zero call sites) | Verified: only the definition remains (`Motion.kt:251`); zero call sites; `ShimmerRow` gated by `showShimmer` + QuestBoard reduced-motion gate | STALE-TEXT (SOURCE-CLOSED) |
| 27 | P2 challenge difficulty/duration dropped on load (F-P2-12) | Resolved without schema change (display lookup) | `ChallengeDef`/`ChallengeEntity` still carry no difficulty/duration; `ChallengeMeta` re-reads JSON at display time and both `ChallengesScreen` + `LostScreen` use it; missing lookup → line omitted, never invented. Storage gap remains by design (DB frozen) | SOURCE-CLOSED as UI gap; BY-DESIGN as stored-data gap |
| 28 | P2 `seriesId` second-write failure swallowed (F-P2-13) | Resolved (surfaced + Retry) | Verified: `CreateQuestScreen` `seriesIdError` card + "Retry linking" re-attempts only `getById` + `update`; Commit disabled while unresolved; `spawnNext` fallback unchanged | STALE-TEXT (SOURCE-CLOSED) |
| 29 | DEAD-quest evidence never auto-cleaned (deliberate) | By design, documented | Unchanged: no `deadAt`/`settledAt`, schema v10 frozen; manual delete for COMPLETED-or-DEAD present in quest detail; privacy copy states it | BY-DESIGN (closed) |
| 30 | LedgerReconcile anomaly shape (−150 per pre-fix forged shield) | Documented as known shape | **Behaviour closed, docs stale:** `StoreScreen.ForgeBlock` now calls `PurchaseEngine.forgeShield` (`StoreScreen.kt:1069`), which writes the COIN ledger row inside its transaction. New forges reconcile. The −150 shape survives only for forges made by the old inline block on existing installs; `LedgerReconcile.kt` header + this doc still describe the gap as live | STALE-TEXT (behaviour SOURCE-CLOSED for new forges; historical-data caveat remains) |

### 9B. `release/PRE_RELEASE_AUDIT.md` findings (Phase A → V31/V32 disposition)

| # | Issue | V33 evidence (this pass) | Verdict |
|---|---|---|---|
| F-P0-01 | `completeQuest` not transactional / no idempotency | `Engines.kt`: `withTransaction`, fresh re-read, DUPLICATE returns stored awards, side effects post-commit only | SOURCE-CLOSED (device check pending) |
| F-P0-02 | No migration test; `exportSchema=false` | `exportSchema=true` + KSP block + `MigrationTest.kt` written; still blocked on real JSONs (9A#2) | PARTLY — OPEN-DEVICE |
| F-P1-01 | Onboarding save failure silent + flag set | `OnboardingScreen.kt`: one `withTransaction` (player+goal), prefs, flag via `commit()` after Room success; failure keeps values + error + Retry; skip saves nothing | SOURCE-CLOSED (save-failure UI itself is manual-only) |
| F-P1-02 | Test alert claimed success w/o permission | Profile test-alert path is permission-checked with failure copy (read in V32 record; `ProfileScreen` try/catch around send) | SOURCE-CLOSED (device check pending) |
| F-P1-03 | Daily-activity toggle ON w/o permission silently no-op | Ask-once via `permissionAsked` flag in Home + Settings; denial → OFF + explanation + settings action; OFF never asks (verified greps) | SOURCE-CLOSED (device check pending) |
| F-P1-04 | Notification "Mark done" paid 0 vs in-app +5 | `Reminders.kt` action awards +5 + ledger row only when atomic `markDone` flips state | SOURCE-CLOSED (device check pending) |
| F-P1-05 | Daily-activity +5 double-tap race | In-flight guard + atomic `markDone` (synchronized, per `Reminders.kt` comment + `DailyActivityPrefs`) | SOURCE-CLOSED (device check pending) |
| F-P1-06 | Challenge completion: no guard, no re-read | `StatusRefresh.completeChallenge` transactional + duplicate-proof + ledger row; `ChallengesScreen` busy-id set + typed result copy | SOURCE-CLOSED (device check pending) |
| F-P1-07 | Per-quest reminder controls capped at 10 | `take(10)` absent from source; Settings per-quest menus uncapped | SOURCE-CLOSED |
| F-P1-08 | Profile Save has no failure path | See 9A#21 — try/catch + error/success distinction + busy guard present | SOURCE-CLOSED (doc text stale) |
| F-P1-09 | Wipe not atomic; copy misdescribed state | 11-step ordered wipe with failed-step + notDeleted reporting + Retry; success + onboarding navigation only after all steps succeed | SOURCE-CLOSED (device check pending) |
| F-P1-10 | Unguarded async seeding could crash startup | `SeedState` + bounded gate + error screen + `retrySeed()` verified (§4/§5) | SOURCE-CLOSED (device check pending) |
| F-P1-11 | DEAD evidence never cleaned / undeletable | Auto-cleanup COMPLETED-only by design; manual delete extended to COMPLETED-or-DEAD in quest detail (verified); privacy copy states it | BY-DESIGN + SOURCE-CLOSED (manual path) |
| F-P1-12 | QuestDetail camera explainer missing | Explainer block present in quest detail (`QuestDetailScreen.kt:375` comment + block); camera screen explains Settings path | SOURCE-CLOSED (device flows pending) |
| F-P1-13 | One-tap irreversible deletes | Confirms present: quest delete (`LQConfirmDialog`), goal delete, daily-activity delete (Keep/Delete) | SOURCE-CLOSED (device check pending) |
| F-P2-01 | README stale (94/13) | Fixed in V31 docs; README/ROADMAP now state 129/16/50 — re-verified true in §6. V33 bump updates version strings only (§11) | SOURCE-CLOSED (docs) |
| F-P2-02 | Stale comments | See 9A#22 | OPEN-SOURCE (comments only) |
| F-P2-03 | Cleared price recomputation | See 9A#23 | OPEN-SOURCE (drift risk) |
| F-P2-04 | `TakePicturePreview` thumbnails | Removed project-wide; CameraX screen + `camera/{questId}/{kind}` route; old thumbnails still load from stored paths | SOURCE-CLOSED (device check pending) |
| F-P2-05 | Test notification ignored hide-titles | All 4 builders honour hide-titles (`Reminders.kt`) | SOURCE-CLOSED (device check pending) |
| F-P2-06 | Heatmap 364 cells | See 9A#24 | SOURCE-CLOSED (unmeasured) |
| F-P2-07 | Startup loaded full quest table 3× | Gate uses EXISTS query, loads zero quests; splash held, bounded 15s | SOURCE-CLOSED |
| F-P2-08 | Chip semantics | See 9A#25 | OPEN-SOURCE (partial) |
| F-P2-09 | Shimmer gate | See 9A#26 | SOURCE-CLOSED |
| F-P2-10 | Folder V31 but identity V30 | Fixed at V31 (310); V32 bumped to 320; V33 bump to 330 in §11. **New staleness:** `SettingsScreen` About string still reads "LifeQuest 32.0.0-v32" after the V33 bump — this slice did not edit Kotlin; coordinator/docs slice must update it (flagged §13). Do NOT rename to `1.0.0` without the Console history check | OPEN-SOURCE (one string; owner decision on naming) |
| F-P2-11 | Deferred streak work survived cancellation | Deferred names (`streak-check-deferred`, `daily-activity-deferred-$id`) cancelled at every cancel site (`Reminders.kt`) | SOURCE-CLOSED |
| F-P2-12 | Challenge difficulty/duration dropped | See 9A#27 | SOURCE-CLOSED (UI) / BY-DESIGN (storage) |
| F-P2-13 | `seriesId` swallowed write | See 9A#28 | SOURCE-CLOSED |

Other `PRE_RELEASE_AUDIT.md` claims re-verified: toolchain table values match
current source **except** wrapper 8.11 (actual 8.11.1) and version 310
(actual 320 as found, 330 after §11); route inventory = 16 routes (§4);
catalogue validation = §6 figures; battery/notification/settings/icon
narratives match source except the icon narrative (V31 orbit/star/steps
mark is replaced by the V33 crest in §11 — listing/icon copy must be
refreshed by the docs agent); onboarding personalization is real (style
transform, time-range reorder, reminder-window complement mapping all read
in source). The audit's own verdict stands: release candidate on paper
only, NOT release-ready until the owner runs the checklist.

### 9C. `release/RELEASE_CHECKLIST.md` (§§1–9)

All items remain **PENDING/BLOCKED** — no checklist item can be marked PASS
from this environment, and V32 closed none of them by running anything.
Staleness (docs agent owns; this slice must not edit `release/`):

| § | Item | Status in V33 baseline | Staleness / note |
|---|---|---|---|
| 1.1 | Baseline `./gradlew :app:testDebugUnitTest --offline` | BLOCKED (environment) — same failure class as §10 (no Java) | — |
| 1.2 | JDK 17 on build machine | PENDING — owner. Note: V32 run instruction is JVM 21 (≤23); checklist's "Java 17 required" is the compile-target version, not the Gradle JVM — owner must not conflate them | Wording clarification needed |
| 1.3 | Android SDK + API 36 | PENDING — owner | — |
| 2.1 | Wrapper-jar verbatim step (`gradle wrapper --gradle-version 8.11`, `./gradlew --version` → 8.11) | BLOCKED — owner. **Do NOT follow literally:** tree declares 8.11.1; the correct command is `--gradle-version 8.11.1` and expected output 8.11.1 (per `WHATS_NEW_V32.md` §7 item 8). Folder name in the step (`LifeQuestV31`) is also stale | STALE-TEXT (8.11 → 8.11.1; folder name) |
| 2.2 | `./gradlew --version` prints Gradle 8.11 | PENDING — owner; expected value is **8.11.1** | STALE-TEXT |
| 2.3 | Clean build `./gradlew clean :app:assembleDebug` | PENDING — owner | — |
| 2.4 | Release build + minified install smoke | PENDING — owner | — |
| 2.5 | R8/minify safety | PENDING — owner | — |
| 2.6 | Lint reviewed | PENDING — owner | — |
| 2.7 | No debug flags/keys/paths in release tree | PENDING — owner (no keystore found in this tree) | — |
| 3.1 | JVM tests — "66 total (54 new + 12 existing)" | PENDING — owner. **Count stale:** 106 counted (§7). Test file list in the row omits `CoachEngineTest` (40) | STALE-TEXT (count + file list) |
| 3.2 | Instrumented UI tests (13 UI) | PENDING — owner (14 incl. migration) | — |
| 3.3 | Migration test | BLOCKED — §5 | — |
| 3.4 | Manual-only UI-test items | PENDING — owner (see 9D) | — |
| 4.1–4.3 | Signing / AAB / signed smoke | BLOCKED/PENDING — owner | — |
| 5 | Migration prerequisite steps (verbatim) | BLOCKED. Folder names (`LifeQuestV31`) stale; procedure otherwise still correct; never hand-edit JSONs | STALE-TEXT (folder names only) |
| 6.1 | Console version-code history for 310 | BLOCKED — owner. Must now cover **310, 320, and 330** | STALE-TEXT (add 320/330) |
| 6.2 | Version-name decision (stay vs `1.0.0`) | BLOCKED — owner decision | — |
| 6.3 | Closed test (12 testers/14 days) | BLOCKED — owner/Console | — |
| 6.4 | Privacy policy hosted + linked | BLOCKED — owner (OWNER TODO open) | — |
| 6.5 | Data safety in Console | PENDING — owner must verify vs current form | — |
| 6.6 | App Content declarations | PENDING — owner | — |
| 6.7 | Store listing + real screenshots | PENDING — owner. Screenshot/icon copy referencing the V31 mark + `#07070B` is stale after §11 | STALE-TEXT (icon description) |
| 7.1 | Merged manifest audit | PENDING — owner (source manifest verified §2; merged manifest needs a real build) | — |
| 7.2 | `allowBackup=false` on device | PENDING — owner | — |
| 7.3 | Battery posture | "PASS in source" in checklist — source agrees (permission removed, truthful copy). Device copy check still pending | SOURCE-CLOSED / OPEN-DEVICE |
| 7.4 | Camera private-storage | "PASS in source" — source agrees (grep §8). Device check pending | SOURCE-CLOSED / OPEN-DEVICE |
| 7.5 | Log-leak sweep | "PASS (this slice)" — re-verified: `Log.` = 0 in this pass too | SOURCE-CLOSED (re-verified) |
| 8 | Device QA gate (88 rows) | All PENDING — see 9D | — |
| 9 | Release decision rule (a)–(f) | Not met: (a)(b)(c) unrun, (d) QA all pending, (e) owner actions open, (f) known issues remain | OPEN |

Checklist header version line ("310 / `31.0.0-v31`") is stale twice over
(320 as found, 330 after §11) — docs agent owns the refresh.

### 9D. `release/MANUAL_QA_MATRIX.md` (88 rows)

- Row count verified: **88 numbered rows**, every row `PENDING`, "Actual" and
  "Evidence" blank by design. **No row is closed by V32 source review or by
  this pass.** Group reconciliation (all OPEN-DEVICE):
  - §A Startup/onboarding/update (rows 1–9): gate, onboarding persist/skip,
    force-stop, populated V30→V31 update, DB upgrade counterpart — all
    pending. Note row 8/9 name V31 over V30; the current step is V33 over
    the installed base — docs agent should generalise the wording.
  - API/form-factor/font/TalkBack (rows 10–24): API 26/33+/35/36, compact/
    large/foldable/tablet, portrait/landscape, font 1.0–2.0, TalkBack,
    reduced-motion — all pending. V32 changes add new check surface: true-
    black canvas, filled components, heatmap Canvas hit-testing, chip
    semantics, Goals-chip clipping at 360dp + largest font.
  - Camera/evidence (rows 25–36): grant/deny/permanent-deny/cancel/retake/
    rotate/low-storage/no-camera/background/process-death, 30-day cleanup,
    DEAD manual delete — all pending (manual-only items 5/6).
  - Quest lifecycle (rows 37–48): transitions, edit/delete, on-time/late/
    recovery, recurring, delete cleanup, timezone/DST, clock change,
    restart, double-taps — all pending.
  - Store/wallet/ledger (rows 49–60): shelves, filters, "Browse all (129)",
    detail-first, purchase boundaries, double-tap buy, wallet states,
    Exchange/Season/Forge, ledger reconciliation, expiry/feedback,
    wishlist/concierge — all pending. Forge reconciliation (row 58) has
    new source evidence (9A#30) but still needs the device run.
  - Notifications (rows 61–75): permission flows, channel disable, quiet
    window, reboot, reschedule, force-stop, multiples, cold/warm/stale
    taps (manual-only item 8), hide-titles, Mark-done +5, test alert —
    all pending.
  - Robustness/release paths (rows 76–88): offline, app-switcher,
    interruption, process death, storage pressure, second update, wipe
    success/cancel/failure, back sweep, deletes, battery settings, DB-
    failure screen — all pending.
- Manual-only index (items 5/6/7/8) stands: camera hardware, permission
  dialogs, OS shade/PendingIntent, forced Room/prefs failure. Quest
  creation (create-only) is UI-tested, not manual-only.

### 9E. Data-safety / privacy / listing / iOS docs

| Doc | Reconciliation |
|---|---|
| `DATA_SAFETY_ANSWER_SHEET.md` (V31 draft) | Permission table matches current manifest (§2); dependency audit matches current `app/build.gradle.kts` (all versions re-read); grep claims re-verified (§8: INTERNET absent, no analytics/ads, no gallery, no destructive migration, `Log.` 0). Proposed answers remain *proposed* — owner must verify in Console vs current form + merged manifest after a real build. Photos/name on-device-only disclosure caveat still applies. No change needed from code slices; version label is V31 (docs agent owns) |
| `PRIVACY_POLICY_DRAFT.md` | Behaviour statements re-verified: local-only storage, 5 prefs files named correctly, `allowBackup=false`, CameraX private storage, COMPLETED 30-day auto-delete, DEAD manual-only, 11-step wipe, quiet-window/reminder semantics, no account/network. **Stale:** version `31.0.0-v31`/310 (twice); OWNER TODOs (name/email/URL/effective date) still open. No behaviour change in V32/V33-(a) requires new policy wording, except the icon artwork is irrelevant to the policy. Docs/owner action only |
| `PLAY_STORE_LISTING_DRAFT.md` | Claims re-verified true: 129 treats / 16 categories (§6), offline/no-account/no-ads, photo-proof private storage, 30-day cleanup, 4-step onboarding personalization. **Stale:** version `31.0.0-v31` (×3); feature-graphic/icon description (violet→pink orbit, white steps, gold star, `#07070B` bg) describes the **V31 mark, replaced in §11** — the graphic + monochrome check must be rebuilt from the V33 crest; screenshot plan otherwise still valid (captures must come from a real release build). Owner must count the 80-char short description before submitting (not counted here) |
| `IOS_READINESS_NOTE.md` (V31) | Still accurate: Android-only (Kotlin/Compose/Room/CameraX/WorkManager/adaptive icons), no iOS work started, port scope + App Store requirements unchanged. Title version label (V31) is the only staleness. No action for code slices; iOS remains a separate project, not a V33 item |

### 9F. `WHATS_NEW_V32.md` §7 open items + §8 Mac checklist (carried into V33)

| # | V32 open item | V33 baseline |
|---|---|---|
| 1 | No build/test/device run anywhere in V32 | Unchanged (§10) — OPEN-DEVICE |
| 2 | Migration test blocked (no schemas) | Unchanged (9A#2) — OPEN-DEVICE |
| 3 | Price-path duplication remains | Unchanged, still 5 recompute sites + 1 private duplicate (9A#23) — OPEN-SOURCE |
| 4 | Coach route gaps (no prefill, no reward deep-link) | Unchanged, by design — OPEN (product decision for a later version) |
| 5 | Chip/semantics + accessibility outstanding | Unchanged (9A#25) — OPEN-SOURCE + OPEN-DEVICE |
| 6 | Raw enum names in composite meta lines | Verified still present (e.g. `QuestCard` subtitle `field · difficulty · minutes`, Home next-up/timeline, Lost dead-history, QuestDetail hero, QuestBoard challenge line, Progress legend). Content-descriptions embedding `.name` left as keys | OPEN-SOURCE (follow-up: one shared pretty-label helper, or accept) |
| 7 | Goals 2-per-row clipping — measured, not device-verified | Unchanged: arithmetic only (~144dp chips at 360dp; "Growth" fits, "PERSONAL_GROWTH" would not; largest-font still tight). Device check in QA matrix rows 14/20–22 | OPEN-DEVICE |
| 8 | Release docs still say V31/8.11 | **Worse by one version:** docs say V31/8.11; tree is now 330/V33 with wrapper 8.11.1. Docs agent owns the refresh; code slices must not edit `release/` | OPEN (docs) |
| 9 | Wrapper jar still missing; `app/schemas/` absent | Unchanged — OPEN-DEVICE (owner) |
| 10 | First compile-check candidates (reading) | Carried verbatim (§8 last row) + V33 bitmap-wrapper check added | OPEN-DEVICE (Mac build) |
| 11 | Carried-forward V31 known issues | Reconciled item-by-item in 9A–9E above; Forge + Profile-save + heatmap + shimmer + seriesId + challenge-display items are now SOURCE-CLOSED with stale doc text; the rest remain open as stated | Mixed — see table |

Mac checklist (§8, 8 steps): none executed here. Step 1 must use
`8.11.1` (not the checklist's literal `8.11`); step 5 must check
**310, 320, and 330**; step 3 expects **106** JVM tests (not 66); step 7
QA matrix is 88 rows on real hardware incl. budget phone. All else stands.

## 10. Baseline toolchain attempt (verbatim, run once from the project root)

Command (run exactly once, 2026-10-27, before any V33 edit):

```
./gradlew --version
```

Result: **exit code 1. stdout: empty. stderr (verbatim, including the
leading blank line):**

```

ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation.

```

This is an **environment prerequisite failure, not a code failure**: no Java
is installed on this VM and no `gradle-wrapper.jar` exists in the tree, so
the hand-written `gradlew` script cannot start Gradle at all. It proves
nothing about the code either way, and it is consistent with the baseline
failures recorded in V31 (`RELEASE_CHECKLIST.md` §1.1) and V32. No wrapper
jar was generated (no Java here), no tool version was changed, and no output
was fabricated. The command was **not** re-run. The owner Mac step remains:
`gradle wrapper --gradle-version 8.11.1`, then `./gradlew --version` must
print Gradle **8.11.1**.

## 11. Slice (a) changes made in this pass (outcome record)

Baseline §§1–10 above describe the tree **as found** (320 / `32.0.0-v32`).
This section records what slice (a) itself changed. No other slice's work
is recorded here.

### 11.1 Version bump (Task 3)

| File | Exact edit |
|---|---|
| `app/build.gradle.kts:14–15` | `versionCode = 320` → `330`; `versionName = "32.0.0-v32"` → `"33.0.0-v33"` |
| `README.md:1` | Header → `# LifeQuest — Android V33 (33.0.0-v33, versionCode 330)` |
| `README.md:21,23` | Setup-step folder refs `LifeQuestV32` → `LifeQuestV33` (the actual folder name; historical `WHATS_NEW_V32.md` refs left alone) |
| `ROADMAP.md:3` | Current-state header → `V33 — Current state (33.0.0-v33, versionCode 330, DB v10, API 36, offline Android only)`. The header's body still describes the V32 content carried forward; the docs agent owns the V33 roadmap body in `WHATS_NEW_V33.md` / roadmap refresh |

Verified after the edit: no `32.0.0-v32` / `versionCode = 320` string
remains in `app/build.gradle.kts`, `README.md`, or `ROADMAP.md`. **Play
Console version-code history for 330 was NOT checked** (no Console access
here) and 330 must not be assumed safe on any track — owner action, now
covering 310, 320, and 330 (§9C 6.1). **Deliberately not changed:**
`SettingsScreen.kt:404` still reads "LifeQuest 32.0.0-v32" in the About
section — a Kotlin edit outside this slice's ownership (see §13). No other
file was edited for the bump; `gradle-wrapper.properties` (8.11.1),
`AndroidManifest.xml`, DB version, and all dependencies are untouched.

### 11.2 App-icon family (Task 4) — derivation

Source artwork (read-only, outside the tree):
`~/workspace/user/media_library/image/fb/fbf86045f554bf591b2cbc48417685184d666d58d527f6cabadd24cd751c928b.png`
(1665×1665 RGBA, fully opaque; gold shield/star/flag/banner crest on a
blue-violet rounded tile on a blue poster background). Read first with
`tools/v31_icon_render.py` (V31 vector rasteriser — **untouched**); the V33
derivation is the new preserved script `tools/v33_icon_render.py`, which
is deterministic and re-runnable (same inputs → same outputs; verified by
re-running it after the XML checks were added).

Method (full detail in the script header):
1. **Foreground (crest only):** crop (440,410)–(1225,1200), chosen from
   the measured warm/cream-pixel bbox (x 479–1185, y 447–1160) plus margin
   — star tip, banner swallow-tails, and shield base included; tile rim
   and poster excluded. Matted by colour distance to a bilinear
   background estimate from median corner samples, gated by a dilated
   warm/cream mask (gold/cream only — the tile is never warm), with
   cool/dark cast-shadow suppression and a 1px blur. Placed centred in
   the adaptive safe zone by bounding-circle fit (max opaque radius
   drives the scale, not the bounding box, so banner tips cannot clip).
   The whole square poster was **not** placed in the foreground.
2. **Background:** opaque bilinear gradient from four 11×11 median patch
   samples inside the tile: TL `#6AB9E0`, TR `#202B6B`, BL `#122F5E`,
   BR `#122A56`.
3. **Legacy PNGs:** foreground over background at 432px, V31 masks
   (rounded square 20% radius; round = inscribed circle), LANCZOS
   downscale to 48/72/96/144/192.
4. **Monochrome + notification:** hand-authored vectors (not raster
   copies). Monochrome = shield + star + banner bar, single `#000000`,
   max vertex radius 32.00dp. Notification = shield silhouette with a
   four-point star cutout (`evenOdd`), single `#FFFFFFFF`, 24dp.
5. **Splash:** mechanism unchanged — `themes.xml` still `#000000`
   background/icon-background with `@mipmap/ic_launcher` as the animated
   icon (comment updated to note the V33 mark). The regenerated mipmap
   PNGs are the splash artwork; no new splash drawable was added because
   nothing would reference it.
6. **In-app brand use:** onboarding already shows
   `R.drawable.ic_launcher_foreground` (56dp in a 72dp circle,
   `OnboardingScreen.kt:208`) — it now shows the new crest with **no code
   change**. Settings About is text-only; no brand Image was added there
   (Kotlin edit outside this slice — see §13). The brand artwork appears
   nowhere else; it was not plastered on any page.

Files produced/changed for the icon family (all under the existing
naming/reference conventions; manifest + `mipmap-anydpi` XMLs untouched):

| File | Content |
|---|---|
| `tools/v33_icon_render.py` (new) | Derivation + verification script (see §11.3) |
| `app/src/main/res/drawable-nodpi/ic_launcher_foreground_raster.png` (new) | 432×432 RGBA crest-only layer (83K) |
| `app/src/main/res/drawable-nodpi/ic_launcher_background_raster.png` (new) | 432×432 opaque sampled-gradient layer (43K) |
| `app/src/main/res/drawable/ic_launcher_foreground.xml` | `<bitmap>` wrapper → `@drawable/ic_launcher_foreground_raster` (`filter=true`) |
| `app/src/main/res/drawable/ic_launcher_background.xml` | `<bitmap>` wrapper → `@drawable/ic_launcher_background_raster` (`filter=true`) |
| `app/src/main/res/drawable/ic_launcher_monochrome.xml` | New single-colour shield/star/banner vector (same name/viewport) |
| `app/src/main/res/drawable/ic_notification.xml` | New simple shield/star-hole vector (same name/viewport) |
| `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` + `ic_launcher_round.png` | Regenerated composites, same names/sizes/masks (3.5K–37K each) |
| `app/src/main/res/values/themes.xml` | Comment only; splash values unchanged |

The V31 vector foreground/background XMLs are superseded (their geometry
is preserved in git-less history only via `tools/v31_icon_render.py` +
`AUDIT_V32.md`/`WHATS_NEW_V32.md` descriptions). No duplicate resource
names exist (raster layers use distinct `_raster` names in
`drawable-nodpi/`). Anatomy PNGs untouched.

### 11.3 Script verification output (verbatim summary — full run in the slice report)

The script asserts (exit non-zero on any failure) and passed on the
final run:

```
foreground: opaque_px 26193 / 186624 (frac 0.140), bbox (110,105)-(321,318),
  corner_alpha [0,0,0,0]
foreground max opaque radius from centre: 127.6px (limit 132px)
background: opaque_frac 1.0, bbox (0,0)-(431,431)
mdpi launcher 48x48 opaque_frac 0.946 / round 0.745; hdpi 72 / 0.956 / 0.761;
xhdpi 96 / 0.957 / 0.767; xxhdpi 144 / 0.961 / 0.774; xxxhdpi 192 / 0.962 / 0.777;
  every legacy PNG corner_alpha [0,0,0,0]; round < launcher opaque area at
  every density (asserted)
wrapper OK: ic_launcher_foreground.xml -> @drawable/ic_launcher_foreground_raster
wrapper OK: ic_launcher_background.xml -> @drawable/ic_launcher_background_raster
monochrome: 3 paths, single colour #000000, max vertex radius 32.00dp (limit 33dp)
notification: 1 path, white, evenOdd star cutout, 24dp viewport OK
adaptive XML OK: mipmap-anydpi-v26/ic_launcher.xml, .../ic_launcher_round.xml,
  mipmap-anydpi-v33/ic_launcher.xml (incl. monochrome reference)
VERIFICATION PASSED
```

Two script iterations are recorded honestly: (1) the first bilinear-only
matte failed — rim/vignette pixels poisoned the anchor (crest bbox
spanned the whole crop); fixed by adding the warm/cream gate + median
corner samples. (2) A legacy-corner assert sampled pixel (4,4), which
lies inside the rounded-square arc at 48px; fixed to sample the extreme
corners. Both fixes are in the preserved script. The pinhole-fill pass
found no interior holes (the small blue-grey marks visible on the flag /
banner are the artwork's own shading, confirmed against the source
image, not matte holes).

### 11.4 Preview-context review (from the assets, NOT device-verified)

Previews were generated by the script to `/tmp/v33_icon_previews/` (not
in the tree) and reviewed by reading the image files. **No device, launcher,
or emulator check exists** — every statement below is "reviewed from
assets" only, and the Mac/device checks in §9D/§9F still own the final word:

- **Circle:** crest complete (star, shield, flag, compass, banner all
  inside; banner swallow-tails clear of the edge) on both dark and light
  launcher backgrounds. Background gradient reads as one tile, no banding
  visible at preview size.
- **Squircle (30% radius approximation):** same — nothing clipped; the
  crest's safe-zone fit leaves margin on all sides.
- **Rounded square (20% radius, the shipped legacy mask):** same; crest
  centred, tile gradient fills the tile.
- **Themed monochrome (true vector rasterisation from the XML paths):**
  clean shield + star bump + banner-bar silhouette on both dark (white)
  and light (dark) grounds; no fine detail to vanish at small size.
- **Dark launcher / light launcher:** the icon is self-contained (opaque
  background layer), so it reads identically on both; the gold crest
  contrasts against the blue-violet tile in both contexts.
- **Splash on black:** launcher icon centred on `#000000` reads clearly;
  the crest is legible at splash size in the preview. Splash-to-first-
  frame handoff itself is still device-unverified (QA row 1/13).
- **Notification icon (rasterised at 240px from the vector):** white
  shield with a distinct star cutout; simple enough for 24dp use.
- **Not reviewed:** real launcher rendering (mask shapes vary by OEM),
  themed-icon tinting by the system, adaptive-icon parallax, or the
  onboarding brand Image at 56dp (same drawable, but Compose scaling is
  unrun). All are Mac/device checks.

### 11.5 Compile issues found by reading in slice-owned files

**None.** No Kotlin file was edited, so no Kotlin compile issue could be
introduced by this slice. The one new build-time risk this slice does
introduce is the `<bitmap>`-wrapper adaptive icon: `BitmapDrawable`
fills its bounds by default and scales the 432px layer to the 108dp
adaptive layer, and all references resolve to existing names (verified
by XML parsing in the script + reference greps), but **a real
`./gradlew` build + emulator/launcher check is required** to confirm
adaptive-icon, themed-icon, splash, and onboarding rendering. That check
is an owner/Mac action (§12). If the Mac build rejects the wrapper for
any reason, the fallback is a vector foreground — which would lose the
raster crest detail and must be decided by the coordinator, not
improvised.

## 12. File-by-file change plan for the V33 slices

This slice (a) completed: this audit (§§1–10 + §11 record), the version
bump, and the icon/splash assets. Later slices own everything else; the
plan below is derived from the open items in §9, not from a V33 brief
(no V33 brief beyond this slice's task was supplied to slice (a) —
coordinator to confirm slice scopes before later slices start).

### Slice (a) — done in this pass (see §11 for the outcome record)

| File | Change |
|---|---|
| `V33_AUDIT.md` (new) | This document |
| `app/build.gradle.kts` | versionCode 320→330, versionName `32.0.0-v32`→`33.0.0-v33` only |
| `README.md`, `ROADMAP.md` | Version strings only (see §11 for exact edits) |
| `tools/v33_icon_render.py` (new) | PIL derivation + verification for the V33 icon family (V31 script untouched) |
| `app/src/main/res/drawable/ic_launcher_foreground.xml` | Bitmap wrapper → new crest raster (name/reference unchanged) |
| `app/src/main/res/drawable/ic_launcher_background.xml` | Bitmap wrapper → new sampled tile-gradient raster (name/reference unchanged) |
| `app/src/main/res/drawable-nodpi/ic_launcher_foreground_raster.png` (new) | 432×432 crest-only foreground layer |
| `app/src/main/res/drawable-nodpi/ic_launcher_background_raster.png` (new) | 432×432 opaque sampled-gradient background layer |
| `app/src/main/res/drawable/ic_launcher_monochrome.xml` | New single-colour shield/star/banner silhouette (same name/viewport) |
| `app/src/main/res/drawable/ic_notification.xml` | New simple monochrome shield/star-hole icon (same name/viewport, separate from crest) |
| `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png`, `ic_launcher_round.png` | Regenerated composites from the new layers (same names/sizes/masks) |
| `app/src/main/res/values/themes.xml` | Comment only (V33 mark note); splash values unchanged (`#000000`, `@mipmap/ic_launcher`) |

**Explicitly untouched by slice (a):** every `.kt` file; both catalogue
JSONs; `AndroidManifest.xml`; `mipmap-anydpi-v26/v33` XMLs; all anatomy
PNGs; `gradle-wrapper.properties`; all `WHATS_NEW_V*.md`; all
`BUILD_FIX_*.md`; all `release/` docs; `tools/v31_icon_render.py`;
`tools/v32_scanner.py`.

### Candidate work for later slices (from §9 open items — coordinator to scope)

| Candidate | Files | Notes |
|---|---|---|
| Price-path unification (G.2/9A#23) | `Brain.kt` (delete `priceOfReward`), `HomeScreen.kt`, `QuestClearedScreen.kt`, `CoachEngine.kt` → `StoreEconomy.priceOf()` | Drift risk only; no user-visible change today; needs the 106-test run to prove no regression |
| Pretty labels for meta lines (9F#6) | `Components.kt` (`QuestCard` subtitle, `StatusChip`), `HomeScreen`, `LostScreen`, `QuestDetailScreen`, `QuestBoardScreen`, `ProgressScreen` | One shared helper for field/difficulty/status display labels; keep `.name` only in content-description keys where it is a key, not display text |
| Stale comments (9A#22) | `Models.kt` (demand comment), `RewardSeed.kt` (`seedIfEmpty` name), `StoreEconomy.kt` ("Outings" wording), `LedgerReconcile.kt` header (Forge gap), `PurchaseEngine.kt` Forge NOTE | Comments only; no behaviour. `LedgerReconcile` header is actively misleading now — fix promptly |
| Settings About version string (9B F-P2-10) | `SettingsScreen.kt:404` ("LifeQuest 32.0.0-v32") → `33.0.0-v33`; consider deriving from `BuildConfig` to stop this recurring staleness (product decision) | One string; do in the same slice that next touches Settings, or the docs/final slice — must not ship saying V32 |
| Chip/semantics remainder (9A#25) | Create difficulty/goal rows, Profile tools rows, QuestBoard timeline rows, Progress calendar cells, `StatusChip` | TalkBack pass required; semantics-before-clickable ordering must be verified on device, not guessed |
| Raw `AlertDialog` unification (follow-up, not a V32 claim) | `HomeScreen` (add/edit activity dialog), `CreateQuestScreen` (time picker), `StoreScreen` (success), `PurchasesScreen` (feedback) → shared `LQConfirmDialog`/sheet system | Behaviour verified unchanged in V32; visual unification only; Back/outside-tap must never commit |
| Release-docs refresh + `WHATS_NEW_V33.md` | `release/*` (docs agent owns), `WHATS_NEW_V33.md` (new, docs agent owns) | Must cover: version 330, wrapper 8.11.1, 106 tests, 310/320/330 Console check, V33 icon replacement (listing graphic + monochrome check), stale-text closures in 9A#21/24/26/28/30, Settings About string |
| Owner/Mac gate (no code slice) | Wrapper jar (8.11.1), clean build, 106 JVM + 14 instrumented tests, schema JSONs + migration test, Console history for 310/320/330, signing, privacy hosting, 88-row QA matrix | See `WHATS_NEW_V32.md` §8 as corrected in 9F |

### Standing constraints for every later slice (from the V32/V33 briefs)

No new dependencies; no behaviour/game-rule changes unless the brief
explicitly orders them; no Room changes (DB stays v10, no migration); no
route changes; no catalogue JSON edits; no `INTERNET` permission; anatomy
PNGs/geometry untouched; `screenGlow` stays deleted; compile lessons in
the task brief (padding overloads, per-symbol imports incl. extension
properties, no `cancelUniquePeriodicWork`, `DayOfWeek.values()`, functions
never `@Ignore`, top-level classes never qualified, count root causes).
Re-run `tools/v32_scanner.py` after span edits. Nothing unrun is PASS.

## 13. Unresolved issues for the coordinator (slice-a handoff)

1. **No build, test, or device run exists for V33 slice (a)** — same
   environment limits as every prior slice (§10). The bitmap-wrapper
   icon, the version bump, and every §9 SOURCE-CLOSED item still need
   the Mac build + device gate.
2. **Settings About string** (`SettingsScreen.kt:404`) still says
   "LifeQuest 32.0.0-v32" after the bump to 330. One-string fix, left
   for the slice that next owns Settings or the final/docs slice;
   consider deriving it from `BuildConfig` so it cannot go stale again.
3. **About brand Image not wired.** Onboarding shows the new crest
   already; Settings About has no brand Image. Wiring it is a small
   Kotlin UI edit (Image + imports) for a later slice if the coordinator
   wants the About use the brief allowed — it was not done here because
   this slice owns icon/splash resources, not Kotlin files.
4. **Bitmap-wrapper adaptive icon is unproven on a real build.** The
   references, XML well-formedness, and geometry are verified statically;
   launcher/themed/splash rendering must be confirmed on an emulator or
   device before release. Fallback (vector foreground) would lose the
   crest detail — coordinator decision if the build rejects it.
5. **No V33 brief beyond this slice's task was supplied to slice (a).**
   The §12 candidate plan is derived from §9 open items; the coordinator
   must confirm later slice scopes before they start, especially any
   slice that would touch engines, Room, routes, or `release/`.
6. **Nothing outside `~/workspace/lifequest/LifeQuestV33` was touched**
   by this slice except ephemeral previews in `/tmp/v33_icon_previews/`
   and reads of the (read-only) artwork source. No zip was created.

---

## 14. V33 completion record (final slice f, appended 2026-10-27 — baseline §§1–13 above were NOT rewritten)

**Scope of this section:** what slices (b)–(f) actually did after the
baseline, the final counted state of the tree, and the consolidated
open-issues list. Every figure below was re-counted or re-grepped by
the final slice; slice outcome summaries were verified against source
before being repeated here (one correction and one new finding resulted
— see §14.4). The §10 toolchain attempt remains verbatim and intact:
no build/test/device run happened in this environment at any point in
V33. Nothing in this section is marked PASS.

### 14.1 Per-slice outcomes (verified by reading source)

| Slice | Outcome (as verified) |
|---|---|
| (b) Lost/Recovery + anatomy | `core/ui/AnatomyState.kt` (HEALTHY/CAUTION/AT_RISK/LOST/PAUSED, TODAY counts only, pause→dead→pending-share precedence; pre-coloured static layers via `clipRect`, no tint); LostScreen 4 sections (Recover now earliest-deadline-first / read-only Lost / eligible-only tools / overview); always-visible Lost & Recovery cards in Quest History + Today; filter "Dead"→"Lost"; 21 `AnatomyStateTest` tests; stale-status-on-Lost refresh + colour-equality red default + kept-XP display (`taskXp − penaltyXp`) fixed. |
| (c) Engine + schema | `core/engine/LifeIntelligence.kt` (pure; AI React dedup/cooldowns + opt-in/quiet gate + generic text; check-in validation/trends ≥3-in-7-days; workload/capacity formula-as-data; goal planner, no feasibility %; 4 overload states; weekly review with defined denominators + separate check-in section; focus starter; local barrier classifier with clarifying fallback; hub contract); `CheckInEntity` + `CheckInDao` + `MIGRATION_10_11`, DB v11; `LifeIntelligencePrefs` (`li_` keys in `lifequest_v31_prefs`); `CheckInStore` (incl. `purgeAllCheckIns`); 87 `LifeIntelligenceTest` tests + 1 blocked migration test in `MigrationTest.kt` (the file holds 2 blocked tests total — see §14.2). Slice (c) reports `Models.kt`/`StoreEconomy.kt`/`PurchaseEngine.kt` byte-identical; no V32 tree was present here to re-diff, so that claim is reported, not independently verified. |
| (d) Hub/UI + onboarding | `feature/lifeintelligence/` (hub screen + `CheckInSheet` + `GoalPlannerSection` + `WeeklyReviewSection`) on NEW child route `intelligence` (bottom bar still 5; entries from Home, Progress, Coach sheet); onboarding 4→7 steps with save integrity preserved (Room `withTransaction` → prefs → `commit()` flag; skip-without-saving distinct); reminder-window question dropped, default preserved (`ReminderWindow.ANYTIME` mechanism intact); `FocusStarterSheet` + one `QuestDetailScreen` call site; hub cards route to Settings for opt-ins. Slice (d)'s "last 7 days" hardcode flag was FIXED by slice (f) (§14.3). |
| (e) Pages/motion/notifications | `Icons.kt` label helpers (`difficultyLabel`/`statusLabel`/`rarityLabel`); Settings Life Intelligence section (budget chips, windows field, AI React toggle + 1–3 frequency, check-in toggle + reminder toggle, delete-check-in-history with 2 confirms, wipe steps incl. check-in purge + LI prefs clear, About literal `33.0.0-v33` + brand image — closing audit §13 items 2–3); quiet-hours bypass toggle (`notif_quest_bypass_quiet`, default true = shipped behaviour); 2 new channels (`ai_react_prompts`, `checkin_reminders`) + React/CheckIn schedulers + workers with generic text + quiet deferral; deep links verified in source; Goals insert try/catch; Profile `BiometricStatus` aligned to `AnatomyState`; copy alignment ("Dead"→"Lost", pretty labels, engine-exact kept XP on Home/Lost). Slice (e)'s three flags were FIXED by slice (f) (§14.3), except the check-in 9:00 proposal and cold-start gap, which remain open (§14.4). |
| (f) Final reconciliations + gap tests + docs | Task A reconciliations (§14.3); Task B tests (§14.2); Task C docs (`WHATS_NEW_V33.md` new; this appendix; `release/` refresh; `README.md`/`ROADMAP.md` V33 truth). No zip created. |

### 14.2 Final counts (re-counted by the final slice)

| Item | Final V33 count |
|---|---|
| `.kt` files (whole tree) | **68** (52 main + 10 JVM test + 6 instrumented incl. `TestSetup`) |
| `composable(...)` routes | **17** (16 baseline + `intelligence`); bottom-bar destinations still **5** |
| Notification channels | **5** (`quest_reminders`, `daily_activities`, `streak_evening`, `ai_react_prompts`, `checkin_reminders`) |
| Room DB version / migrations | **v11**; migrations 1→11 all registered incl. `MIGRATION_10_11`; no destructive fallback |
| JVM unit tests (`@Test`) | **242** (214 pre-final-slice + 26 `IconsLabelTest` + 2 weekly-review window tests) |
| Instrumented tests (`@Test`) | **33** (`AppFlowUiTest` 9, `MigrationTest` 2 — both blocked, `StoreUiTest` 4, `QuietBypassDefaultTest` 1, `RouteSmokeTest` 17) |
| **Total `@Test`** | **275** (none run) |
| Catalogue recount | **129 rewards / 16 categories / 14 blank descriptions (same ids as V30) / 50 challenges / 0 duplicates** (recounted from the JSONs; JSONs untouched) |
| Version | **330 / `33.0.0-v33`**, compile/target SDK 36, minSdk 26; wrapper 8.11.1; no new dependencies |

**Correction to slice (c)'s summary:** it described "1 blocked migration
test". The file `MigrationTest.kt` holds **2** `@Test` functions
(`migrate9To10_...` and `migrate10To11_...`), both blocked on real schema
JSONs. Instrumented totals in all V33 docs use 33 (with 2 migration
tests), not the 14/15 figures that assumed one.

### 14.3 Final-slice reconciliations (Task A — all verified by reading first)

- **A1 Notification landings:** `Reminders.kt` React + CheckIn workers
  re-pointed from `"home"` to `"intelligence"`; `MainActivity.kt`
  pending-route handler gained an `else if (target == "intelligence")`
  branch (`launchSingleTop` + `popUpTo("home")`, Back → Today).
  Unrecognised routes and missing quests still fall back to Today. The
  Reminders-only change would NOT have worked: the old handler forced
  every non-quest route to Today.
- **A2 Copy alignment (display only, zero formula change):** 5 "about
  70%" strings → "about two-thirds" (`Brain.kt` ×3, `CoachEngine.kt`
  ×1, `LifeIntelligence.kt` ×1); `Brain.kt` "dead quests" → "lost
  quests". One `CoachEngineTest` assertion updated to the new wording.
  Zero "70%" display strings remain in main source.
- **A3 Stale comments (comment only):** `LedgerReconcile.kt` (Forge gap
  closed — `StoreScreen` calls `PurchaseEngine.forgeShield`, which
  writes the ledger row; −150 only for pre-fix forges), `Models.kt`
  (static-pricing reality: every `rewardPrice` caller passes 0),
  `RewardSeed.kt` (`seedIfEmpty` name historical; behaviour is top-up +
  purge), `StoreEconomy.kt` ("Outings" is a real 9-reward category),
  plus the adjacent stale `PurchaseEngine.kt` Forge NOTE and the
  Home/LostScreen "70%" comments. All verified by reading the wiring
  first. This closes audit §9A#22 and §9A#30's stale-text limbs and
  §9B F-P2-02 as a comments matter (behaviour was already closed).
- **A4 Weekly-review window wording:** `buildReviewRecommendations`
  now takes `windowDays` from the report input; the 30-day view says
  "last 30 days". One call site, updated consistently; 7-day wording
  unchanged. This was mechanical (private helper, single caller), so
  it was done rather than left as a known issue.
- **Scanner after all Task A + B edits:** `tools/v32_scanner.py` over
  `app/src` — **68 files OK, 0 unbalanced, totals `()=0 {}=0 []=0`,
  exit 0.**

### 14.4 Consolidated open issues (V33 final — replaces §9/§12/§13 as the current list; baseline findings not repeated here stay as stated in §9)

1. **No build/test/device run in V33** (any slice). Mac checklist in
   `WHATS_NEW_V33.md` §8 is the gate. Bitmap-wrapper adaptive icon
   unproven on a real build (§11.5 risk stands).
2. **Migration tests blocked** (2 tests): no `app/schemas/`, no
   `androidTest/assets/`; real 9/10/11.json needed. Never hand-write.
3. **Console/owner blockers:** version-code history for 310/320/330
   UNCHECKED; privacy-policy URL + owner identity TODO; closed-test
   requirement if applicable; **Health apps declaration — OWNER
   CONFIRMATION REQUIRED** (research §6: check-in plausibly triggers
   it; disclaimer ≠ declaration; no legal claim made).
4. **React notification worker never enqueued (NEW finding, final
   slice, grep-verified):** `ReactNotificationScheduler.enqueueIfAllowed`
   has no production call site and `BootReceiver` does not re-arm it, so
   no reaction notification can fire despite the channel/worker/gate/
   landing existing. Follow-up wiring decision required; not improvised
   unrun. Check-in reminders do not have this gap.
5. **4-step onboarding flow test stale:** `AppFlowUiTest.onboarding_answersPersistAndWindowMapsToQuietComplement`
   describes the old 4-step flow + dropped reminder-window question;
   left as written with a staleness note; expected to fail until
   rewritten for 7 steps on the Mac. (`TestSetup.launchFresh` wait
   string fixed mechanically to "Step 1 of 7".)
6. **`cleared/{questId}` has no instrumented test** (camera-evidence
   completion only; manual QA). Lost/Recovery sorting + kept-XP helpers
   untested (inside a composable; no refactor done). Quiet-bypass
   deferral decision has no pure function to unit-test (pure
   quiet-window/gate logic already covered; stored default covered
   instrumented).
7. **Proposals, not decisions:** check-in reminder 9:00 default;
   cold-start scheduling is boot/toggle only for check-ins.
8. **Carried source gaps (unchanged):** price-path duplication (drift
   risk only); coach route gaps (by design); chip/semantics remainder +
   TalkBack unverified; composite meta-line raw enum names (narrowed by
   the new label helpers); Goals chip clipping measured-not-verified;
   3 raw `AlertDialog` spots; `CascadeEntrance`/`holographicShimmer`
   dead/gated APIs kept deliberately.
9. **Carried device/owner gaps (unchanged):** R8/minify, splash
   handoff, API-36 edge-to-edge, camera matrix, notification
   timing/reboot/OEM behaviour, Store open time unmeasured, 88-row QA
   matrix + V33 appendix all PENDING/NOT RUN, signing/build/artifact
   status blocked on the §10 environment failure, P2 backlog
   (export/import, widgets, calendar, routine overview, decorative
   variants).
10. **Stale-text closures achieved in V33 docs:** §9A#21 (Profile save),
    #24 (heatmap), #26 (shimmer), #28 (seriesId), #30 (Forge) behaviours
    were already SOURCE-CLOSED; `release/KNOWN_ISSUES.md` is rewritten
    in this pass to reflect that. §9B F-P2-10 (Settings About string)
    is closed in source (`33.0.0-v33` + brand image). §9C/§9D staleness
    (Gradle 8.11→8.11.1, counts, folder names, V31 version labels) is
    fixed in the `release/` refresh in this pass; Console/device items
    in §9C/§9D remain PENDING/BLOCKED as stated there.
