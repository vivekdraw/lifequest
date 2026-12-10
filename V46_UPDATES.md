# LifeQuest V46 — Phase 4 ONLY: Motion & Micro-Interactions

- Version: **46.0.0-v46, versionCode 460** (version x 10 rule)
- Baseline: LifeQuestV45, verified byte-identical to `LifeQuest-Android-V45.zip` (291 entries, `diff -r` = 0) before copying. LifeQuestV45 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build + phone checks required; do not call it passing.

## Change 1 — touchTilt dropped from quest rows; rows are TactileCards

- `feature/home/HomeScreen.kt` — the single `.touchTilt(enabled = !reducedMotion)` call (was :1026) and its import (was :108) are removed. `TouchTilt.kt` is left in place untouched and now has **zero call sites** (recorded as unused, not deleted — shared code).
- The row content inside `SwipeToDismissBox` is now a `TactileCard` (:1035–1046) with `onClick = { nav.navigate("quest/${q.id}") }`, `lipHeight = 4.dp` (press depresses the row 4dp with a haptic tick), `cornerRadius = 18.dp`, `containerColor = LQNightColors.Surface` — the 18.dp radius / Surface face match the row's own values exactly (defaults would have been 20.dp / `LQColors.SurfaceRaised`). Kept exactly: `SwipeToDismissBox` (swipe-to-open), `staggeredEntrance(index)` (now on the card's modifier), the quarter `hairlineModifier`, and navigation to `"quest/${q.id}"`. Row layout, padding, text and swipe behaviour unchanged.
- **Single navigation path, guaranteed:** `CompactQuestRow`'s root `Row` had its own `.clickable { onClick() }`. Two live click paths were not an option, and passing `onClick = null` to `TactileCard` would have disabled the press effect entirely (`isPressed = pressed && enabled && onClick != null`). So the card owns the only click path: the row's `.clickable` and its now-unused `onClick` parameter were removed (`CompactQuestRow` is `private` with a single call site). The V27 rollover pill keeps its own nested clickable — a different action, deliberately untouched.
- **Hairline placement:** `hairlineModifier` is applied to an inner `Box` wrapping `CompactQuestRow` inside the card content, not to the card's outer modifier — `TactileCard` adds `padding(bottom = lipHeight)` to its outer Box, so on the outer modifier the line would draw 4dp lower, at the bottom of the lip; inside it still draws at the row's bottom edge, pixel-identical to before.
- Cleanup: `SwipeableQuestRow`'s `reducedMotion` parameter had no remaining use once tilt was gone, so it was removed, with the argument at its single call site. The `reducedMotion` val itself is still used elsewhere on Home (mascot arena, vignette, etc.). Stale "tilts under the finger" wording updated in 3 comments.
- `TouchTilt.kt` cameraDistance convention (`12f * density`) untouched, per the brief.

## Change 2 — Faster child-route transitions: SPATIAL_MS 320 → 220

