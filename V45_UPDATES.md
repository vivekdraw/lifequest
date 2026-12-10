# LifeQuest V45 — Phase 3 ONLY: Store, Quests, Progress, Clean

- Version: **45.0.0-v45, versionCode 450** (version x 10 rule)
- Baseline: LifeQuestV44, verified byte-identical to `LifeQuest-Android-V44.zip` (290 entries, `diff -r` = 0) before copying. LifeQuestV44 and older folders untouched.
- DB: **v13 unchanged** — no migration, no schema change, no entity change.
- User decision (2026-10-31 07:23 IST, tapped "Keep 116dp dock"): the dock is UNTOUCHED in this version — 116dp height, weighted slots 1/1/1.4/1/1, 68dp centre circle, sliding pill + spotlight beam all stay exactly as V44. `Components.kt` and `MainActivity.kt` do not appear in the diff at all.
- No new dependencies, no INTERNET permission, no new routes, no new screens.
- NOT compiled/tested here (no Java/Android SDK on this VM). Mac build + phone checks required; do not call it passing.

## Change 1 — Store: one 4-pill bar

- `feature/store/StoreScreen.kt` — new private `StoreModeBar` (~line 1407) + `StoreModePill` (~line 1454), pinned above the `LazyColumn` exactly where `ShopLibrarySwitcher` was, so scroll behaviour is unchanged. Pills: **Discover | All (129) | Wishlist | My Tickets (badge)**.
- Discover / All / Wishlist set the existing `mode` state (0/1/2, line 182) — the state and all `mode==0/1/2` branches are untouched, so sections, filters, sorts, search, detail-first buying, prices and countdowns behave exactly as before. "All" label is live: `"All ($allCount)"` with `allCount = rewards.size` (129 today).
- **My Tickets** navigates to the existing `"purchases"` route (same as the old LIBRARY tab) and shows badge **N = `readyCount`** = `purchases.count { StoreEconomy.classify(it, nowMs) == StoreEconomy.WalletState.READY }` (line ~304) — the same count source the old Library tab used. The badge bounce on `readyCount` increase (Animatable → `DuolingoMotion.PopSpring`) moved into `StoreModeBar`, not dropped.
- Removed: the `ShopLibrarySwitcher` call (~line 356) and the 3-chip "tabs" row inside the `LazyColumn` ("Browse all" chip row gone — the remaining "Browse all" hits are the intentional Discover CTA button `Browse all ${rewards.size} rewards →`, which sets `mode = 1`, and the Browse section title). The expiring-soon warning (`"$expiringSoon voucher(s) expiring within 7 days"`, same text/style) was preserved directly under the new bar — it used to render inside `ShopLibrarySwitcher`. The counts line (`"${rewards.size} rewards · ${wished.size} saved"`) is kept as the first `LazyColumn` item (key renamed `"tabs"` → `"counts"`); "All (129)" duplicates the reward count, but the saved count only lives there.
- `ShopLibrarySwitcher` + `ShopLibraryTab` definitions stay in this file — `PurchasesScreen.kt:216` still uses them. Grep: 0 usages in `StoreScreen.kt` outside the definition (only the definition + comments mention it).
- Deviation: `StoreModeBar` uses its own compact `StoreModePill` instead of reusing `ShopLibrarySegment`. Reason: four pills don't fit at that segment's 14sp label + 10dp side padding ("All (129)" alone is ~83dp in a ~77dp pill). The pill here is 12sp with 4dp side padding, and the Tickets pill takes `weight(1.3f)` to make room for its badge.

## Change 2 — Store tiles: uniform art height (deep-dive claim VERIFIED, fixed)

- The hash-based split was real, in this file (old lines 1431–1432): `val tall = (r.id.hashCode() and 1) == 0` / `val artH = if (tall) 96.dp else 68.dp`, plus a matching icon split `size(if (tall) 44.dp else 34.dp)` at the art header. The parent's earlier grep missed it because it searched `StoreScreen.kt` for `StoreTileCore` geometry, not the `hashCode` split.
- Fixed in `StoreTileCore`: `val artH = 76.dp` (line 1566), used at `height(artH)` (line 1648); icon unified to `size(40.dp)` (line 1662, midpoint of the old 44/34). No `96.dp` / `68.dp` / `tall` / `hashCode` remains in the file (only KDoc/comment mentions of the old split). Tile content, prices, badges, buttons and detail flow untouched; KDoc updated to state the uniform 76dp header.

