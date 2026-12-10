# LifeQuest V43 — Phase 1 ONLY: One Look Everywhere

- Version: **43.0.0-v43, versionCode 430** (version x 10 rule)
- Baseline: LifeQuestV42, verified byte-identical to `LifeQuest-Android-V42-FIXED.zip` (289 entries, `diff -r` = 0) before copying. LifeQuestV42, V41 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- No new dependencies, no INTERNET permission (manifest still only notes "No INTERNET permission"), no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build + phone checks required; do not call it passing.

## Change 1 — Dark default app-wide

- `app/src/main/java/com/lifequest/app/core/ui/ThemePrefs.kt` — default `Mode.LIGHT` -> `Mode.DARK` in all three places: `getString(KEY_MODE, Mode.DARK.name)` (line 42), the `?: Mode.DARK.name` fallback (line 42), and the `catch` fallback `Mode.DARK` (line 44). KDoc updated (default DARK; fresh install sees Matiks Obsidian first).
  - Existing installs with a stored `"LIGHT"` value keep LIGHT — only the default (no stored value / unknown value) changed. `setMode` is unchanged.
  - Settings toggle verified untouched and still working: `SettingsScreen.kt:237` still calls `ThemePrefs.setMode(ctx, if (it) Mode.DARK else Mode.LIGHT)`.
