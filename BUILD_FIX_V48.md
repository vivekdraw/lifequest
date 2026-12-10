# BUILD_FIX_V48 — Mac build failure, 40 errors, 2 root causes

- Version: **48.0.0-v48, versionCode 480, DB v13 unchanged** (same as V48).
- Mac build of V48 failed 2026-10-31 14:54 IST with 40 errors, all in
  `:app:compileDebugKotlin`: QuestBoardScreen.kt 4, PurchasesScreen.kt 18,
  StoreScreen.kt 18. (No ksp error this time; the "Minor Gradle Version
  Available" notice is ignorable noise, as before.)

## Root cause 1 — QuestBoardScreen.kt (4 errors): nullable Saver

The V48 F-20 slice added a custom saver for the nullable date filter:

```kotlin
private val NullableLocalDateSaver = Saver<LocalDate?, Long?>(...)
```

`Saver<T, Saveable>` requires BOTH type arguments to be non-null
(`T : Any`, `Saveable : Any`). `LocalDate?` and `Long?` break the bound,
hence "Type argument is not within its bounds: should be subtype of
'kotlin.Any'" plus the three Saver argument mismatches at the
`rememberSaveable(stateSaver = ...)` call site. The other custom savers
in the tree (RepeatDaysSaver, LongSetSaver, LocalDateSaver, ForgeRowsSaver,
…) all use non-null type arguments, which is why only this file failed.

Fix: delete the saver and its import; store the epoch day as `Long?`
(default-saveable — the tree already saves `Long?` elsewhere) and derive
the date from it:

```kotlin
var selectedDayEpoch by rememberSaveable { mutableStateOf<Long?>(null) }
val selectedDay: LocalDate? = selectedDayEpoch?.let { LocalDate.ofEpochDay(it) }
```

The four assignments became epoch assignments
(`selectedDayEpoch = today.toEpochDay()`, `… = if (isSel) null else
day.toEpochDay()`, `… = null` × 2). All reads of `selectedDay` are
unchanged.

## Root cause 2 — StoreScreen.kt + PurchasesScreen.kt (36 errors): custom get()/set() on LOCAL variables

The V48 F-20 slice added "id-backed accessors" inside the composable
function bodies, e.g.:

```kotlin
var confirmFor: PurchaseEntity?
    get() = confirmForId?.let { id -> purchases.firstOrNull { it.id == id } }
    set(value) { confirmForId = value?.id }
```

Local variables in Kotlin CANNOT have custom accessors — getters and
setters exist only on properties (member / top-level). Inside a function
body the compiler reads `get()` / `set(value)` as calls to functions
named `get` / `set`, hence "Unresolved reference 'get'" / "'set'" /
"'value'" plus "Variable expected" at each declaration, and "Variable
'…' must be initialized" at every use site (the declaration has neither
an initializer nor a delegate). 6 accessor properties × ~6 errors each =
36 errors. (The two `get()` hits in LifeIntelligence.kt / ChronoQuarters.kt
are member properties and are legal — untouched.)

Fix: replace each accessor with a plain derived `val` (recomputed each
composition from the saved id) and rewrite every assignment to set the
saved id instead:

```kotlin
var confirmForId by rememberSaveable { mutableStateOf<Long?>(null) }
val confirmFor: PurchaseEntity? = confirmForId?.let { id -> purchases.firstOrNull { it.id == id } }
// assignments: confirmFor = p  →  confirmForId = p.id
//              confirmFor = null  →  confirmForId = null
```

Applied to all 6 accessors (Purchases: confirmFor / detailFor /
feedbackFor; Store: detailReward / confirmReward / boughtReward) and all
22 assignment sites. Two behaviour notes, both verified equivalent:
- `feedbackFor = target.copy(redeemedAt = res.at)` became
  `feedbackForId = target.id`: the copy carries the same id, and
  `markEnjoyed` already wrote `redeemedAt` to the database, so the
  observed purchases list re-emits the updated entity; the feedback
  dialog only reads id / rating / funScore / again / worth, none of which
  `markEnjoyed` changes.
- Reads (`confirmFor?.let`, `val dr = detailReward`, …) are unchanged —
  the derived vals have the same names and types.

## Fix summary (3 files, 33 replacements)

- `feature/questboard/QuestBoardScreen.kt` — saver + import deleted,
  epoch-Long state + derived val, 4 assignments converted.
- `feature/store/PurchasesScreen.kt` — 3 accessors → derived vals,
  12 assignments → id assignments.
- `feature/store/StoreScreen.kt` — 3 accessors → derived vals,
  10 assignments → id assignments.

No behaviour change beyond the fix itself: rotation state still survives
exactly as V48 intended (ids saved, entities re-derived from the observed
lists). No other file differs from V48.

## Verification (here, no Java/Android SDK on this VM)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`): 0 unbalanced
  on 99 files.
- `NullableLocalDateSaver`: 0 references tree-wide. Custom `get()` /
  `set(value)` on locals: 0 in Store/QuestBoard. Remaining bare
  assignments to the 7 names: 0 (all go through the `…Id` state).
- Version still 480 / 48.0.0-v48, DB v13.
- NOT compiled/tested here — Mac rebuild required; do not call it passing.

## How to install

Replace the LifeQuestV48 folder with this one and rebuild. Do NOT
uninstall the app (local data must survive). Ignore the "Minor Gradle
Version Available" notice — it is not an error.
