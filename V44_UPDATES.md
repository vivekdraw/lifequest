# LifeQuest V44 — Phase 2 ONLY: Today, Simple (10 blocks → 5)

- Version: **44.0.0-v44, versionCode 440** (version x 10 rule)
- Baseline: LifeQuestV43, verified byte-identical to `LifeQuest-Android-V43.zip` (289 entries, `diff -r` = 0) before copying. LifeQuestV43 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- User decision (2026-10-31 00:22 IST, tapped "Remove glance, Phase 2 as planned"): the V42 glance bento (Total/Done/Pending/Urgent) is REMOVED from Today. This reverses the V42 glance return for Phase 2 only; the counts remain available on QuestBoard/Progress as in V40.
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build + phone checks required; do not call it passing.

## Change 1 — Pinned HUD bar (~56dp) + 6dp XP bar

- `feature/home/HomeScreen.kt` — the HUD now sits OUTSIDE the scrollable Column, so it stays visible while Today scrolls. One row: avatar (36dp violet circle → `profile`) + "Lv N" pill (→ `profile`) + streak pill ("🔥" + number) + coins pill ("🪙" + number) + quarter pill ("Alpha 42%", `weight(1f)` so the bar never overflows on narrow phones → `intelligence`) + settings gear (→ `settings`). Numbers roll on `RollingOdometer` (Celebrations.kt:1199), the odometer Home already used. Thin 6dp `GhostXpBar` flush underneath, same `levelFrac` math as before (computation moved up beside `level`).
- Replaces: greeting row, "Today" headline + date pill, the 3 stat tiles, and the old 14dp GhostXpBar row + "XP to Lv" caption (caption dropped; level/coins/streak/quarter stay visible in the pills and on Progress/Profile). Deleted `greeting` / `dateText` / `dayText` and the `shields` read (was Coins-tile caption only).
- Deviation from the brief's letter (documented): the brief said to use `AnimatedOdometerText`. The survey found Home never used it — Home's HUD odometer is `RollingOdometer`, and `AnimatedOdometerText`'s only callers are Store/RewardDetail. `RollingOdometer` was used instead; no new odometer was defined, which is the brief's actual intent.

## Change 2 — Mascot arena (340dp kept) + QuarterSky / pedestal removed

- `feature/home/HomeScreen.kt` — `StaticAnatomyFrame` (reduced motion) / `MascotHabitat` otherwise, `AnatomyStage stageHeight = 340.dp` unchanged. Health pill + tappable mascot line unchanged below the stage. Node positions/sizes untouched; mascot PNGs never tinted. `QuarterSky` call removed from Home (component untouched — LifeIntelligenceHubScreen still uses it); Home now shows the plain dark canvas. `MascotAuraPedestal` removed: `MascotHabitat`'s API takes the stage as its content directly (`content: @Composable (onPet: () -> Unit) -> Unit`), so `AnatomyStage` is passed as the habitat content with `onPet` wired through. Breathing, health crossfade/bounce, shockwave, and habitat dots still run through the habitat (V42 motion behaviour); dots stay gated on motion.
- STAGE-HEIGHT MEASUREMENT (from `Components.kt:198-700`, node lists `:262-276`, node rendering `:640-699`): node fractions — left FINANCIAL 0.18, CREATIVITY 0.34, FITNESS 0.50, DISCIPLINE 0.66, ACADEMIC 0.82; right OTHER 0.18, Growth 0.3933, Social 0.6067, Career 0.82. Left adjacent spacing = 0.16 × H (limiting side). Halo 54dp, inner circle 46dp, label 11sp single line (~14–15dp) in a 58dp-wide column; node total height ≈ 69dp (54 + 15). At 240dp: left centres 38.4dp apart — halos overlap ~16dp, labels ~31dp. NOT viable. Zero-label-overlap needs 0.16 × H ≥ 69dp → H ≥ 432dp (425dp if the label line is 14dp). Circles-only clearance needs H ≥ 338dp — which is why the shipped 340dp barely clears the halos (gap +0.4dp) while labels already overlap ~15dp at the current height (the user-approved V13 look).
- DECISION: stage stays **340dp**. 432dp would satisfy zero label overlap but breaks Phase 2's above-the-fold goal (HUD 56 + arena 432 + pill/line ≈ 580dp before Next Up) and changes the approved V13 look. 240dp was rejected on the measured overlap above. Deviation from the brief's "smallest no-overlap height" rule, with the numbers and reason recorded here.

