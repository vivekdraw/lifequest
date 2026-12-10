# TURN2_STORE_V34.md — Duolingo-Tier Store Overhaul, Turn 2 (same version 340 / 34.0.0-v34)

Turn 2 of the 4-turn Motion & Store Overhaul brief, on
V34-FIXED-6. Three files changed + one dependency line.
**Nothing was compiled or run here** (no Java/Android SDK)
— needs a Mac rebuild.

## What was built

**`feature/store/StoreScreen.kt`**
- Pinned wallet header (outside the list, always visible):
  shopkeeper mascot (`LifeQuestMascot` SHOPKEEPER_CURIOUS,
  coin eyes whenever an affordable treat exists) beside the
  live coin odometer (`AnimatedOdometerText`), level / XP /
  status / streak / quests / milestones line, and the
  purchase message.
- `ShopLibrarySwitcher` (shared with PurchasesScreen): Shop
  / My Fun Library segments; the Library badge shows the
  ready-voucher count and bounces when a new voucher lands
  (e.g. right after a loot-box unlock).
- Daily Spotlight `HorizontalPager`: weekend special first,
  then affordable picks (max 3, deduped), 3D tilt by page
  offset (rotationY + scale + fade), dot indicator.
- Tactile 2-column grid (`StoreTileCore`, same chunked-row
  structure as before): pastel-neon category gradient art
  header with big category icon, upfront gold price pill on
  every card, breathing neon border + `GET — [price]` button
  when affordable, glass progress bar (`coins / price
  Coins`) when not, lock state when level-gated, staggered
  art heights by reward id hash. `TreatTile` /
  `ConciergeTile` keep their call sites; Featured / Weekend /
  Dream cards are tactile now, with GET buttons where
  affordable.
- Economy & milestones, search/filters/sort, wishlist,
  Memory Album and Recent activity untouched.

**`feature/store/RewardDetail.kt`** — loot-box unlock
choreography inside the ONE shared detail sheet:
- Tap "Unlock Reward" -> 450 ms anticipation shake -> the
  existing confirmation dialog -> engine success ticks a
  nonce -> the sheet flips 180 degrees into a Fun Activity
  Ticket (gold particle burst, precomputed positions) ->
  the ticket flies toward the top-right and the sheet
  closes -> the existing success dialog appears. The coin
  balance in the sheet rolls down to the post-purchase
  balance via the odometer.
- New params (`celebrationNonce`, `celebratedBalance`,
  `onCelebrationDone`) are all defaulted, so the
  QuestCleared call site is byte-for-byte the old
  behaviour. Reduced motion skips shake/flip/fly.
- `VoucherDetailSheet` untouched.

**`feature/store/PurchasesScreen.kt`** — ticket vault:
- Ready vouchers are holographic perforated cinema
  tickets: diagonal foil shimmer (off under reduced
  motion), punch-out notches, dashed tear line, USE NOW
  stub. Tapping USE NOW tears the stub (450 ms), then the
  EXISTING enjoy confirmation opens; cancelling restores
  the ticket. Confirming marks enjoyed exactly as before.
- Enjoyed vouchers are gold trophy shelf cards with the
  enjoyed date, stars, and the same optional rating action.
- Expired keeps the muted archived look. Tabs, search,
  tier/favourite filters, taste insights, detail sheet and
  feedback dialog untouched.
- The same Shop/Library switcher sits pinned above the
  list (Library selected).

**`app/build.gradle.kts`** — one line:
`implementation("androidx.compose.foundation:foundation")`
(BOM-managed) so the pager APIs resolve directly.

## Contract preserved (nothing re-priced or re-ruled)

- Detail-first buying: GET opens the detail sheet; buying
  happens only inside it, behind the confirmation dialog
  (name / cost / balance / remaining / expiry), through
  atomic `PurchaseEngine.buyVoucher`. STATIC pricing;
  Weekend -20% the only override, validated by the engine.
- Vouchers, expiry by rarity, mark-as-enjoyed (never
  "redeem"), expired-archived-never-deleted, favourites,
  feedback-after-enjoy, and all copy rules unchanged.
- No new dependencies beyond the foundation artifact, no
  network, offline unchanged.

## Stability & smoothness

- Glow/shimmer/tilt run on graphicsLayer / drawBehind —
  no layout passes. Infinite transitions exist only on
  visible affordable tiles and visible tickets. All loops
  gated by reduced motion. No blur, no RenderEffect.
- The celebration handshake is nonce-guarded on both
  sides (reset on open/close + per-reward run-once), so a
  stale nonce can never fire a flip for a new reward.

## Verification (static only)

- String-aware scanner: 69 files, 0 unbalanced.
- Greps: all new composables present; only the 3 Turn 2
  files + build.gradle changed; unused imports removed
  after the rewrite; no TODO/placeholder added.
- A Mac build is still the compilation proof. Proof spots
  on the phone: pinned wallet + switcher on Store;
  Spotlight swipe; breathing border on an affordable
  card; shake -> confirm -> flip -> fly on unlock; ticket
  + tear in My Fun Library; trophy card after enjoying.
