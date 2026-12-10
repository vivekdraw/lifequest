# LifeQuest V50 — 50.0.0-v50 (versionCode 500, DB v13 unchanged)

Seven UI fixes from the user's message of 2026-10-31 21:38 IST, all on the
Today / Store / Lost / dock surfaces. Base = LifeQuestV49 (verified
byte-identical to `LifeQuest-Android-V49.zip`, 301 entries, before copying).
No engine, formula, price, unlock, DB, palette, theme, or motion-timing
change. Hidden-worth (quest XP/coin worth stays hidden until Cleared) and
camera-only completion rules untouched. F-22 (ChallengeCatalog.load on Main)
still open — it was refused 4 times and is not retried here.

## 1. Thicker progress bar above the mascot (user: "The progress bar above the mascot figure should be thicker.")

- `feature/home/HomeScreen.kt:449` — the pinned HUD's `GhostXpBar` call:
  `barHeight = 6.dp` → **`barHeight = 12.dp`**. Same `levelFrac` math
  (computed at :221-229 from `xp` / `curLevelXp` / `nextLevelXp`), same
  16dp horizontal padding, `bubbles = false` still on Home.
- The Cleared-screen `GhostXpBar` (`feature/cleared/QuestClearedScreen.kt:490`)
  passes no `barHeight`, so it keeps the 9dp default in
  `core/ui/Celebrations.kt:230`. The `GhostXpBar` defaults are untouched.

## 2. One Create Quest button per page (user: "I can see multiple Create Quest buttons on the same page and we also have a multi Create Quest Plus button in the doc. Fix that issue.")

- `feature/home/HomeScreen.kt` only. Next Up selection logic, as read:
  `todaysQuests` = today's quests with status UPCOMING / ACTIVE / PENDING;
  `nextUp` = first ACTIVE, else first UPCOMING, else first PENDING. So
  `nextUp == null` exactly when there is no open quest today — in BOTH
  states where a second Create button used to appear (no quests at all,
  and all settled).
- New flag at :533: `val nextUpShowsCreate = nextUp == null`. The two
  Today's Quests empty-state actions are now conditional (:627-638,
  :651-660): `actionLabel = if (nextUpShowsCreate) null else "..."` and
  `onAction = if (nextUpShowsCreate) null else ({ nav.navigate("create") })`
  (`LQEmptyState`'s action is nullable, so null = plain message, no
  button). The Next Up card itself (:576-587) and the dock "+" are
  untouched.