## Change 3 — Next Up hero (one TactileCard)

- `feature/home/HomeScreen.kt` — same selection logic as before (first ACTIVE, else first UPCOMING, else first PENDING, in `todaysQuests` order). Shows title (max 2 lines), "field · difficulty · N min", status badge ("Continue quest" / "Recover quest" / "View quest"), and a full-width tactile button ("Continue quest" / "Recover quest" / "Start quest") → `quest/{id}`. No-quest case shows a "No quest lined up" card + "Create quest" button → `create`. Hero/bento cards use `containerColor = LQNightColors.Surface` (the night fill the old `LQFilledCard(dark=true)` used) — the default `LQColors.SurfaceRaised` is a light Day token and would have glared on the dark-only Today canvas. No new hex.
- HARD RULES KEPT: NO exact XP/coin worth anywhere on this card; NO quick-complete/tick button — completion stays camera-only on QuestDetail. No scheduled time / penalty / recovery added (the old block showed none of them).

## Change 4 — Today's Quests + compact quarter strip (capsule deleted)

- `feature/home/ChronoQuarterBanner.kt` (682 → 449 lines) — the capsule is deleted and replaced by a compact strip, same function name and parameter list so the HomeScreen call site is unchanged. Contents: (a) one Row of 5 compact chips, 44dp tall, `weight(1f)` each — All / Alpha / Beta / Gamma / Delta (All = ANYTIME, replacing the "Show all" pill); tap calls `onQuarterFilterChange(tab)` exactly as before. Current chip = accent-tinted fill (22% alpha) + accent border + bold label; past chip = dimmed label + 12dp check; future chip = muted on `SurfaceRaised`; selected chip = bold + accent border. (b) Live countdown (HH:MM:SS, 10sp tnum via `style.copy(fontFeatureSettings = "tnum")`, isolated 1-second tick inside `QuarterCountdownText`) on the ACTIVE chip only. (c) Final-hour (`millisRemaining <= 3_600_000L`): active chip gets a 2dp red border, red label/countdown, and a small 6dp red dot — the compact "Act fast" treatment. Final 15 minutes halves the heartbeat period (1400ms → 700ms); the pulse modulates only the red border's alpha (0.55→1.0) and is static under reduced motion. (d) ONE compact line below the chips: verdict icon + verdict label (bold) + "· N quests done this quarter" + small bold violet "See Life Intelligence" text action → `onSeeLifeIntelligence`.
- Verdict computation kept verbatim (`quarterWindowStartMs`, `doneThisQuarter` from `completedAt` in window, `activePendingThisQuarter`, `ChronoQuarters.quarterVerdict`) — same helper, no shaming wording, the word "wasted" never appears. Minute tick kept (verdict counts need `nowMs`).
- Deleted: capsule card Box, 64dp segment bar with elapsed-fill, 200dp Canvas % ring + `animatedProgress`/`percentComplete`, header row (quarter label / window text / big countdown), description + next-quarter text, transition note + quarter-change haptic effect, "Show all" pill, big `LQSecondaryButton`. Deleted helpers: `quarterWindowText`, `quarterFillStart/End`, `quarterIcon`. Kept: `QuarterFilterOrder` (was `QuarterOrder`, now All-first), `quarterAccent`, `isQuarterPassed`, `verdictIcon`, `QuarterCountdownText` (adapted).
- "See Life Intelligence" placement (brief let the coordinator choose): it is the small text action under the verdict line (inside the strip), NOT in the Coach tile — the Coach tile opens the CoachSheet instead.
- `feature/home/HomeScreen.kt` — header "Today's Quests" + settled/total badge kept; `displayedQuests` filter logic, empty states, and `SwipeableQuestRow` rows (rollover pill intact) unchanged. The filter applies ONLY to this list.

## Change 5 — Bottom 2-column bento row

