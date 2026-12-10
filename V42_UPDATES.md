# LifeQuest V42 Updates — Matiks Full (user's explicit override)

Version **42.0.0-v42**, versionCode **420** (version × 10 rule). Room DB **v13 unchanged** — no migration, 12 migration objects, no entity/column changes. 23 composable destinations, swipe pager (4 pages Today/Quests/Store/Progress; Create + Profile tap-only) and Light/Dark theme toggle (Light default) preserved. Mascot PNGs never tinted (md5 identical to V41). No INTERNET permission. No dependency upgrades, no new libraries, no font files. **NOT compiled or tested here** — no Android SDK/Java on this VM (`command -v java` → absent; `./gradlew` was not run). Mac build + phone checks are required; do not call this build passing. No screenshots exist (no executable build, no emulator/device here).

Baseline: `LifeQuestV42` copied from `LifeQuestV41`. The delivered V41 zip was extracted to /tmp and `diff -r` against `LifeQuestV41` exited 0 before copying, and `LifeQuestV41` was re-verified byte-identical to its zip after all work (exit 0). V41 and all earlier trees were never edited. Five file-disjoint slices ran in parallel (palette+version; motion language; mascot+Home; pager pages; child screens); the coordinator owned the `lqDarkScheme.onError` contrast fix, the shared-element feasibility verdict, verification, and this note. The coordinator did not zip — the parent zips.

## §1 — The override (recorded, not re-litigated)

The user tapped "Build it all — Matiks Dark + motion + mascot" on 2026-10-30 00:26 IST, after the parent defined the scope in words. This version therefore reverses, for the DARK theme only: the V35-verbatim Night ramp (replaced by the Matiks ramp, §2), the V37 fully-static mascot (breathing/crossfade authorised, §3), the V40 glance removal (glance bento returns on Today, §4), the 35ms stagger (→ 25ms, §5), and the SharedTransitionLayout decline (bounded attempt made, §6 — left out, with reason). Day (Sunlit Alabaster) stays verbatim. Reduced motion stays fully static everywhere. Everything else settled stays: hidden worth, STATIC pricing, detail-first buying, ledger, offline/no INTERNET, no-ViewModel, pager + dock geometry, quarter verdict (no shaming), and the abandoned bug-fix scope (F-01–F-26 NOT built, except the two motion-gating items in §5).

## §2 — Dark palette (Theme.kt only; Day byte-identical)

Token NAMES, types, and order unchanged (89/89). The DayPalette block diffs empty against V41. `LQNightColors` needs no code change (it reads `NightPalette` verbatim), so Today dark-only now matches the new Dark ramp automatically in both theme settings. Raised/overlay steps are lightened-Slate steps (`#1B2233` raised, `#242F47` overlay, `#10151F` obsidian step, `#05070C` void), documented here per the brief.

