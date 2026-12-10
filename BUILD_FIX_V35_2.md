# BUILD_FIX_V35_2 — 5 build errors, 2 root causes

Build errors (user screenshot, 2026-10-28): 5 errors in
`:app:compileDebugKotlin`, all in the Phase 2 hub files.

Root cause 1 — 4 errors, `HubBentoTile.kt:145/146/149/150`:
"No parameter with name 'label' found." In this Compose version
(BOM 2024.09.00, animation 1.7.2) the enter/exit factories
`expandVertically`, `shrinkVertically`, `fadeIn`, and `fadeOut`
take NO `label` parameter (labels on these factories arrived in a
later Compose version). The Phase 2 code passed `label = ...` to
all four, as the spec's "always include label" standard asked.
Fix: all four `label` arguments removed; the tween specs and the
`+` combinations are unchanged, so the fold animation behaves
exactly as before, only without inspector labels. (The
`rememberInfiniteTransition` / `animateFloat` labels elsewhere
are a different API and are unaffected.)

Root cause 2 — 1 error, `LifePulseOrb.kt:236`:
"Unresolved reference 'clipPath'." The wave drawing clips to the
orb disc with `clipPath(clip) { ... }`, but the file imported only
`drawscope.Stroke` — `clipPath` needs its own import, exactly like
the `clipRect` import Components.kt and HomeScreen.kt already
carry. Fix: added
`import androidx.compose.ui.graphics.drawscope.clipPath` beside
the Stroke import. No drawing code changed.

Verified: no `label =` remains in HubBentoTile.kt; the clipPath
import is present; balance scanner 0/0. Same version 35.0.0-v35 /
versionCode 350, DB 13. The Gradle-version notice in the
screenshot is not an error — do not upgrade Gradle for it.
