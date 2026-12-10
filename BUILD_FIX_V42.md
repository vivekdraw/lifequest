# Build fix — LifeQuest V42-FIXED (same version 42.0.0-v42, versionCode 420, DB v13)

## The error (1 error, `:app:compileDebugKotlin`)

`FocusRoomScreen.kt` — "None of the following candidates is applicable: fun Text(text: AnnotatedString, …) / fun Text(text: String, …)".

## Root cause (1 root cause, 1 error)

The V42 tabular-figures change passed `fontFeatureSettings = "tnum"` directly to `Text()` at the 44sp Focus Room timer. `Text()` has NO `fontFeatureSettings` parameter in this Compose version (BOM 2024.09.00 / Compose 1.7.2). `fontFeatureSettings` lives on `TextStyle` / `SpanStyle` only. The other three V42 tnum sites already used the correct pattern (`style.copy(fontFeatureSettings = "tnum")`) and compiled — the compiler's single error proves it.

## The fix (1 file, 2 hunks)

`app/src/main/java/com/lifequest/app/feature/focus/FocusRoomScreen.kt` only:
1. Added `import androidx.compose.ui.text.TextStyle`.
2. Replaced `fontFeatureSettings = "tnum"` with `style = TextStyle(fontFeatureSettings = "tnum")`. The explicit `fontSize = 44.sp` / `fontWeight = FontWeight.ExtraBold` arguments still win over the style's defaults, so the timer looks identical.

No version, database, palette, motion, or behaviour change. Nothing else was edited.

## Verification (here, no SDK/Java on this VM)

- String-aware scanner `tools/v32_scanner.py`: 0/0 on 99 files.
- All 4 `fontFeatureSettings` sites in the tree are now style-based (grep-verified).
- `getStateFlow` = 0. Version 420 / 42.0.0-v42 unchanged.
- `./gradlew` was NOT run here (no JVM/SDK on this VM) — the user rebuilds on the Mac.

## Mac steps

Replace the `LifeQuestV42` folder with this zip's folder and rebuild (hammer icon). Do NOT uninstall the app — your data must survive. If red errors remain, send a photo of the file names + first error lines.