- `core/ui/Motion.kt:351` — `const val SPATIAL_MS = 320` → `220`. This automatically speeds every fade/scale tween that references it (Motion.kt:415/420/426/427, MainActivity.kt:513/528) and `LQDesignSystem.kt:169 standardTween()` — child routes now settle under ~240ms. Stagger stays 25ms (`STAGGER_MS`, Motion.kt:348, untouched).
- **SpatialGlideSpring finding (brief's check, with a deviation):** `DuolingoMotion.SpatialGlideSpring` DOES exist at Motion.kt:499 — but as `spring<Float>(dampingRatio = 0.82f, stiffness = 320f)` with **zero call sites** anywhere in the tree, and a `Float` spring cannot be wired to `slideIntoContainer`/`slideOutOfContainer`, which animate an `IntOffset` (type mismatch, already documented in the KDoc at Motion.kt:328–334). Retuning it to 380f would also have violated the no-retune rule. So it was left byte-identical, and ONE new spring was defined instead in the `DuolingoMotion` object (Motion.kt:507): `val SpatialGlideOffsetSpring = spring<IntOffset>(dampingRatio = 0.82f, stiffness = 380f, visibilityThreshold = IntOffset(1, 1))`, with a KDoc explaining the IntOffset typing. `HoloMotion.SmoothSpatialOffsetSpring` itself (:335) is untouched — its only call sites in the tree were the 4 holo slide sites below, so nothing non-holo was affected. `HoloMotion.SmoothSpatialSpring` (Float, used by `staggeredEntrance` at :391) untouched.
- The 4 slide sites now use `DuolingoMotion.SpatialGlideOffsetSpring`: Motion.kt:414 (`holoForwardEnter`), Motion.kt:432 (`holoPopExit`), MainActivity.kt:513 (inline `slideIntoContainer`), MainActivity.kt:537 (inline `slideOutOfContainer`; was :536, shifted +1 by the new import at :58). The 4-tab `HorizontalPager` swipe physics are untouched (native finger-tracking, no tween change) — no pager code was edited.
- KDoc updated: Motion.kt:59 (`standardTween (320 ms)` → `(220 ms)`), Motion.kt:81 (`SPATIAL_MS 320` → `220`), Motion.kt:84 (added `SpatialGlideOffsetSpring` to the DuolingoMotion list), LQDesignSystem.kt:150 (`standardTween: 320 ms` → `220 ms`). Remaining "320" hits in these files are spring stiffnesses, not durations: Motion.kt:499 (`SpatialGlideSpring` 320f) and :510 (`SpatialGlideSpringDp` 320f) — both left byte-identical.

## Change 3 — AnimatedOdometerText on the Home HUD (reverses the V44 deviation)

- `feature/home/HomeScreen.kt` — the three HUD pills now use the EXISTING `AnimatedOdometerText` (Components.kt:2391 Long overload, :2436 Int convenience overload; neither added, neither redefined): Lv pill :353 (`value = level.toLong()`, `prefix = "Lv "`), streak pill :366 (Int overload, `value = player?.streakDays ?: 0`), coins pill :381 (`value = coins`, Long). The `RollingOdometer` import (was :92) is removed; `AnimatedOdometerText` import added at :91 in alphabetical position.
- All three pass `color = LQNightColors.TextPrimary`, `fontSize = 14.sp`, `fontWeight = FontWeight.Medium` — exactly `MaterialTheme.typography.titleSmall`'s values (Theme.kt defines no custom `Typography`, so the Material3 defaults apply). Literals were passed rather than `typography.titleSmall.fontSize/fontWeight` because `TextStyle.fontWeight` is nullable (`FontWeight?`) and would not compile against the non-null `FontWeight` parameter. The 18.sp/ExtraBold defaults were not left in place. Pill layout, the 🔥/🪙 emoji siblings, and tabular figures (AnimatedOdometerText uses `tnum` internally) are unchanged. The `mode` variable stays — still used by `GhostXpBar` at :410.
- This deliberately reverses the V44 deviation that kept `RollingOdometer` on Home (the V44 note recorded it as a deviation; the brief's intent was always the shared odometer). `RollingOdometer` itself is untouched — it is still used on other screens.

## Change 4 — One idle loop per viewport: GhostXpBar bubbles off on Home

- `core/ui/Celebrations.kt:230` — new LAST parameter `bubbles: Boolean = true` on `GhostXpBar`. When `bubbles = false`, only the 4-bubble `drawCircle` loop is skipped (`if (bubbles) { ... }` at :319); the violet fill, sine crest, ghost-gain segment and gold head dot (FULL + animated) are untouched. The wave `rememberInfiniteTransition` still runs (it also drives the crest) and `waveP` logic is unchanged.
- `feature/home/HomeScreen.kt:410` — Home now passes `bubbles = false` (`barHeight = 6.dp` unchanged). `feature/cleared/QuestClearedScreen.kt:479` is unchanged — default `bubbles = true`, full wave + bubbles during its staged celebration.
- QuarterSky stars and MascotAuraPedestal rings are confirmed already gone from Home (V44) and were not re-added: `QuarterSky` is used only by `LifeIntelligenceHubScreen.kt:673`; `MascotAuraPedestal` only by `CharacterSheetScreen.kt:211` and inside `BiometricAnatomyScanner` (Components.kt:805), which has no call sites anywhere (dead code, not on Home).
- Particle bursts stay reserved for the Cleared celebration: `ConfettiBurst` has **zero call sites** in the whole app (definition only, Celebrations.kt:349); `HoloCelebrationBurst` has **zero call sites** (definition only, Celebrations.kt:1073); nothing in RewardDetail composes either. The only burst actually composed anywhere is `QuestClearedCelebrationOverlay`, exactly one call site at `QuestClearedScreen.kt:317`. No new burst call site was added.

### Idle-animation inventory for Home (audited, kept vs stilled)

| Animation | File:line | V46 status |
|---|---|---|
| Mascot breathing/float (±12px lift, 0.97–1.03 scale, 2200ms) + ground shadow | `MascotHabitat.kt:118–135` | KEPT — gated, rests 0.5f under reduced motion / motion off (V42) |
| Aura rings rotation (3 rings, 14/19/24s; 5/7/9s in CRITICAL) | `MascotHabitat.kt:193–212` | KEPT — same gate |
| Night-star twinkle (1800ms) | `MascotHabitat.kt:226–245` | KEPT — Night only; rests 0.85f otherwise |
| Habitat ambient bubbles, 14 dots (14s cycle) | `MascotHabitat.kt:259–275` | KEPT — gated on motionEnabled && !reducedMotion (V42) |
| AnatomyStage energy loop (14s) driving 7 sites: halo glow pulse `:315`, smoke wisps `:323`, 110 rising particles `:337`, travelling ring dot `:363`, pulsing orbital dots `:372`, scanline `:388`, front smoke wisps `:532` | `Components.kt:257–275` (driver) | KEPT — Home passes `isStatic = false` (`HomeScreen.kt:447`), so the loop runs |
| GhostXpBar wave crest + fill (2400ms loop, FULL only) | `Celebrations.kt:253–264` | KEPT — `waveP` = 0.35f constant in CALM/OFF; gold head dot unchanged |
| GhostXpBar bubbles on Home | `Celebrations.kt:319` (gate) + `HomeScreen.kt:410` (call) | STILLED — this version's change |
| Critical vignette pulse (1400ms double-thump) | `HomeScreen.kt:1088–1114` | KEPT — composed ONLY when a quest is lost today (`isCritical`); static 0.12 alpha under reduced motion — state indicator, not idle decoration |
| Quarter heartbeat on final-hour red border (1400ms; 700ms in final 15 min) | `ChronoQuarterBanner.kt:170–189` | KEPT — value ignored unless final hour && !reducedMotion — state indicator |
| Quarter countdown 1-second text tick | `ChronoQuarterBanner.kt:430–449` | KEPT — not a motion loop; isolated text recomposition only, ticks under reduced motion too |
| Dock centre-tab (+) breathe (2200ms, 1.0–1.03 scale) | `Components.kt:2661–2671` | KEPT — app-wide dock (`MainActivity.kt:149,470`), visible on Home; rests 1f under reduced motion |

**Honest finding (flagged, not fixed — out of scope):** the mascot area runs far more than the "one idle loop" the Phase 4 brief assumed. Besides habitat float/breath there are the aura-ring rotation, night-star twinkle, 14 habitat bubbles, AND the AnatomyStage 14s energy loop driving 7 visible sites, plus the dock centre-tab breathe. All are KEPT and untouched — stilling any of them was not in this version's scope. "Node tap bounce" is not an idle loop either: field nodes use press-only `bounceClick` (Components.kt:568) and the figure bounce (Components.kt:286–296) fires only on `anatomyState` change. Not idle (correctly excluded): HUD odometer rolls (value-change only), health-fill climb (2500ms tween on state change), pet jump/bursts (hold-initiated), mood shockwave (mood-change only), reckoning overlay (quarter-rollover event, 3s), staggered quest-row entrance (first load only), 60s minute ticks (recomposition ticks, not motion).

## Deliberately NOT changed (Phase 4 scope)

- No Home layout change (V44 order stays); no Store/QuestBoard/Progress/dock changes; no Theme.kt palette change; no engine/DAO/formula/price/ledger/route/catalogue change; no new hexes; no font files; no shared-element; no streak/React/Forge-auto work; no audit bug fixes F-01–F-26. Hidden-worth and camera-only completion rules untouched (no new controls, no worth shown). `TouchTilt.kt` kept as unused shared code; existing `SpatialGlideSpring`/`SpatialGlideSpringDp` (320f) kept byte-identical; `RollingOdometer` kept for its other screens.

## Files changed (6 vs V45 zip)

`app/build.gradle.kts` (460 / 46.0.0-v46), `app/src/main/java/com/lifequest/app/MainActivity.kt` (import + 2 slide specs), `app/src/main/java/com/lifequest/app/core/ui/Celebrations.kt` (GhostXpBar `bubbles` param + gate), `app/src/main/java/com/lifequest/app/core/ui/LQDesignSystem.kt` (KDoc 320 → 220), `app/src/main/java/com/lifequest/app/core/ui/Motion.kt` (SPATIAL_MS 220, 2 slide specs, new `SpatialGlideOffsetSpring`, KDoc), `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` (TactileCard rows, odometer swap, `bubbles = false`), plus this note (`V46_UPDATES.md`, added). No other files differ from the V45 zip. LifeQuestV45 still diffs 0 against its zip; nothing outside LifeQuestV46 was edited.

## Verification (coordinator, after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the whole LifeQuestV46 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 460`, `versionName = "46.0.0-v46"` in `app/build.gradle.kts`; DB `version = 13`.
- `touchTilt`: 0 call sites in HomeScreen.kt (only the definition in `TouchTilt.kt:38` remains); `RollingOdometer`: 0 in HomeScreen.kt; `AnimatedOdometerText`: 3 call sites + 1 import in HomeScreen.kt; `bubbles = false`: 1 (HomeScreen.kt:410); `getStateFlow`: 0 tree-wide.
- `SPATIAL_MS = 220` (Motion.kt:351); zero remaining "SPATIAL_MS = 320" / "320 ms" references in Motion.kt / LQDesignSystem.kt; `STAGGER_MS` still 25; `SpatialGlideOffsetSpring`: 1 definition + 4 slide call sites + 1 KDoc mention; existing `SpatialGlideSpring` line byte-identical to V45.
- Hex set comparison (all .kt/.xml in `app/src/main`): V45 and V46 both 19 values, none new, none removed.
- Mascot PNG md5 identical to V45: home `bd8968ec5f09eddf70a131ead1d3b46e`, red `ad99508025ccae396bb55cd29feb8923`, yellow `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- `diff -r` vs the V45 zip: exactly the 6 files listed above. LifeQuestV45 still diffs 0 against its zip.
- Coordinator read the MainActivity, Motion, LQDesignSystem, Celebrations and HomeScreen diffs directly — composition is as specified (single click path via the card; hairline on the inner Box; odometer literals 14.sp/Medium; slide specs rewired, pager untouched).
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First Mac step: `./gradlew testDebugUnitTest`, then install and check the proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Press a quest row on Today: it depresses 4dp with a haptic tick and opens the quest detail. Pressing does not tilt the row under your finger any more. Swiping a row right still reveals the slash trail and opens the quest.
2. Open a child screen (quest detail, create, Life Intelligence, Forge, Focus): it slides/fades in noticeably faster and settles cleanly, under ~240ms. Go back the same way. Swipe between the 4 tabs (Today/Quests/Store/Progress) feels exactly as V45 — one page per drag, no change.
3. The HUD pills (Lv, streak, coins) roll their digits vertically when the numbers change, with steady tabular figures — same look as before, same pill sizes.
4. Leave Today idle: only the mascot moves (breathing/float, habitat dots, aura rings). The thin XP bar under the HUD keeps its fill and crest but no bubbles rise in it. (Note: the mascot area still runs its ring/star/dot/energy loops — see the inventory above; only the XP-bar bubbles were stilled in this version.)
5. Complete a quest and reach the Cleared screen: its full celebration still plays, including the XP bar wave + bubbles.
6. Data survives: replace the folder and rebuild — do NOT uninstall. Quests, coins, XP, purchases, and settings from V45 must still be there (DB v13, no migration).
