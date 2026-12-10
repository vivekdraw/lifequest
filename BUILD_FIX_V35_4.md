# BUILD_FIX_V35_4 — 7 build errors, 2 root causes

Build errors (user screenshot, 2026-10-29): 7 errors in
`:app:compileDebugKotlin`, in the Phase 3 files.

Root cause 1 — 4 errors, `OnboardingScreen.kt:7/733/735`:
"Unresolved reference 'animateColorAsState'" at the import line,
plus two "Cannot infer type" cascades at the dot-colour call site.
The file imported `animateColorAsState` from
`androidx.compose.animation.core`. It lives in
`androidx.compose.animation` (proven by Components.kt,
AmbientBackground.kt, and LifeQuestIllustrations.kt, which import
it from there and compile). `animateDpAsState` genuinely lives in
`.core` (Components.kt proves it) and was left alone. Fix: one
import line corrected; the dot animation code is unchanged.

Root cause 2 — 3 errors, `RewardDetail.kt:242/251/252`:
The Slice C entrance called `AnimatedVisibility` directly inside
the `ModalBottomSheet` content, where a `ColumnScope` receiver is
in scope. Overload resolution failed on the call (the compiler
quoted the `ColumnScope.AnimatedVisibility` candidate), and the
two "@Composable invocations" errors at the Column /
rememberScrollState lines were cascades of that one failure —
the trailing lambda was no longer recognised as composable.
RewardDetail is the only AnimatedVisibility call site in the
tree with a ColumnScope receiver; every other site compiles.
Fix: the entrance is hoisted into a small private `SheetEntrance`
composable with no ColumnScope receiver, so only the top-level
overload applies. Its enter/exit shape matches the proven
HubBentoTile pattern (EnterTransition.None / ExitTransition.None
under reduced motion, expand+fade / shrink+fade otherwise, no
label arguments). The sheet call site keeps the same flag, the
same content, and the same brace structure; no behaviour change
beyond the reduced-motion branch now using None instead of an
instant fade (same visible result). A KDoc on SheetEntrance
records why it exists, so the call is never inlined back into
the sheet. New imports: EnterTransition, ExitTransition,
shrinkVertically, fadeOut.

Verified: balance scanner 0/0; no direct AnimatedVisibility
remains in the sheet body; all new imports used. Same version
35.0.0-v35 / versionCode 350, DB 13. The Gradle-version notice
in the screenshot is not an error — do not upgrade Gradle.