| Token(s) | V41 Night | V42 Night (Matiks) |
|---|---|---|
| canvas / background / voidBackground | `#070913` | `#0B0E14` Obsidian |
| surface | `#121629` | `#151A24` Slate |
| surfaceRaised | `#1A2038` | `#1B2233` |
| surfaceOverlay | `#232B4A` | `#242F47` |
| surfaceHologram / surfaceGlass | `0xBF121629` | `0xBF1B2233` |
| glassSurface | `0xCC192132` | `0xCC1B2233` |
| obsidianSurface | `#111622` | `#10151F` |
| voidBlack | `#07090E` | `#05070C` |
| deepBlue / cardAlt | `#121629` / `#1A2038` | `#151A24` / `#1B2233` |
| divider / borderSubtle + all five *Lip tokens | `#2A3358` | `#262F40` (decorative only; status never carried by border alone) |
| primaryViolet / electricViolet | `#A259FF` / `#6C63FF` | `#6C5CE7` Indigo |
| softViolet / duskGlow | `#C09AFF` | `#A89DF2` |
| neonPeriwinkle / questAccent / nightAccent | `#7B8CDE` | `#8A8FF0` |
| neonPeriwinkleLight / nightGlow | `#9FA8DA` | `#AAB0F5` |
| neonPeriwinkleBright | `#DDE2FF` | `#E3E6FF` |
| neonViolet | `#8B5CF6` | `#7C5CFC` |
| cyberCyan | `#06B6D4` | `#00D2FF` |
| penaltyRed / warningAccent | `#FF4D5E` | `#FF3D57` |
| crimsonDanger | `#EF4444` | `#FF3D57` |
| clearedGreen / successAccent / emeraldVitality | `#3DDC97` / `#10B981` | `#00E676` |
| gold / coinGold | `#FFC94D` / `#FFD54F` | `#FFD600` |
| questFill / shopFill / libraryFill / successFill / warningFill, shopGradientStart, libraryGradientEnd, quarter fill starts | `#1A2038` | `#1B2233` |
| shopGradientEnd | `#232B4A` | `#242F47` |
| libraryGradientStart, quarter fill ends, nightFillEnd | `#121629` | `#151A24` |
| duskAccent | `#A259FF` | `#6C5CE7` |
| nightFillStart | `#0B0E1E` | `#0B0E14` |
| fieldFinancial / rarityLegendary | `#FFC94D` | `#FFD600` |

Kept at V41 Night values (29 tokens): pink, pendingAmber, solarGold, amberWarning, dangerFill, textPrimary/Secondary/Disabled/Muted, shadow tokens, shopAccent, libraryAccent, dawn/zenith accents+glows, and all other field/rarity colours. `lqDarkScheme`: `surfaceContainerLow` → `palette.canvas`, `surfaceContainerHighest` → `palette.divider`; `surfaceContainerLowest #05060F` and `outlineVariant #1E2540` remain the only non-palette scheme literals (listed exceptions). Coordinator fix: dark-scheme `onError` is now `contrastOn(palette.penaltyRed)` (dark ink), not white — white on `#FF3D57` fails AA; the light scheme keeps white on its deepened red.

CONTRAST RULE applied tree-wide (audit §4.1): never white/small text on Green/Gold/Red/Cyan fills. Text on those fills is dark ink via `contrastOn(fill)`; white on Indigo passes (4.86:1) and is kept; bright accent text on Obsidian passes and is kept. The V41 dock pill gradient (ElectricViolet→CyberCyan) is now automatically the Indigo→Cyan Matiks gradient in Dark. The only hex literals in `app/src/main/java` are the palette/scheme definitions above, the 2 pre-existing `0xFF06281A` dark-ink hits (Purchases/RewardDetail, untouched — dark ink passes on both greens), and one comment mentioning `#00E676`.

## §3 — Mascot motion (MascotHabitat, AnatomyStage, Home flags)

- The V38 dots exception is ENDED: `bubbleProgress = if (reducedMotion || !motionEnabled) 0.5f else bubblePhase`. Dots animate only when motion is on; frozen otherwise.
- Breathing/floating is the EXISTING habitat mechanism (±12px, scale 0.97–1.03, 2200ms sine loop, graphicsLayer only), unfrozen on Home: `MascotHabitat motionEnabled = true`, `MascotAuraPedestal motionEnabled = true` (its flag gates exactly the stage aura animation), `AnatomyStage isStatic = false`. Stage stays 340dp. The reduced-motion branch (`StaticAnatomyFrame`) is untouched and fully static.
- State crossfade + scale: the crossfade is the existing `healthFill` clip-reveal (2500ms tween, unchanged — a spring would overshoot the fill line); ADDED a scale bounce on `AnatomyState` change — `Animatable` snaps to 0.94f then springs to 1f on the new `LQMotion.MascotBouncySpring` (alias of `HoloMotion.FastBouncySpring`, MediumBouncy/MediumLow), skipping the first composition, resting at 1f when static, applied via `graphicsLayer` on the figure Box (centre pivot; align/size/tap targets untouched). Node positions/sizes, ring geometry, colours, and fill logic untouched. PNGs never tinted; no ColorFilter.
- `HolographicMascot.kt` (Canvas mascot): read fully, UNCHANGED — every continuous animation there is already value-gated under reduced motion; no state machine added; video/intro code untouched (R1 gap remains, not built).