- `feature/home/HomeScreen.kt` — Row (`IntrinsicSize.Max`, 10dp gap) of two `weight(1f)` TactileCards: [Coach] shows the one `coachThoughtText` (snapshot computation + `thoughtOfDay` + `coachStyle` kept verbatim; `maxLines = 4` + ellipsis, since the thought is one insight, not literally one visual line) and taps to open the `CoachSheet` (kept, `showCoachSheet`/`coachFeedback` kept; subject fallback now nextUp-only — the suggestion-based branch is gone). [Next Treat] shows the existing Next Treat logic verbatim (wishlist-first, closest-to-affordable by `abs(price − coins)`, progress bar, "Affordable now →" / "N coins to go →") and taps to `store`, with a "No treat unlocked yet" fallback.
- Replaces and deletes: Goals card, "View all quests & goals" button, Next Treat card, Suggestion card + "Add it" flow (including the only place on Home that showed a coin worth, for a not-yet-created suggestion — that display is gone with the card), Forge card, `LQCoachPanel`, `LifeIntelligenceHubEntry`, coach fact pills. Goals/Forge/Coach stay reachable via their existing routes — only the Home entry cards go.
- Also deleted: dead combat state (`combatTexts`/`combatId`/`rowCenters`/`rootOrigin`/`rootSize`) + `FloatingCombatText` render + root `onGloballyPositioned` capture. Kept: reckoning overlay + 60s tick + rollover `LaunchedEffect`, `CriticalVignette` + critical heartbeat, `StaticAnatomyFrame`, `CompactQuestRow`, `SwipeableQuestRow`, all helpers, all route strings.

## Files changed (3 vs V43 zip)

`app/build.gradle.kts` (440 / 44.0.0-v44), `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` (1582 → 1244 lines), `app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt` (682 → 449 lines), plus this note (`V44_UPDATES.md`, added). No other files differ from the V43 zip. LifeQuestV43 still diffs 0 against its zip; nothing outside LifeQuestV44 was edited.

## Deliberately NOT changed (Phase 2 scope)

- No Store/QuestBoard/Progress/dock changes; no dock geometry change; no motion timing change (stagger 25ms, SPATIAL 320ms); no Theme.kt palette change; no engine/DAO/formula/price/ledger/route/catalogue change; no new hexes; no font files; no shared-element; no streak/React/Forge-auto work; no audit bug fixes F-01–F-26. Today stays dark-only via `LQNightColors` in both theme settings (V40/V42 behaviour unchanged).

## Verification (coordinator, after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the whole LifeQuestV44 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 440`, `versionName = "44.0.0-v44"` in `app/build.gradle.kts`; DB `version = 13`.
- `"Today at a glance"`: 0 in HomeScreen.kt. `QuarterSky`: 0 usages on Home. `MascotAuraPedestal`: 0 usages on Home. `getStateFlow`: 0 tree-wide. `sizeTransform`: 0 tree-wide. `wasted`: 0 in the Home folder. `xpAwarded`/`coinsAwarded`: 0 in HomeScreen.kt (worth stays hidden). No quick-complete control added (no `completeQuest` call on Home).
- Hex set comparison (all .kt/.xml): V43 and V44 both 19 values, none new, none removed.
- Mascot PNG md5 identical to V43: home `bd8968ec5f09eddf70a131ead1d3b46e`, red `ad99508025ccae396bb55cd29feb8923`, yellow `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- `diff -r` vs the V43 zip: exactly the 3 files listed above. LifeQuestV43 still diffs 0 against its zip.
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First Mac step: `./gradlew testDebugUnitTest`, then install and check the proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Today opens with the pinned HUD (avatar + Lv, streak, coins, quarter % pills, gear) and the 6dp XP bar — scroll down and the HUD stays put.
2. Mascot + Next Up hero + "Today's Quests" header + first quest rows are visible above the fold without scrolling on a 360x800 phone.
3. HUD pills show the correct level / streak / coins / quarter %; quarter pill opens Life Intelligence; gear opens Settings; avatar opens Profile.
4. Filter chips filter the list only: tap Alpha/Beta/Gamma/Delta and only that quarter's quests show; "All" restores the full list; filtered-empty state offers "Show all of today's quests". The active chip shows the live countdown; in the final hour it turns red with the dot.
5. Verdict line is correct ("Productive quarter" / "In progress" / "Quiet quarter…" + "N quests done this quarter") and "See Life Intelligence" opens the hub.
6. Next Up hero shows the right quest (ACTIVE first) with no XP/coin numbers and no tick button; its button opens the quest detail; with no quests today it offers "Create quest".
7. Both bento tiles navigate: Coach opens the CoachSheet; Next Treat opens the Store. The Coach tile shows the coach thought.
8. Glance bento and the big quarter capsule are gone; no "Today at a glance" text anywhere on Today.
9. Data survives: replace the folder and rebuild — do NOT uninstall. Quests, coins, XP, purchases, and settings from V43 must still be there (DB v13, no migration).