- Result by state: no quests today → Next Up shows Create, empty state
  plain (on-page Create = 1). All settled → same (1). Quests open,
  filter ANYTIME → list non-empty, no empty state (0). Quests open,
  quarter filter excludes all → filtered-empty branch ("Show all of
  today's quests"), Next Up shows a quest CTA (0). The filtered-empty
  state never had a Create action and none was added — adding one would
  be a new entry point, which the user forbade.
- Grep of `navigate("create")` / "Create" in HomeScreen found no other
  Create entry: Coach tile → CoachSheet, Next Treat → store, mascot
  taps → field/progress, avatar → profile, gear → settings. No new
  Create entry point was added anywhere.

## 3. Dock "+" lowered so the circle is whole (user: "Lower the plus icon slightly so it completes the circle. Align it a little bit with the other icons in the dock so the circle is whole.")

- `core/ui/Components.kt:2807-2820` (DockTabItem, `isCenter` branch): the
  wrapping `Box(contentAlignment = Alignment.TopEnd)` around the centre
  `Icon` + badge now carries `modifier = Modifier.offset(y = 3.dp)` with
  a `V50 Slice B` comment. The 36dp white Add icon and the badge are
  unchanged; offsetting the wrapping Box moves glyph + badge as one unit
  so their relative alignment is preserved, and the 3dp shift is constant
  regardless of the `jump` scale (the offset is applied in layout space
  before the icon's graphicsLayer). At rest the 36dp icon in the 68dp
  circle goes from 16dp margins on all sides to 19dp top / 13dp bottom,
  so the glyph stays fully inside the clipped circle face.
- **Nothing else changed.** Dock 116dp (:2560), slot weights
  1/1/1.4/1/1 (:2530), circle `minOf(68.dp, centerSlotWidth - 4.dp)`
  (:2541), circle offset -28dp (:2772), 10dp shadow, 5dp lip, 1.5dp
  border, highlight arc, and the bottom-aligned "Create" label are all
  byte-identical. `import androidx.compose.foundation.layout.offset`
  already existed (:53).
- Headroom re-verified from the code: circle top 16dp below dock top;
  worst-case face scale = pop 1.12 × breathe 1.03 = 1.1536; scaled
  half-size 39.22dp; centre at 50dp → scaled top edge 50 − 39.22 =
  **10.78dp headroom** at the worst-case pop + breathing peak, unchanged
  (the change moves only the glyph inside the clipped face).

## 4. Lost & Recovery showed only Refresh — root cause found and fixed (user: "The Lost and Recovery page shows only Refresh. Please fix it also.")

### Root cause (with evidence)

The whole body of the Lost page started **invisible** and depended on a
per-item coroutine to ever become visible — and this screen re-creates
that invisible state on entry.

- `core/ui/Motion.kt:368-403` — `Modifier.staggeredEntrance` starts
  every item at **alpha 0 / +40dp** and only reveals it when a per-item
  `LaunchedEffect` flips a remembered `go` flag after a `25ms × index`
  delay.
- Pre-fix `feature/lost/LostScreen.kt` wrapped **every content element
  below the Refresh row** in it: CoachThought (:353), defeat header
  (:361, :379), both Recover cards (:432, :453), both Lost cards
  (:496, :507), challenge/shield/challenges cards (:575, :584, :617),
  metric row (:668), overview (:674), Last-7-days (:701). The only
  un-animated elements were `ScreenHeadline("Lost")` (:335) and the
  subtitle + Refresh row (:336-343) — exactly what the user still saw.
- The re-invisibilising trigger, specific to this screen: the status
  Flows emit `initial = emptyList()` first, then the real data
  (`LostScreen.kt:142-149`), and the entry refresh itself writes the
  quests table — so on every entry the `if (sortedPending.isEmpty())` /
  `if (dead.isEmpty())` / `if (showDefeatHeader)` branches flip,
  disposing each staggered item's remembered `go` and re-creating it
  from alpha 0. The helper is identical on 15+ working screens, so the
  helper alone is not the defect — the defect is *this screen gating
  all of its content on it*.
- Honest caveat: the 4 `LQSectionHeader`s and 3 footnote Texts were
  **not** staggered, so strictly the stall hides the cards/CoachThought,
  not literally every pixel below Refresh — the user's "only Refresh" is
  a loose summary (or an early screenshot). The fix removes the
  dependence entirely, so that nuance no longer matters: the page now
  renders fully visible on first composition.

### Secondary defect found in the same investigation (also fixed)

`core/engine/StatusRefresh.kt:46-103` (`refreshAndAssign`):
`assignChallengeForDeadQuest` → `ChallengeCatalog.load` is **unguarded**
inside the quest loop, as are the streak upsert and the recurring spawn.
One throw aborts all later transitions **and** prevents the 30s ticker
from starting — and both call sites (`LostScreen.kt:161,169`) swallow it
silently, so Refresh visibly does nothing and the failure is visible
nowhere. (The catalog itself is fine — `challenges_catalog.json`
parses, 50 entries — so this is latent, not the live blank-page cause.
Formulas, DAO queries and `BrainEngine.lostThought` are all total/safe;
no throw exists in the CoachThought path.)

Investigation (b)–(d): all clear, no changes needed. Every section
renders in every data state (empty states verified for pending / dead /
shields / challenges; overview + Last 7 days unconditional); no gate can
hide a section. Colours are palette-aware (`LQColors` switches Day/Night
in `Theme.kt`); nothing renders invisible on either theme. The
conditional `rememberInfiniteTransition`s (:231-253) cause a full-screen
recomposition every frame (State read in composition) — a perf wart,
left untouched as out of scope; Home does the same and works.

### Changes

- `feature/lost/LostScreen.kt` — `staggeredEntrance` removed from all
  13 call sites + its import (line 101). Content now renders at full
  opacity immediately (as it did in V33, before the V39 cascade). No
  section, empty state, copy, or interaction changed; the entrance
  animation is decorative only. Guard comment at :328-336 explains why
  it must not be re-added. `grep staggeredEntrance LostScreen.kt`
  returns only that guard comment.
- `core/engine/StatusRefresh.kt` — per-item failure isolation, no rule /
  formula / status change (same transitions, same order): streak block
  wrapped in `try/catch` (:71-90); per-quest loop body wrapped in
  `try/catch` (:92-119) so one bad quest can no longer abort the rest of
  the refresh.
- `Motion.kt` deliberately untouched: the shared helper is provably
  correct in isolation and works on every other screen; changing shared
  motion code would risk 15 screens for no gain on this defect.

## 5. Store mode tiles bigger + My Tickets as its own tile (user: "Make the Your Store tiles, like Discover All, Wishlist, and My Tickets, bigger. My Ticket should be a separate thing or, if it is a My Ticket page where your rewards are collected and you can redeem them, it should be a different style tile.")

- `feature/store/StoreScreen.kt` only.
- `StoreModeBar` (:1426-1453, doc :1405-1424): three pills only
  (Discover | All (N) | Wishlist), equal `weight(1f)`. Bar height
  **48dp → 56dp**. `readyCount` / `onTickets` params and the badge-bounce
  block removed from the bar. `StoreModePill` (:1455-1479): label
  **12sp → 14sp**, side padding **4dp → 10dp**, `maxLines = 1` +
  `TextOverflow.Ellipsis` kept, badge params removed.
- New `MyTicketsTile` (:1488-1560) directly below the bar (:366-378):
  a distinct ticket-style card, not a pill — 16dp-rounded card,
  `PrimaryViolet` 0.12-alpha fill + 0.35-alpha border, 40dp violet
  circle holding a white 22dp `ConfirmationNumber` ticket icon
  (new import :30, `material-icons-extended` already a dependency),
  "My Tickets" title (16sp ExtraBold), subtitle `"N ready to redeem"`
  when `readyCount > 0` else `"Your collected rewards"`, and a 24dp red
  ready-count badge on the right. **Tile height 68dp**, horizontal
  padding 16dp, vertical padding 12dp. The badge-bounce block
  (`Animatable` + `prevReady` + `LaunchedEffect`, snap to 1.5f →
  animate to 1f with `DuolingoMotion.PopSpring` on increase) moved here
  verbatim from the old bar. Tapping navigates to `"purchases"` exactly
  as before — exactly one `nav?.navigate("purchases")` remains in the
  file (:376) — and the tile still reads the same `readyCount` source
  (:313, `purchases.count { classify(...) == READY }`).
- Fit arithmetic (320dp width): bar 320 − 2×16 outer = 288dp; minus Row
  padding 2×4 and spacing 2×4 → 272dp for 3 pills = **90.67dp each**.
  At 1.0x, 14sp labels + 20dp padding: "Discover" ≈ 76dp, "All (129)"
  ≈ 74dp, "Wishlist" ≈ 71dp — all fit with ~15dp slack. At 2.0x font
  scale the text doubles past the pill width, so labels ellipsize on
  one line (no wrap, no overflow, per the F-07 lesson); vertically a
  28sp text line ≈ 34dp < 48dp pill height, so the bar height holds.
  Tile: content max(40dp icon, 22+16dp text lines) = 40dp + 24dp
  vertical padding = 64dp ≤ 68dp (4dp slack); fixed chrome 120dp
  leaves 168dp for the text column — "My Tickets" ≈ 88dp and "12 ready
  to redeem" ≈ 108dp both fit, both `maxLines = 1` + `Ellipsis`.
- `ShopLibrarySwitcher` untouched (PurchasesScreen still uses it, its
  own badge code at :1321-1346 intact). No store list/filter behaviour,
  price, reward, or wishlist logic changed. One judgement call: the tile
  icon is the real `Icons.Filled.ConfirmationNumber` vector rather than
  the 🎟️ emoji the old Library tab used — it matches the file's other
  vector icons and scales cleanly. The tile badge is 24dp (was 18dp in
  the pill) to suit the larger tile.

## 6. Quarter display as a 2x2 matrix of bigger tiles (user: "The day quarter icons, like Alpha, Beta, Gamma, and Delta, should be good. If they are arranged in a 2x2 matrix, it also looks good with bigger tiles.")

- `feature/home/ChronoQuarterBanner.kt` only (461 → 679 lines). The
  5-chip `Row` is gone. `QuarterGridOrder.chunked(2)` builds two `Row`s
  — Alpha/Beta top, Gamma/Delta bottom, 8dp gaps, each tile
  `Modifier.weight(1f).heightIn(min = 68.dp)`. Each tile is the new
  private `QuarterTile` composable (:435-~595) with the same four lines
  on every tile (so both tiles in a row always measure equal height at
  any font scale — no `fillMaxHeight`, which is unbounded inside Home's
  scrolling Column): (1) icon + name, (2) window, (3) state, (4) time
  detail.
- Per tile: quarter name + icon (Alpha `WbSunny`, Beta `FlashOn`,
  Gamma `Stars`, Delta `Bedtime` — all proven in-codebase icons, new
  imports :23-29; `CircleShape` and `TextAlign` imports removed as
  now-unused), time window (06:00–12:00 / 12:00–18:00 / 18:00–22:00 /
  22:00–06:00 — display strings only, copied from the ChronoQuarters
  window table), and state: past = "✓ Done" + muted, current = accent
  fill + big % through + live countdown + final-hour alarm (2dp red
  border with the existing heartbeat alpha, red-tinted fill, red text,
  state line "42% Act fast", countdown in red; static red under
  reduced motion), future = muted with its start time ("Starts 18:00").
- `percentThrough = (nowMs − windowStartMs) / (endsAtMs − windowStartMs)
  × 100`, coerced 0–100, from the banner's own minute tick (:228-237);
  the per-second figure is the countdown.
- Tapping a tile filters to that quarter (toggle): tapping the
  already-selected tile clears back to `ANYTIME`. A right-aligned
  12sp bold `PrimaryViolet` "Show all" text action under the grid
  (:293-320), shown only while a filter is active, also clears to
  `ANYTIME`. Parent correction at delivery: the first build made the
  current tile always clear, so filtering to the current quarter was
  unreachable; the toggle keeps the old chips' behaviour (tap selects)
  and adds tap-again-to-clear.
- Kept byte-identical in content: verdict row (:~322-360, icon + verdict
  label + "N quests done this quarter" + "See Life Intelligence"),
  `quarterAccent` colours, final-hour rule + 1400ms/700ms heartbeat
  pulse, `isQuarterPassed`, `QuarterCountdownText` (isolated 1s tick,
  unchanged). ChronoQuarters math and quarter names untouched.
- Numbers: tile `heightIn(min = 68.dp)`, measures ~71dp at 1.0x
  (~127dp at 2.0x, growing instead of clipping); shape 16dp rounded;
  border 1dp, 2dp when selected or final-hour; current fill accent
  0.22, selected fill accent 0.14, final-hour fill red 0.12. Font sizes:
  name 13sp bold, window/state/time 10sp (state bold). Banner total
  ~186dp unfiltered at 1.0x (grid 2×71+8 = 150 + verdict ~20 +
  spacing 16) — grid + verdict row only, no extra blocks, so the mascot
  and Next Up stay in a reasonable first screen.
- Fit arithmetic (320dp screen, 2.0x font scale): Home's scroll Column
  pads horizontal 16dp, so banner width = 288dp; grid gap 8dp → tile =
  (288−8)/2 = **140dp**; tile horizontal padding 8dp → **inner 124dp**.
  Using real Roboto advances: name "Gamma" 13sp bold → 26sp ≈ 94dp +
  icon 16 + gap 4 = **114 ≤ 124** (worst name); window "06:00–12:00"
  10sp tnum → 20sp ≈ **110 ≤ 124** (monospace would have been 132dp —
  hence tnum, not monospace); state "42% through" 10sp bold → 20sp ≈
  120 ≤ 124; countdown "05:59:59" mono 10sp → 20sp = **96 ≤ 124**;
  "Ended 12:00" ≈ 112; "Starts 18:00" ≈ 109; "Upcoming" ≈ 93. Every
  tile text is `maxLines = 1` + `TextOverflow.Ellipsis` as the
  sanctioned fallback.
- Deviations from the brief (with reason): (1) final-hour state line
  reads "42% Act fast", not "42% through" + "Act fast" — "42% · Act
  fast" at 10sp bold/2.0x is ~126–130dp > 124dp inner width; dropping
  the middle dot keeps both the percent and the alarm on one line.
  (2) "Show all" appears only while a filter is active — when the
  filter is already All it would be a dead control; the selected tile is
  the always-available reset (tap it again). (3) Past check sits on the state line
  ("✓ Done"), not beside the name — a trailing check in the name row
  overflows past-Gamma at 2.0x. (4) No red "glow" shadow — the alarm is
  the 2dp pulsing red border + red-tinted fill + red text; a `shadow()`
  glow was avoided as extra risk for no functional gain. (5) State line
  is 10sp, not 11sp — "42% through" at 11sp bold/2.0x is ~128–130dp >
  124dp; 10sp fits.
- Stale comment fixed by the coordinator: `HomeScreen.kt:595` said "the
  quarter banner is the compact chip strip" — now reads "the quarter
  banner is the 2x2 tile grid".

## 7. HUD XP explanation + more visible quarter progress (user: "In the topmost layer of the Today screen, for Player, Level 1, Streak, and Coins, there is no XP explanation. Please write XP along with the progress bar that you need to fill to level up. Also enhance the visibility of the quarter progress, like Gamma 88% or whatever percent it is going")

- `feature/home/HomeScreen.kt` only.
- (a) XP line (`:435-449`): a `Column` now wraps the bar; directly
  above it, one line in `labelSmall`, `maxLines = 1`, `overflow =
  Ellipsis` (fits 320dp / 2.0x font scale by ellipsis, no overflow):
  `"XP ${xp - curLevelXp} / ${nextLevelXp - curLevelXp} · ${nextLevelXp - xp} XP to Level ${level + 1}"` — existing values only, no new math,
  + 4dp spacer to the bar. No second XP bar. The line sits above the
  bar (the brief allowed above/beside), under the pill row, not inside
  it.
- (b) Quarter pill (`:342-345`, `:401-418`): `val quarterAccent =
  homeQuarterAccent(reckoningQuarter)` (existing file-local mapping,
  same as the reckoning overlay/hairline); pill background
  `SurfaceRaised` → `quarterAccent.copy(alpha = 0.22f)`, border
  `BorderSubtle` → `quarterAccent` 1dp, text `titleSmall` →
  **`titleMedium`, `FontWeight.Bold`** (Text's own `fontWeight` param,
  not `style.copy`). HUD row stays 56dp, all six slots kept (avatar /
  Lv / streak / coins / quarter `weight(1f)` / gear). Pill vertical
  padding 6dp → 4dp to give the larger text headroom — row height
  unchanged. No second quarter display.

## Files changed (7 + note)

- `app/build.gradle.kts` — versionCode 490 → 500, versionName
  "49.0.0-v49" → "50.0.0-v50".
- `app/src/main/java/com/lifequest/app/feature/home/HomeScreen.kt` —
  items 1, 2, 7 + the stale chip-strip comment.
- `app/src/main/java/com/lifequest/app/core/ui/Components.kt` — item 3
  (dock "+" offset only).
- `app/src/main/java/com/lifequest/app/feature/lost/LostScreen.kt` —
  item 4 (staggeredEntrance removed, 13 sites).
- `app/src/main/java/com/lifequest/app/core/engine/StatusRefresh.kt` —
  item 4 secondary (per-item try/catch, no rule change).
- `app/src/main/java/com/lifequest/app/feature/store/StoreScreen.kt` —
  item 5.
- `app/src/main/java/com/lifequest/app/feature/home/ChronoQuarterBanner.kt` —
  item 6.
- `V50_UPDATES.md` (this note).

## Deliberately NOT changed

- F-22 (ChallengeCatalog.load on Main, StatusRefresh.kt:119) — still
  open, refused 4 times, LOW severity; the Slice C try/catch wraps the
  loop body but does NOT move the load off Main.
- `Motion.kt` staggeredEntrance helper — shared by 15+ screens, works
  everywhere else; only its use on Lost was removed.
- No engine / formula / price / unlock / DB change (DB stays v13, no
  migration). No new hex values (18 hex values in the tree, identical
  to V49). No new dependencies, no INTERNET permission, no new
  routes/screens. Mascot PNGs byte-identical to V49. Mascot stage
  (340dp) and node geometry untouched. Hidden-worth and camera-only
  completion rules untouched. `ShopLibrarySwitcher` untouched.
  `GhostXpBar` defaults untouched (Home 12dp at its call site, Cleared
  9dp default).

## Verification (coordinator, run after all slices)

- String-aware scanner
  (`~/workspace/lifequest/LifeQuestV32/tools/v32_scanner.py`) over the
  whole LifeQuestV50 tree: **101 files, 0 unbalanced**.
- Greps: versionCode **500** / versionName **50.0.0-v50**; DB version
  **13**; `getStateFlow` **0**; wrong-package
  `import androidx.compose.runtime.rememberSaveable` **0**; no new local
  get()/set() accessors in the changed files (0 hits); hex sets V49 vs
  V50 identical (18 values); mascot PNG md5 identical to V49
  (home `bd8968ec5f09eddf70a131ead1d3b46e`, red
  `ad99508025ccae396bb55cd29feb8923`, yellow
  `eb4d3ae58f9caf5e88eab6adc370d9b0`).
- Dock geometry grep-verified unchanged: 116dp, weights
  1/1/1.4/1/1, circle 68dp, -28dp offset, 5dp lip, 1.5dp border —
  except the icon `offset(y = 3.dp)` at Components.kt:2819.
  Headroom re-verified: **10.78dp** at worst-case pop + breathing peak.
- GhostXpBar: Home call site `barHeight = 12.dp, bubbles = false`
  (HomeScreen.kt:449); Cleared call site passes no `barHeight`
  (QuestClearedScreen.kt:490) → 9dp default.
- Diff vs the V49 zip (`LifeQuest-Android-V49.zip`, 301 entries):
  exactly the 7 files above + this note. LifeQuestV49 still diffs 0
  against its zip; nothing outside LifeQuestV50 was edited.
- **NOT compiled/tested here** (no Java/Android SDK on this VM) — do
  not call it passing. Mac build (`./gradlew testDebugUnitTest` first)
  + phone checks required.

## Proof spots (check in order)

1. Today: the XP bar above the mascot is visibly thicker (12dp), with
   the "XP a / b · c XP to Level N+1" line directly above it.
2. Today shows exactly one on-page Create action besides the dock "+"
   in every state — no quests (Next Up Create only), all settled (Next
   Up Create only), quests open (none on-page). The dock "+" still works.
3. Dock "+": sits centred in its circle, lined up with the other icons,
   circle whole at rest and at pop.
4. Lost & Recovery: open with (a) no quests — headline + CoachThought +
   Recover-now + Lost history + Recovery tools all visible immediately,
   with clear empty states, no wait; (b) an overdue quest — it appears
   in Recover now on first paint; (c) tap Refresh — statuses settle, no
   blank flash.
5. Store: the mode bar is three bigger pills (Discover | All (N) |
   Wishlist); My Tickets is its own ticket-style tile below the bar
   with the ready badge, and it opens the collected-rewards page.
6. Quarter grid: 2x2 tiles, each showing name + window + state;
   tapping a tile filters Today's Quests; tapping the current tile or
   "Show all" clears the filter; final-hour alarm (red border, "Act
   fast") visible in the last hour.
7. HUD: the quarter pill ("Gamma 88%") reads clearly at a glance.
8. Data survives — replace the folder, do NOT uninstall.