- `app/src/main/java/com/lifequest/app/MainActivity.kt` — comment only (lines ~258-261): the stale "themes.xml stays as-is (the splash is always the daylight canvas…)" note replaced with a V43 note. **No logic change**: the onCreate bars block (line 263, `initialThemeMode = ThemePrefs.getMode(this)`) was already mode-driven, so a fresh install now gets dark `LQColors.Canvas` bars with `isAppearanceLightStatusBars/NavigationBars = false` and no light flash. No real light-flash path was found.
- `app/src/main/java/com/lifequest/app/core/ui/Theme.kt` — **untouched**. V42 Matiks Night ramp (canvas #0B0E14, surface #151A24, border #262F40, Green #00E676, Gold #FFD600, Red #FF3D57, Indigo #6C5CE7 -> Cyan #00D2FF) and Day Sunlit Alabaster stay verbatim, token names unchanged.

## Change 2 — Splash to Obsidian

- `app/src/main/res/values/themes.xml` — `windowSplashScreenBackground` and `windowSplashScreenIconBackgroundColor`: `#FAF8F5` -> `#0B0E14` (lines 11, 13). Icon `@mipmap/ic_launcher` unchanged. V43 comment added (line 5); the V36 historical comment was also edited to drop its `#FAF8F5` literal so the file contains zero `#FAF8F5` (coordinator edit).

## Change 3a — Two card primitives: GlassBentoCard is hero-only

Rule: GlassBentoCard only for the single Hero card per screen (diagonal neon border = hero treatment). Every other card is LQFilledCard (static grouping) or TactileCard (tappable). Only the shell changed — no card's content, layout order, navigation, text, prices, or formulas changed. LQFilledCard pads 16dp internally, same as GlassBentoCard, so no padding fix-ups were needed. Accent params were dropped on conversion (LQFilledCard has no accent param). Modifier chains (incl. `staggeredEntrance`, `weight(1f)`) preserved.

**Correction to the brief's count:** the brief said "46 uses across 19 files", but that grep only matched `GlassBentoCard(`. The real V42 total was **60 call sites across 22 files**: 11 sites were written bare as `GlassBentoCard {` (FocusStarterSheet 4, Onboarding 2, Camera 2, Forge 3) and QuestDetail/Profile had extra sites beyond the brief's line lists. All 60 were audited: **48 converted, 12 kept as heroes**. A fifth slice (E) was spawned to close the gap; nothing was left unaudited.

### Heroes kept (12)

| Screen / file | Line | Hero card |
|---|---|---|
| Home — `core/ui/MascotHabitat.kt` | 286 | Mascot stage (skybox, bubbles, aura rings, figure; `moodAccent` border) |
| QuestDetail — `feature/questdetail/QuestDetailScreen.kt` | 232 | Quest header (`heroCol`): name + status + field/difficulty |
| Cleared — `feature/cleared/QuestClearedScreen.kt` | 360 | Awards card (XP/coins revealed; positioning/graphicsLayer untouched) |
| Goals — `feature/goals/GoalsScreen.kt` | 119 | Boost explainer (gold rule strip, staggeredEntrance 0) |
| Profile — `feature/profile/ProfileScreen.kt` | 241 | Header (avatar + name + level/XP + coins/streak) |
| FieldDetail — `feature/field/FieldDetailScreen.kt` | 196 | Field panel (icon + ability score + progress, field colour) |
| CharacterSheet — `feature/character/CharacterSheetScreen.kt` | 173 | Header (avatar + name + level/XP + progress) |
| Trophies — `feature/trophies/TrophiesScreen.kt` | 213 | Summary panel ("N / M earned", gold progress bar) |
| Life Intelligence hub — `feature/lifeintelligence/LifeIntelligenceHubScreen.kt` | 312 | LifePulseOrb + headline panel ("the hero" per its own comment) |
| Focus starter sheet — `feature/quest/FocusStarterSheet.kt` | 134 | "First physical action" (the sheet's whole point) |
| Onboarding — `feature/onboarding/OnboardingScreen.kt` | 657 | Step-6 answers summary (final review step's focal card) |
| Forge — `feature/forge/ForgeScreen.kt` | 206 | "Your goal" input (the screen's primary purpose) |

### Converted (48: 46 -> LQFilledCard, 2 -> TactileCard)

- StoreScreen (3): Economy header -> **TactileCard** (had onClick toggling `economyOpen`; content wrapped in `Column(Modifier.fillMaxWidth())`, inner `weight(1f)` is RowScope so it moved cleanly); Exchange card -> LQFilledCard; Aegis Shield Forge card -> LQFilledCard. No hero (the treat grid, already TactileCard tiles, is the screen's main feature).
- PurchasesScreen (3): Quick actions, Recent activity ledger, "Your taste" -> LQFilledCard. No hero (voucher wallet list is the main feature).
- RewardDetail (2): "After buying" facts, Voucher facts -> LQFilledCard. No hero (the ticket/flip card is the hero, not a Glass site).
- ProgressScreen (2): Streak card, Daily goal card -> LQFilledCard. No hero (top XP/level panels are already LQFilledCard RAISED).
- QuestBoardScreen (1): Lost & recovery summary -> **TactileCard** (had `onClick = { nav.navigate("lost") }`, same Column wrap). No hero (quest list is the main feature).
- QuestDetail (5 more): Details, Notes, Steps, "How proof works", COMPLETED result card -> LQFilledCard.
- QuestCleared (2 more): Buff breakdown, Finale card -> LQFilledCard.
- Goals (2 more): Create-goal form, GoalCard -> LQFilledCard.
- LostScreen (9): Recover-now empty state, Recover-now pending list, Lost empty state, Lost history, challenge message banner, Aegis Shield, Challenges, Recovery overview, Last 7 days -> LQFilledCard. No hero (top "comeback" panel is a plain Box).
- ChallengesScreen (3): message banner, per-challenge owed card, Cleared list -> LQFilledCard. No hero.
- ProfileScreen (5 more): Rank ladder, Roadmap tiles, Notifications explainer, Tools list, Difficulty unlocks (line ~635, an extra site found in-file beyond the brief's list) -> LQFilledCard.
- CharacterSheet (1 more): Quest totals -> LQFilledCard.
- ReflectionScreen (1): per-entry card -> LQFilledCard, **deliberately not TactileCard**: tap-to-edit lives on an inner Column clickable covering only the date/text area; a TactileCard onClick would have made the whole card (including the Edit/Delete row) an edit trigger.
- HubBentoTile (1): repeated expandable tile -> LQFilledCard, **deliberately not TactileCard**: the tile has two press handlers (header toggle + collapsed-only "Deep Insight" chip); a TactileCard onClick would fire on taps in the inert expanded body and collapse the tile. Both inner clickables preserved bit-identically; the `accent` param stays (still used for icon fill/tint inside).
- FocusStarterSheet (3 more): Starter blocks, barrier question, barrier result -> LQFilledCard.
- Onboarding (1 more): step-5 check-in explainer -> LQFilledCard.
- CameraScreen (2): permission-needed panel, camera-error panel -> LQFilledCard. No hero (camera preview is the focal content).
- ForgeScreen (2 more): "How long is each quest?", "How hard?" -> LQFilledCard.
- HomeScreen: **untouched** — the Today glance bento already uses night-forced `LQFilledCard(dark = true)` per the V42 deviation. ChronoQuarterBanner uses its own geometry (no GlassBentoCard call).

Imports: `GlassBentoCard` import removed where no hero remains (Store, Purchases, RewardDetail, Progress, QuestBoard, Lost, Challenges, Reflection, HubBentoTile, Camera), `LQFilledCard`/`TactileCard` imports added where missing, in alphabetical position. `GlassBentoCard.kt` itself is untouched.

Judgement call flagged: Onboarding step-6 summary was kept as the screen's hero (the whole final step exists to display it). If zero heroes on Onboarding is preferred, that one site (~657) is a one-line swap to LQFilledCard plus removing the import.

## Change 3b — Primary/secondary buttons route through TactileButton

- `app/src/main/java/com/lifequest/app/core/ui/Components.kt` — `LQPrimaryButton` (line 1402) and `LQSecondaryButton` (line 1433) now each delegate to the existing `TactileButton` (line 2233, untouched) with `lipHeight = 4.dp, cornerRadius = 16.dp, minHeight = 48.dp, textStyle = titleSmall`. Old Material `Button` bodies (incl. `ButtonDefaults` and manual Icon/Spacer/Text rows) deleted. Signatures preserved exactly (text, onClick, modifier, enabled, leadingIcon, dark) — **no call site edited** (34 LQPrimaryButton / 78 LQSecondaryButton occurrences, unchanged counts).
  - Primary: container `if (dark) LQNightColors.PrimaryViolet else LQColors.PrimaryViolet`, content White.
  - Secondary: container `if (dark) LQNightColors.SurfaceRaised else LQColors.SurfaceRaised`, content `if (dark) LQNightColors.TextPrimary else LQColors.TextPrimary`.
  - `lipColor` left at TactileButton's default (`containerColor.tactileLipColor()`, V41 derived-lip rule). `bounceClick` not redefined. `TactileButton`/`TactileCard`/`LQFilledCard` untouched.
  - Known consequences (per brief, not worked around): corner radius 50dp pill -> 16dp; total height 48dp -> 52dp (48dp min height + 4dp lip); TactileButton's disabled colours are hardcoded to `LQColors.SurfaceOverlay` / `LQColors.TextDisabled` with no `dark` param, so a disabled button on a `dark=true` surface uses light-token disabled colours.
- `app/src/main/java/com/lifequest/app/core/ui/LQDesignSystem.kt` — doc only: decision-table KDoc rewritten as "V43 BENTO + TACTILE USAGE RULES" (GlassBentoCard hero-only, LQFilledCard default regular, TactileCard tappable, buttons delegate to TactileButton 48dp/4dp/16dp). No code changed.

## Deliberately NOT changed (Phase 1 scope)

- No Home block reorder/removal (glance bento and quarter capsule exactly as V42); no Store switcher change; no QuestBoard/Progress changes beyond the card shells above; no dock geometry change (116dp, weights, 68dp centre circle); no motion timing change (stagger 25ms, SPATIAL 320ms); no engine/DAO/formula/price/ledger/route/catalogue change; no shared-element transitions; no hero showing XP/coin rewards (hidden-worth rule stands); no quick-complete button (camera-only completion stands); no streak/React/Forge/Phase-4 work; no audit bug fixes F-01–F-26; no new hexes; no font files; no new `getStateFlow` (zero in tree).

## Files changed (24 vs V42-FIXED zip)

`app/build.gradle.kts`, `app/src/main/res/values/themes.xml`, `app/src/main/java/com/lifequest/app/MainActivity.kt`, `core/ui/ThemePrefs.kt`, `core/ui/Components.kt`, `core/ui/LQDesignSystem.kt`, `feature/store/StoreScreen.kt`, `feature/store/PurchasesScreen.kt`, `feature/store/RewardDetail.kt`, `feature/progress/ProgressScreen.kt`, `feature/questboard/QuestBoardScreen.kt`, `feature/questdetail/QuestDetailScreen.kt`, `feature/cleared/QuestClearedScreen.kt`, `feature/goals/GoalsScreen.kt`, `feature/lost/LostScreen.kt`, `feature/lost/ChallengesScreen.kt`, `feature/profile/ProfileScreen.kt`, `feature/field/FieldDetailScreen.kt`, `feature/character/CharacterSheetScreen.kt`, `feature/trophies/TrophiesScreen.kt`, `feature/reflection/ReflectionScreen.kt`, `feature/lifeintelligence/HubBentoTile.kt`, `feature/quest/FocusStarterSheet.kt`, `feature/onboarding/OnboardingScreen.kt`, `feature/camera/CameraScreen.kt`, `feature/forge/ForgeScreen.kt`, plus this note (`V43_UPDATES.md`, added). No other files differ from the V42-FIXED zip. `MascotHabitat.kt` and `LifeIntelligenceHubScreen.kt` were read for hero decisions but not edited.

## Verification (all run by the coordinator after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the whole LifeQuestV43 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 430`, `versionName = "43.0.0-v43"` in `app/build.gradle.kts`; DB `version = 13`.
- ThemePrefs: `Mode.DARK` default in both `getString` places + catch fallback; zero remaining `Mode.LIGHT` defaults.
- themes.xml: `#0B0E14` twice as live values, `#FAF8F5` zero.
- `getStateFlow`: 0 occurrences tree-wide.
- Hex set comparison (all .kt/.xml): V42 and V43 both 18 values, none new, none removed — `#0B0E14` was already a token value (Theme.kt); `#FAF8F5` still exists only as the Day canvas token in Theme.kt.
- Mascot PNG md5 identical to V42: home `bd8968ec5f09eddf70a131ead1d3b46e`, red `ad99508025ccae396bb55cd29feb8923`, yellow `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- GlassBentoCard remaining call sites: exactly the 12 heroes in the table above (+ the definition in `GlassBentoCard.kt`); all other occurrences are KDoc/comments.
- LQPrimaryButton/LQSecondaryButton: `TactileButton(` appears once inside each body; bare `Button(` and `ButtonDefaults` = 0 in both bodies; call-site counts unchanged (34 / 78).
- `diff -r` vs the V42-FIXED zip: exactly the 24 files listed above. LifeQuestV42 still diffs 0 against its zip; nothing outside LifeQuestV43 was edited.
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First Mac step: `./gradlew testDebugUnitTest`, then install and check the proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Fresh install (clear app data first, or a device that never had LifeQuest): splash is Obsidian dark, system bars are dark, first screen opens in Dark — no light flash anywhere on cold start.
2. Settings -> theme toggle: switch to Light — whole app goes Sunlit (Day palette byte-identical to V42); switch back to Dark. Toggle still works both ways; a stored Light choice survives relaunch.
3. Hero cards still have the neon diagonal border (12 listed above: mascot stage, quest header, Cleared awards, Goals boost strip, Profile header, FieldDetail panel, Character header, Trophies summary, Life Intelligence hero, Focus starter first-action, Onboarding step-6 summary, Forge goal input). Every other card is a plain filled card with no neon border.
4. Every primary and secondary button still works with a tactile press (visible 4dp lip compressing): try Store buy flow, QuestDetail actions, Create save, Settings actions. Buttons are slightly taller (52dp total) and square-cornered (16dp) instead of pill-shaped — expected.
5. Tappable cards still navigate: Store Economy header expands/collapses, QuestBoard Lost & recovery card opens Lost, Lost history rows open quest detail, Profile Tools rows navigate.
6. Data survives: replace the folder and rebuild — do NOT uninstall. Quests, coins, XP, purchases, and settings from V42 must still be there (DB v13, no migration).
