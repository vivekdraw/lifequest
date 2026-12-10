# BUILD_FIX_V33.md — LifeQuest V33 build fix (same version 330 / 33.0.0-v33)

The user's Mac build of LifeQuestV33 failed with **6 errors**
(`:app:compileDebugKotlin`) in 3 files. This round corrects all 6.
**Nothing was compiled here** (this machine has no Java/Android SDK), so
every fix below is "fixed by reading — needs a Mac build to confirm."

No version bump, no migration, no behaviour / game-rule / price /
visual change. DB stays v11. Wrapper stays Gradle 8.11.1.
Version stays versionCode 330 / versionName 33.0.0-v33.

## Root cause #1 — missing `darkenFill` import (2 errors)

**Evidence.** `feature/home/HomeScreen.kt` used `darkenFill(...)` at
lines 463 and 1021 (filled badge fills) with no import. `darkenFill`
is a top-level function in `com.lifequest.app.core.ui` (Theme.kt:77).
Every other file that uses it imports it
(`import com.lifequest.app.core.ui.darkenFill`); HomeScreen imported
30+ other `core.ui` symbols but not this one.

**Fix.** Added `import com.lifequest.app.core.ui.darkenFill` to
HomeScreen.kt (after the `contrastOn` import, in import order).
No code line changed.

## Root cause #2 — `Formulas` imported from the wrong package (4 errors)

**Evidence.** Two files imported a path that does not exist:

- `feature/lifeintelligence/LifeIntelligenceHubScreen.kt:35`
- `feature/quest/FocusStarterSheet.kt:29`

both had `import com.lifequest.app.core.engine.Formulas`.
`Formulas` is declared exactly once in the tree, as a top-level
object in the **model** package (`core/model/Models.kt:15`), and
there is no `Formulas` under `core/engine/`. The 15 other files that
use it all import `com.lifequest.app.core.model.Formulas`. Each bad
import produced 2 errors: the import line itself plus the one
`Formulas.levelForXp(...)` usage site in the file — exactly the 2
errors shown under each file's node in Build Output.

**Fix.** Changed both import lines to
`import com.lifequest.app.core.model.Formulas`. No code line changed.
A tree-wide sweep confirms zero remaining
`core.engine.Formulas` imports.

The two files were read completely (Hub 1335 lines, Focus 477 lines)
and every other reference was checked against its declaration
(engine APIs, DAO methods, component signatures and named arguments,
data-class fields, enum entries, scope rules). No other determinate
error was found in either file; nothing else was changed.

## Verification (static only)

- String-aware scanner (`tools/v32_scanner.py`): 68 files,
  0 unbalanced, `()=0 {}=0 []=0`.
- Greps: `core.engine.Formulas` 0; `darkenFill` resolves in all 11
  using files; INTERNET permission 0 (comment only); `Log.` 0 in
  main source; DB still v11; version still 330.

## Durable lesson

When a name is unresolved, checking that the name EXISTS is not
enough — check the import PATH. `Formulas` existed, but two files
imported it from `core.engine` where it was never declared, while
every other file used `core.model`. Compare a suspect import against
how the rest of the tree imports the same name before touching code.