## §4 — Glance bento on Today (HomeScreen only)

Inserted directly after the Next-up card and before the quarter hero (HUD → Next-up → glance → quarter hero → mascot order; the hero's existing 12dp gap follows the block). Heading "Today at a glance" + subtitle "$settledToday of N quests done", 2×2 display-only tiles (Total / Done / Pending / Urgent) with `LQNightColors` accents. Counts are EXACTLY the V39 definitions: Total = every quest scheduled today, any status; Done = COMPLETED; Pending = the open set (UPCOMING/ACTIVE/PENDING); Urgent = distinct count of PENDING, DEAD, or still-open past `endTime()` (each quest once, `reckoningNowMs` clock). No week strip, no 7-day XP chart, no streak tile, no XP-level tile (HUD already shows level; streak reads 0). Tiles have no onClick/navigation/filter behaviour. DEVIATION: the shell is `LQFilledCard(dark = true)`, not `GlassBentoCard` — `GlassBentoCard` follows the active palette with no `dark` param and its Day fill (`0xE6FFFFFF`) would hide the night-white heading in the Light theme setting; the night-forced filled card is the surface Home already uses, with plain metric columns inside (no double border; `LQMetricTile`/`LQSectionHeader` not used — they read theme-following tokens). The deviation + reason are commented in code.

## §5 — Motion language, tabular figures, gating

- Stagger: `HoloMotion.STAGGER_MS` 35 → **25** (single source; 700ms cap kept; KDocs updated). `staggerInModifier` (Celebrations, legacy, hardcoded 35) now reads the shared constant with its distinct 600ms cap preserved — the only way the global change holds.
- New named spec only: `LQMotion.MascotBouncySpring` (alias, not a duplicate). Press/Pop/fast/standard specs unchanged. NavHost transitions, pager snap, dock pop/press specs unchanged.
- Tabular figures (`fontFeatureSettings = "tnum"`, no font files, no family changes): Focus Room 44sp timer, quarter countdown (already Monospace — tnum added to its style copy), `CountUpText`, `AnimatedOdometerText` (all four Text calls via a shared style copy). RollingOdometer/GhostXpBar untouched (safe by construction).
- Gating: `FocusBattleRing` pulse now reads `rememberReducedMotion()` internally (single call site outside the slice's files, so the signature was not changed) and rests at scale 1f under reduced motion. Quarter final-hour alarm pulse verified reduced-motion-static by design — behaviour unchanged. Infinite-transition inventory for the touched files found no other ungated decorative animation (GhostXpBar wave, LevelUp rays, shimmer are mode-gated by design and were left).

## §6 — Shared-element: NOT BUILT (bounded attempt, abort rule applied)

The coordinator assessed feasibility by reading MainActivity/TabPagerHost: the quest row lives INSIDE the swipe pager (`TabPagerHost` → `HorizontalPager`) inside the "home" NavHost destination, and the NavHost carries custom directional slide/scale transitions with a None rule for tab-to-tab moves. Threading `SharedTransitionScope` through the pager into the row and the QuestDetail hero, and making it cooperate with lookahead + the custom transitions, would require touching pager plumbing and transition logic — exactly what the brief's abort rule forbids. The pair was therefore LEFT OUT entirely; no `SharedTransitionLayout`, no `sharedElement` modifier anywhere in the tree. The V35/V36 decline rationale stands. Sheets were never in scope for morphing.

## §7 — Contrast/completion pass + Cleared XP juice

- Contrast flips (token/text-colour swaps only, no layout/logic): Store library badge count → `contrastOn(PenaltyRed)`; dock badge text (×2) → `contrastOn(PenaltyRed)`; Cleared checkmark fill → `darkenFill(ClearedGreen)` (white check on raw `#00E676` would vanish; a central `Celebrations.kt` fix would also work — the call-site darkening stays correct either way). Everything else audited across the pager pages, hub, and all child screens was already safe (`darkenFill`+white badges, `contrastOn` chips, white-on-Indigo buttons, accent text on canvas). No pricing/ledger/worth/penalty/recovery/notification changes; no copy changes; Lost has no red-wash escalation; streak displays still read 0 honestly; Trophies ring/gutter geometry untouched; Camera flow untouched.
- Cleared XP juice (QuestClearedScreen ONLY, stored values only): (a) scale-bounce on the "Rewards earned" bento card on entry (FULL mode only, `LQMotion.PopSpring`, keyed so stages 3→4→5 cannot replay; graphicsLayer only, no layout change); (b) ONE floating "+N XP" text via the existing `FloatingCombatText` composable (120dp box, same rise/fade), spawned once from the awards card centre (window coordinates, Home pattern), text = stored `xpAwarded`, no coins float, no new controls, never in OFF mode. The shared combat-text list plumbing remains producer-less (Home's list is only ever removed from) — the float is local one-shot state inside the Cleared screen, per the brief's fallback. No check-off control invented (none exists; completion is camera-flow only). Celebration gating, stage choreography, stored-values reads, claim button, and detail-first buys unchanged.

## §8 — Deviations + deliberately NOT built

- Glance shell `LQFilledCard(dark = true)` instead of `GlassBentoCard` (§4, reason in code).
- `staggerInModifier` wired to the shared stagger constant (§5).
- Cleared checkmark darkened at the call site rather than centrally in `Celebrations.kt` (§7).
- Shared-element pair omitted with reason (§6). Week strip / 7-day XP chart NOT restored. No new libraries (Media3/Coil/Glide/ConstraintLayout/Lottie/Rive all absent — verified in `app/build.gradle.kts`), no font files, no ViewModels.
- NOT built (each awaiting its own decision / abandoned): ALL audit bug fixes F-01–F-26 (Cleared scroll, %/row/segment clipping, edge-to-edge, DEAD guard, in-flight guards, rotation state, camera-result window, main-thread IO, camera bitmap threading, React enqueue, streak maintenance, recurring dedup, quarter counting) — abandoned per the user's "leave it"; Forge auto-subtasks; Phase 4 R1/R2; React worker enqueue; streak rule (displays still read 0); launcher safe-zone icon tweak; dead-code deletion (`HoloCelebrationBurst`, combat-text plumbing kept as-is). Stored pre-V38 buff labels still display verbatim on Cleared. Habitat dots now gate on motion (F-13 resolved as specified); FocusBattleRing pulse gated (F-14 resolved as specified).

## §9 — Test / build report (commands + actual results)

- Toolchain: `command -v java` → absent; no Android SDK on this VM. `./gradlew test`, `assembleDebug`, `assembleRelease` were NOT run (no JVM exists to run them). Gradle wrapper is 8.11.1 (correct for AGP 8.10.0). **No build result is claimed.**
- Scanner: `python3 tools/v32_scanner.py app/src` → **SUMMARY files=99, unbalanced_files=0, ()=0 {}=0 []=0** (coordinator re-ran after all slices + the two coordinator edits).
- Diff vs V41 zip: exactly **13 changed files + 1 added** (this note), zero deletions, zero added code files. Changed: `app/build.gradle.kts`, `core/ui/Theme.kt`, `core/ui/Motion.kt`, `core/ui/LQDesignSystem.kt`, `core/ui/Celebrations.kt`, `core/ui/Components.kt`, `core/ui/MascotHabitat.kt`, `feature/home/HomeScreen.kt`, `feature/home/ChronoQuarterBanner.kt`, `feature/focus/FocusRoomScreen.kt`, `feature/cleared/QuestClearedScreen.kt`, `feature/store/StoreScreen.kt`, `feature/profile/SettingsScreen.kt` (About line only). Byte-identical to V41: `MainActivity.kt`, `TabPagerHost.kt`, `CreateQuestScreen.kt`, all engines/DAOs/entities/tests/manifest/assets, `HolographicMascot.kt`, and every other screen.
- Grep audits (coordinator re-ran): `getStateFlow` = 0; `sizeTransform` = 0; DayPalette span byte-identical to V41; Night token table (§2) verified as written; Matiks hexes occur ONLY in Theme.kt (+ one comment in Cleared); mascot PNG md5 identical to V41; dock geometry constants unchanged (116dp/72dp/weights/circle/glyph); stagger single source = 25; `MascotBouncySpring` present and wired in AnatomyStage; bubble gate expression verified; glance counts traced to V39 definitions; version 420 / 42.0.0-v42 in build.gradle + Settings About (sole occurrence); DB v13 + 12 migrations; 23 `composable(` destinations (MainActivity untouched); no new dependencies.
- Tests: none added, none weakened — no pure logic was introduced or changed (glance counts reuse the V39 definitions; palette/motion values are presentation-only); all JVM/instrumented tests are byte-identical to V41 and UNRUN here (no JVM). Run `./gradlew testDebugUnitTest` on the Mac as the first verification step.

## §10 — Known limitations (implemented vs proposed vs unverified)

IMPLEMENTED (written, unverified on device): everything in §2–§7. PROPOSED, NOT BUILT: everything in §8. UNVERIFIED (requires Mac build + phone): compilation of all 13 changed files; Dark-theme readability of every restyled surface (new ramp vs. all fills/borders/glows, 6dp shadow stacking, sheet cards); dock pill/beam/lip colours at 320/360/412dp in both themes; mascot breathing/crossfade/bounce + reduced-motion freeze (figure, dots, aura, pedestal, shockwave); glance tile counts + hero/mascot order + no layout overlap on Today; stagger/tnum rendering on timers/counters; Cleared bounce + single "+XP" float in FULL/CALM/OFF + float spawn position at large font scales; theme-toggle semantics + system bars in Dark; contrast of accent borders (decorative only) and of `onError` dark ink on error surfaces — baseline-checked in code, not measured on device. Carried forward unchanged: audit findings F-01–F-26 except F-13/F-14 as noted, streak maintenance, React enqueue, Forge auto-subtasks, Phase 4 R1/R2, "still so many issues" list (never provided), stored pre-V38 buff labels verbatim, combat-text plumbing producer-less (Cleared float is local).

## §11 — Proof spots (check order)

1. Dark theme on EVERY screen (toggle in Settings): Obsidian canvas, Slate cards, Indigo→Cyan gradients on hero/primary surfaces only, no white text on green/gold/red/cyan fills, no invisible text on any card/sheet/dialog. Then Light theme: byte-identical to V41 (no daylight change anywhere).
2. Today: glance tiles with correct Total/Done/Pending/Urgent counts (check against a day with a PENDING and a DEAD quest), hero + mascot order intact, dark-only in BOTH theme settings, no week strip/chart.
3. Mascot: breathing/floating + dots + aura in the animated branch; one bounce when the anatomy state changes (e.g. a quest goes lost); FULLY static under reduced motion (figure, dots, aura, pedestal — nothing moves); PNGs untinted; tap/pet behaviour unchanged.
4. Motion: stagger visibly quicker (25ms) on cascades; Focus timer digits + quarter countdown + odometers steady (tnum); FocusBattleRing still under reduced motion; Focus Room still calm; dock geometry + pop/press unchanged.
5. Cleared: awards card bounce + exactly one "+XP" float with the stored XP value on entry (FULL; CALM shows the float, OFF shows neither); stored-values breakdown unchanged; tap-to-skip still works.
6. No shared-element morph anywhere (confirm navigation still slides/scales exactly as V41, pager drags one page at a time).
7. Data survives: replace folder and rebuild — do NOT uninstall (player/quests/ledger data must persist).