## Change 3 — Store wallet header: compact to 56dp

- `StoreWalletHeader` (signature unchanged, call site untouched) is now a single **56dp** bar: `Row(Modifier.fillMaxWidth().height(56.dp))` — 40dp shopkeeper mascot avatar left, "Your Store" middle, large gold `AnimatedOdometerText` (existing, 22sp, `LQColors.CoinGold`, `"$coins coins"`) right. Measured: bar is exactly 56dp; the header block adds 8dp top padding for breathing room.
- **Status line placement:** it could not fit the 56dp bar, so it sits as a single caption line directly below the bar (pinned, above the mode bar, `maxLines = 1`, ellipsis): `Level $level · $xp XP · $statusName member · $streakDays-day streak · $questsDone quests done · $seasonCount/6 milestones`. The green `message` line stays below it when non-empty. No status information dropped.
- Finding: `AnimatedOdometerText` has **2** pre-existing overloads in `core/ui/Components.kt` — `Long` at line 2391 and an `Int` convenience overload at 2436 — not 1 as the brief assumed. Both are pre-existing; none added; the `Long` one is reused as before.

## Change 4 — QuestBoard: mascot header removed

- `feature/questboard/QuestBoardScreen.kt` — the `item { HolographicMascotHeader(...) }` block at the top of the `LazyColumn` (was ~line 300, `Modifier.fillMaxWidth().height(170.dp)`, `showTitle = false`, `showBadges = true`) and its 5-line "Turn 4 mascot header" comment are removed, plus the import (line 87). No orphaned state: `reducedMotion` is still used elsewhere in the file, so it stays. The component itself in `core/ui/HolographicMascot.kt` is untouched.
- The `LazyColumn`'s first item is now the "Quest History" headline, followed by the Lost & Recovery summary, Goals, Challenges, filters and timeline — all unchanged.

## Change 5 — Progress: one 3-column bento header

- `feature/progress/ProgressScreen.kt` — one `LQFilledCard` (RAISED, already used on this screen — no new component) at the top of `AnalyticsTab`, immediately after the "Your progress" title row and before the period chips. One `Row` of three equal `weight(1f)` centre-aligned columns, each with the same 28dp icon chip / label / `titleLarge` value / `labelSmall` sublabel treatment as the existing `LQMetricTile`s:
  - **Streak** — `"$streakDays days"`, sublabel `"recorded streak"` / `"no streak recorded"` (honest 0-copy preserved)
  - **Completion** — `"$rate%"` (existing computation), sublabel `"${completed.size} done · $dead lost"`
  - **Total XP** — `"$lifetimeXp"`, sublabel `"lifetime XP"`
- The Streak and Completion `LQMetricTile`s were removed because they are exactly the tiles consolidated into the header. The other four tiles are kept unchanged below the period chips, re-paired into two rows of two: Level + Coin balance, then XP this period + Avg XP (same values, icons, accents, sublabels). No computation, chart, heatmap or calendar changed; no new metrics, no new hex values, no new imports.
- **Later Streak + Daily goal row (~line 578): KEPT as the distinct ring/daily-goal card it is — and it duplicates the header.** Its Streak card shows the same `$streakDays` value with the same "No streak recorded" / "Keep it up!" copy, plus the 30-day ring. Recorded, not deleted, per the brief. (Also for the record: the pre-existing streak pill in the title row — fire icon + `"$streakDays"` — still exists above the header, so Progress now shows the streak value in three places: pill, header column, ring card. The pill predates this slice and was not removed.)

## Deliberately NOT changed (Phase 3 scope)

