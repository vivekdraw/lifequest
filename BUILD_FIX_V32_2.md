# BUILD_FIX_V32_2.md — LifeQuest V32 build fix, round 2 (same version 320 / 32.0.0-v32)

The user's Mac rebuild of LifeQuestV32-FIXED failed with **13 errors**
(`:app:compileDebugKotlin`), down from 76. This round corrects all 13.
**Nothing was compiled here** (this machine has no Java/Android SDK), so
every fix below is "fixed by reading — needs a Mac build to confirm."

No version bump, no migration, no behaviour / game-rule / price /
visual change. DB stays v10. Wrapper stays Gradle 8.11.1.
Version stays versionCode 320 / versionName 32.0.0-v32.

## Root cause #1 — missing `role` semantics-property import (10 errors)

**Evidence.** Ten lines use the semantics `role` property inside
`.semantics { ... }` blocks:

- `core/ui/Components.kt`: 1297, 1332, 1367, 1415 (`this.role = Role.Button`)
- `feature/profile/SettingsScreen.kt`: 676 (`this.role = Role.Button`)
- `feature/quest/CreateQuestScreen.kt`: 361, 417 (`this.role = Role.Button`)
- `feature/questboard/QuestBoardScreen.kt`: 317, 432 (`this.role = Role.Button`)
- `feature/questdetail/QuestDetailScreen.kt`: 285 (`this.role = Role.Checkbox`)

All five files already imported the `Role` **class**
(`import androidx.compose.ui.semantics.Role`) and the `semantics`
extension, which is why the neighbouring `stateDescription` lines
compiled. But `role` is an **extension property** on
`SemanticsPropertyReceiver`, and Kotlin requires extension properties
to be imported by their own name — importing the class is not enough.
The missing import is `import androidx.compose.ui.semantics.role`
(the same import Material 3's own components use).

**Fix.** Added `import androidx.compose.ui.semantics.role` to all five
files, in import order next to the other `androidx.compose.ui.semantics`
imports. No code line changed.

**Not a bug (checked).** `LostScreen.kt` and `ProfileScreen.kt` also
mention `Role` but only as the named argument `clickable(role =
Role.Button)`, which needs only the `Role` class import they already
have. They were left untouched, and the compiler reported no errors
there.

## Root cause #2 — missing `Icons` import (3 errors)

**Evidence.** `feature/store/PurchasesScreen.kt`: 169, 220, 440 use
`Icons.Filled.WarningAmber`, `Icons.Filled.Storefront`, and
`Icons.Filled.CheckCircle`. The file already imported the three
`filled.*` icon properties but never imported the `Icons` object
itself, so `Icons` was unresolved.

**Fix.** Added `import androidx.compose.material.icons.Icons` above
the `filled.*` imports in `PurchasesScreen.kt`. No code line changed.

## Verification (static only)

- String-aware scanner (`tools/v32_scanner.py`): 54 files,
  0 unbalanced, `()=0 {}=0 []=0`.
- Tree-wide sweep after the fix: every file using `Role.` inside a
  semantics block now has the `role` import; every file using `Icons.`
  now has the `Icons` import; no other file uses either pattern
  without its import.
- Greps: `screenGlow` 0, `Log.` 0 in main source, no new
  dependencies, DB still v10, wrapper still 8.11.1, version still 320.

## Durable lesson

Importing a class does not import an extension property of the same
name. `Role` (the class) and `role` (the semantics property) are two
separate imports. When a chip/semantics block reports "Unresolved
reference 'role'" while `Role` is imported, check for the missing
`import androidx.compose.ui.semantics.role` first — one line per file
fixes every occurrence.