- Dock: 116dp, geometry, pill, spotlight beam — byte-identical to V44 (see verification).
- Home (V44 stays exactly); no motion timing change (stagger 25ms, SPATIAL 320ms); no Theme.kt palette change; no engine/DAO/formula/price/ledger/catalogue change; no new hexes; no font files; no shared-element; no streak/React/Forge-auto work; no audit bug fixes F-01–F-26. Detail-first buying, STATIC pricing and voucher rules are untouched.

## Files changed (4 vs V44 zip)

`app/build.gradle.kts` (450 / 45.0.0-v45), `app/src/main/java/com/lifequest/app/feature/store/StoreScreen.kt`, `app/src/main/java/com/lifequest/app/feature/questboard/QuestBoardScreen.kt`, `app/src/main/java/com/lifequest/app/feature/progress/ProgressScreen.kt`, plus this note (`V45_UPDATES.md`, added). No other files differ from the V44 zip. LifeQuestV44 still diffs 0 against its zip; nothing outside LifeQuestV45 was edited.

## Verification (coordinator, after every slice reported)

- String-aware scanner (`LifeQuestV32/tools/v32_scanner.py`) over the whole LifeQuestV45 tree: **99 files, 0 unbalanced** (`()=0 {}=0 []=0`).
- `versionCode = 450`, `versionName = "45.0.0-v45"` in `app/build.gradle.kts`; DB `version = 13`.
- `ShopLibrarySwitcher`: 0 usages in `StoreScreen.kt` outside its definition (4 mentions total: the definition + 3 comments). `HolographicMascotHeader`: 0 in `QuestBoardScreen.kt`. `getStateFlow`: 0 tree-wide. `sizeTransform`: 0 tree-wide (spot-checked via slice reports).
- Wallet bar measured 56dp (`height(56.dp)`, StoreScreen.kt:1256); tile art single value `artH = 76.dp` (line 1566); `96.dp`/`68.dp` count 0 in StoreScreen.kt.
- Hex set comparison (all .kt/.xml): V44 and V45 both 116 values, none new, none removed.
- Mascot PNG md5 identical to V44: home `bd8968ec5f09eddf70a131ead1d3b46e`, red `ad99508025ccae396bb55cd29feb8923`, yellow `eb4d3ae58f9caf5e88eab6adc370d9b0`.
- Dock untouched: `Components.kt` and `MainActivity.kt` are NOT in the `diff -r` vs the V44 zip — byte-identical to V44.
- `diff -r` vs the V44 zip: exactly the 4 files listed above. LifeQuestV44 still diffs 0 against its zip.
- Coordinator read the new StoreModeBar + wallet header + QuestBoard first item + Progress header sections directly — composition is as specified.
- **NOT compiled/tested here** — no Java/Android SDK on this VM. First Mac step: `./gradlew testDebugUnitTest`, then install and check the proof spots below. Do not call this build passing until then.

## Mac / phone proof spots (check in this order)

1. Store opens with ONE switcher bar: Discover | All (129) | Wishlist | My Tickets (badge) — no second switcher row below it, no 3-chip row inside the list.
2. Discover / All / Wishlist switch content (spotlight + specials + shelves / full browse with filters + sorts / wishlist only); the counts line still shows rewards + saved.
3. My Tickets opens Purchases; its badge number equals the ready-voucher count (same as the old Library tab badge).
4. All store tiles have the same art height — no tall/short mix in Discover or Browse.
5. Wallet bar is compact (56dp): mascot left, rolling gold coin counter right, status caption line directly below it with level / XP / status / streak / quests / milestones all present.
6. QuestBoard shows "Quest History" + Lost & Recovery first — no mascot header at the top; filters and timeline unchanged.
7. Progress shows ONE 3-column header (Streak | Completion % | Total XP) at the top, then the period chips, then the remaining four tiles, then the heatmap — no second header.
8. Dock looks exactly as V44: 116dp, centre circle sticking up, pill + spotlight as before.
9. Data survives: replace the folder and rebuild — do NOT uninstall. Quests, coins, XP, purchases, and settings from V44 must still be there (DB v13, no migration).
