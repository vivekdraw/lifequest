# LifeQuest V28 — What's New (28.0.0-v28, versionCode 280, DB v10)

Built on LifeQuestV27. LifeQuestV27, LifeQuestV26, LifeQuestV25_1 and
LifeQuestV25 were not touched. No Android SDK exists on this machine, so
this version was NOT compiled here — the same honest caveat as V26/V27.
All checks below were done by code reading, a string-aware brace
scanner, and greps (see §Verification).

## 0. Version and database decisions (read first)

1. **Balance 0/0** — string-aware brace/bracket/paren scan (skips string
   and char literals and comments in one pass) over all 14 modified
   files: 0 unbalanced braces, 0 parens, 0 brackets.
2. **Explicit imports** — every new symbol is imported beside the
   existing import block in its file (TextOverflow, heightIn, RowScope,
   BoxScope, fillMaxHeight, widthIn, Icon, UniformRowBlock,
   UniformStatTile, UniformGridTile, UniformGridRow,
   UniformCarouselTile, PlayerEntity, PurchaseEntity, Formulas,
   rememberCoroutineScope, launch). No import was appended at end of
   file. No extension function is called by fully-qualified path.
3. **DB stays v10, no migration** — `LifeQuestDb` is byte-identical to
   V27 (`version = 10`, MIGRATION_9_10 unchanged, no new migration, no
   new tables, no new columns). All recommendation data comes from the
   existing Player, Quest, Reward, Purchase, Wishlist, Challenge and
   Goal tables. No new dependencies. No INTERNET permission (manifest
   byte-identical to V27).
4. **versionCode 280 decision** — the brief said versionCode 28, but V27
   already uses 270. versionCode 28 would be a downgrade Android
   refuses to install over V27, so V28 uses **versionCode 280** and
   versionName "28.0.0-v28". build.gradle.kts changed ONLY in those two
   lines (verified by diff).
5. **5-pick concierge composition** — the brief calls it "4-slot" but
   lists 2 Relevant + 1 Post-Quest Recovery + 1 Discovery + 1
   Rare/Special = FIVE picks. All five are built (see §Pillar 2).
6. **Real catalog category mapping** — see §Pillar 2 mapping table.
7. **Suggestion-card coin preview vs created-quest hidden worth** —
   see §Pillar 2, Home.
8. **Section-by-section archetype map** — see §Pillar 1 table.

## Pillar 1 — Uniform Block Design System

New composables in `core/ui/Components.kt`, added ALONGSIDE the
existing shared components (nothing existing was deleted):

- **UniformRowBlock** — full-width horizontal list block, fixed height
  84.dp (92.dp when a progress bar is present), RoundedCornerShape(18),
  1.dp border in accentColor at 0.65 alpha, 12.dp internal padding,
  48.dp rounded-square icon badge (14.dp radius), middle
  Modifier.weight(1f) with title maxLines=1 + Ellipsis and
  subtitle/meta maxLines=1 + Ellipsis, right slot for one uniform
  action pill/status badge (callers give it minWidth 76.dp).
- **UniformGridTile** — 2-column equal-size vertical card: rows use
  fillMaxWidth().height(IntrinsicSize.Max), every child
  weight(1f).fillMaxHeight() with heightIn(min = 216.dp, max = 216.dp)
  and a Spacer(weight(1f)) before the bottom price/action row, so price
  + Buy sit at the exact same pixel in every tile. Title ALWAYS
  minLines=2, maxLines=2, Ellipsis; description ALWAYS minLines=2,
  maxLines=2, Ellipsis. Single-item rows render Spacer(weight(1f)) in
  the second slot (via UniformGridRow).
- **UniformStatTile** — parent Row fillMaxWidth().height(IntrinsicSize.Max)
  with spacedBy(10.dp); every child weight(1f).fillMaxHeight() (the tile
  itself also applies fillMaxHeight, so rows without IntrinsicSize.Max
  still match heights), RoundedCornerShape(16), 12.dp padding, vertical
  SpaceBetween so icon/label, big number and caption align to the pixel.
- **UniformCarouselTile** — horizontal-scroll cards locked to an exact
  width + height with Spacer(weight(1f)) pushing the bottom action /
  progress row to the bottom edge.

### Where each archetype landed

| Screen / section | Archetype | Notes |
|---|---|---|
| Home quest rows (CompactQuestRow) | UniformRowBlock | Badges, rollover chip, click preserved |
| Home HUD (level/coins/streak) | UniformStatTile row | V24 dedup kept: each number still appears exactly once; XP bar below |
| Home suggestion card | (custom card, restyled text) | 3-option cycle + paired reward (Pillar 2) |
| Store Today's Treats, Fresh This Week | UniformCarouselTile 156x188 | Was variable-height PickCard (150 wide) |
| Store Universal Rewards, Recommended for You, For You Now, Almost Yours, Your Wishlist, Browse the Store | UniformGridTile (TreatTile) | All inside the existing LazyColumn root, rows as keyed lazy items with namespaced keys (`everydayrow-`, `recrow-`, `foryourow-`, `almostrow-`, `wishrow-`, `browserow-`); RewardCardV4 deleted, its content moved into grid tiles |
| Store AI Concierge Picks for You | UniformGridTile (ConciergeTile) | Same 216.dp geometry + reason badge |
| Store Dream Rewards | (row, geometry unified) | 18.dp radius, title Ellipsis; locked rows keep their layout |
| Store Season of Real Life, Exchange, Forge, ceremony, album, recent | Unchanged | Not in the brief's grid/carousel lists; all behaviours preserved |
| QuestBoard rows (TimelineRow inner card) | RowBlock geometry | 18.dp radius, 1.dp 0.65 border, 12.dp padding, Ellipsis title; timeline column + proof line kept, so height stays intrinsic (see adaptation) |
| QuestBoard Your Goals | UniformCarouselTile sizing 236x118 | Width 230→236, height locked 118, Spacer(weight) pushes the bottom line down |
| ChallengesScreen rows | RowBlock geometry | 18.dp radius, 1.dp 0.65 border, 12.dp padding, Ellipsis title; height intrinsic (instructions are tall) |
| Lost rows (LostBubble) | RowBlock geometry | 18.dp radius, 1.dp 0.65 border, 12.dp padding, Ellipsis titles |
| Lost AlertStats | UniformStatTile | |
| Purchases VoucherCard / HistoryRow | RowBlock geometry | 18.dp radius, 1.dp 0.65 border, 12.dp padding, Ellipsis titles |
| Purchases TasteStats | UniformStatTile | |
| Progress Recap cards | UniformStatTile | Week/month: label + "N done" + "X XP" caption |
| Profile "Your best" / Stat tiles | UniformStatTile | (ProfileStat delegates to it) |
| FieldDetail StatBubbles | UniformStatTile | |
| Progress Insights / SectionCards, Profile Roadmap strip, QuestDetail, Create | Unchanged layouts | Chart containers and detail screens keep their layouts; typography/overflow audit applied only where blocks were touched |

### Spacing

16.dp screen padding, 12.dp vertical spacing between sections, 10.dp
grid gaps wherever layout was touched. Screens otherwise left alone
were not re-padded.

### Adaptation the real code forced (Pillar 1)

Forcing a fixed 84.dp height onto rows whose real content is taller
would CLIP text: Challenge rows carry multi-line instructions plus a
button; VoucherCards carry a countdown pill plus a full-width REDEEM
button; QuestBoard timeline cards carry title + field/difficulty pills
+ status line + an optional proof line. Those rows therefore use the
UniformRowBlock GEOMETRY (18.dp radius, 1.dp accent border at 0.65
alpha, 12.dp padding, Ellipsis titles) with intrinsic height instead of
the fixed 84.dp height. Only rows whose content was verified to fit
(Home quest rows: title + meta + one badge line) use the fixed 84.dp
UniformRowBlock itself. This is a deliberate, documented deviation, not
an oversight — clipping real content would be worse than a taller row.

### V26-FIXED performance work — all preserved (verified by grep)

StoreScreen root is still a single LazyColumn (no verticalScroll
Column anywhere in the file); all derived lists are still remembered on
their exact inputs (36 remember() calls); CascadeEntrance is still
capped to the first 8 browse tiles (`tileIdx < 8`); all lazy lists are
keyed with namespaced keys; the ceremony dialog is still hoisted to the
root Box overlay. The concierge list is a remembered derivation, not
recomputed per recomposition. No new heavy animations, no new
dependencies.

## Pillar 2 — Proactive AI Recommendation Engine (100% on-device)

No network, no LLM, no new tables. New code lives in
`BrainEngine` (`core/engine/Brain.kt`); `RewardEngine.dailyDynamic`
(`core/engine/Engines.kt`) was updated as described below.

### Real catalog category mapping (verified from rewards_catalog.json)

129 items, 16 real categories: Everyday Fun (14), Music & media (10),
Creative making (10), Curiosity & play (10), Rest & senses (10),
Food & Drink (10), Fun (9), Outings (9), Social connection (8),
Self-Care (8), Small Luxuries (7), Treat Bundles (6), Learning (6),
Rest (5), Social (5), Play & movement (2). The brief's names
("Music & media", "Rest & senses", "Curiosity & play",
"Creative making", "Play & movement", "Social connection") DO match
real categories; "universal/everyday treats" is not a category but the
`universal`/`everyday` tags. Scoring uses case-insensitive
contains-matching against the REAL category/tag/name/description
strings — no category was invented. Mapping used:

- Restorative = category contains rest / self-care / food / music
  (covers Rest, Rest & senses, Self-Care, Food & Drink, Music & media)
  plus energyImpact <= 0.
- Playful/creative/curiosity/social = category contains fun / creative
  / curiosity / social / play / everyday / learning.
- "Universal/everyday treats" = tags contain `universal` or `everyday`.

### Scoring (brief weights, unchanged)

- Player interests + hobbies (comma-separated keywords) matching
  reward name/category/tags/description → **+35**.
- Loved categories (any purchase with rating >= 4 OR funScore == 3 OR
  again == 2) → **+30**.
- Disliked (rating in 1..2 OR again == 1) → **−100 and filtered out**
  of Slots 1–2 and the concierge entirely.
- Cooldown: a reward purchased within its cooldownDays → **−40**
  (de-prioritized, not excluded).
- Just-cleared context: long/hard quest (minutes >= 45 OR difficulty
  >= HARD) boosts restorative categories **+40** and energyImpact <= 0
  **+15**; quick/easy quest (minutes <= 30 AND EASY/MEDIUM) boosts
  playful/creative/curiosity/social **+40**.
- Field complement: ACADEMIC/CAREER/FINANCIAL (mental load) → rest /
  music / movement / food **+30**; FITNESS (physical) → Self-Care /
  Rest / food **+30**; DISCIPLINE/PERSONAL_GROWTH → Fun / creative /
  social **+30**.
- Universal/everyday tag → +10 (small tie-breaker toward treats).
- Determinism: every sort ends in (score desc, day-seeded id hash,
  price, id). Same inputs → same picks. No Random shuffling of final
  picks anywhere in the new code.

### `BrainEngine.recommendActivitiesForPlayer(...)` — 3 distinct picks

- Slot 1 "Instant Joy (Buy Right Now)": affordable (price <= coins),
  preferring a 10–50 coin universal/everyday treat; reason is "Earned
  with this quest's coins!" when the price fits inside the just-cleared
  quest's own coin award, else the context/hobby reason.
- Slot 2 "Perfect Match for Your Taste": highest-scoring unlocked reward.
- Slot 3 "Next Goal Treat (Almost Yours)": unlocked only, priced in
  (coins+1)..(coins+60), else the closest price above coins, with an
  "Only N coins away" reason.
- Locked rewards (levelGate > level) NEVER appear in Slots 1–2; Slot 3
  is unlocked rewards only. Prices use Formulas.rewardPrice(base,
  rarity, 0) — the same price StoreScreen's priceOf() uses.

### QuestClearedScreen — "✨ AI Picked for Your Break" (most important)

Placed inside the real Stage 5 finale content (the stage>=5
AnimatedVisibility block that renders the GlassQuestCard — no stage
numbers were invented; OFF mode and tap-to-skip still jump straight to
stage 5). It shows 2–3 uniform recommendation cards (UniformRowBlock:
reason badge, icon, title, description snippet with Ellipsis, coin
price) tailored to the just-cleared quest, using the player's coins
AFTER the quest's awards (ProgressionEngine upserts before navigating
here). Each card has a 1-tap **"Buy & Enjoy (N 🪙)"** button that buys
immediately ON this screen — it does NOT navigate to the Store. The buy
replicates Store's buy() EXACTLY: player copy+upsert (coins − price),
PurchaseEntity(rewardId, pricePaid = price, expiresAt = now +
Formulas.expiryDays(rarity) days — COMMON 3 / UNCOMMON 5 / RARE 7 /
EPIC 14 / LEGENDARY 30), TransactionEntity(kind = "COIN", amount =
−price, reason = "Reward voucher: <name>"). After a buy the card shows
"✓ Added" and the section shows "✓ Added to your vouchers — go enjoy
it!". If coins are insufficient for a card, its button shows the price
and is DISABLED — coins can never go negative.

### HomeScreen — smarter suggestions

The suggestion card now cycles through **3 smart quest options** with a
"🔄 Next idea" button (index state, 0→1→2→0), from
`BrainEngine.smartQuestOptions(quests, goals)` — real player data, not
a generic label:

1. Quietest field today (fewest open today, tie-break fewest done) —
   30 min.
2. Field of the nearest-deadline live goal (the +10% goal-boost rule) —
   45 min.
3. Long-term most-neglected field (fewest completions ever) — 20 min.

All three fields are distinct, and titles name the field's real
activity ("Study sprint — Academic", "Quick workout — Fitness", …).
Below the title, the **Paired Reward Motivation** line reads:
"Finish this quest (+N 🪙) to unlock '[Recommended Treat Name]'
tonight!" where N is the Formulas.taskCoins estimate for that
suggested quest (EASY, on-time) and the treat is the top
recommendActivitiesForPlayer pick for that quest's context. "Add it"
still creates the quest exactly as before (EASY, starts in an hour,
goal-linked, reminder scheduled inside try/catch).

**Spec honesty (explicit):** the app's spec hides exact worth for
CREATED quests. This coin preview appears ONLY on the suggestion card
for a not-yet-created quest, as the brief explicitly requested.
Created quests keep hidden worth — nothing on QuestDetail or anywhere
else reveals a created quest's coin value.

### StoreScreen — "AI Concierge Picks for You"

The new section sits between "Recommended for You" and "Aegis Shield
Forge" (always visible, not hidden inside the loved-categories block),
as 2-column UniformGridTile rows with namespaced keys
(`conciergerow-<id>`). It uses `BrainEngine.conciergePicks(...)` —
FIVE picks, each with a 1-line reason badge:

1–2. **Relevant for You** — taste only (hobbies/interests, loved
   categories); reasons like "Matches your hobby" / "Because you love
   Music & media".
3. **Post-Quest Recovery** — scored against today's most recent
   completed quest; reason like "Great after today's Fitness quest"
   (falls back to a restorative pick when nothing was completed today).
4. **Discovery** — a reward from a category the player has never
   purchased; reason "New category to try".
5. **Rare / Special** — highest rarity first, then taste score; reason
   "A rare one to aim for".

Buy/wishlist actions are the section's own buy()/toggleWishlist(), so
prices, expiry, ceremony and wishlist behaviour are identical to every
other Store section. The old daily rotation (dailyPicks → For You Now /
Almost Yours) is untouched.

### RewardEngine.dailyDynamic — TODO V2 resolved

The real code DID contain the TODO V2 comment and
`eligible.shuffled(Random(daySeed))`. dailyDynamic is not actually
called by StoreScreen (the Store builds its own `dynamic` list), so
changing it changes no Store behaviour. It now returns a deterministic
category-spread composition (one cheapest pick per category first,
then the highest-rarity remaining reward, daySeed only breaking ties)
and the TODO is gone. The full taste-aware composition lives in
BrainEngine.conciergePicks, because dailyDynamic's signature carries no
player or purchase history to score taste with.

### Adaptations the real code forced (Pillar 2)

- **Real buy() expiry logic** (not assumed): expiry = now +
  Formulas.expiryDays(rarity) * 86_400_000, COMMON 3 / UNCOMMON 5 /
  RARE 7 / EPIC 14 / LEGENDARY 30 days; ledger reason
  "Reward voucher: <name>"; price = rewardPrice(base, rarity, 0).
  Cleared replicates all of it field-for-field.
- **Real Brain/RewardEngine structures**: there was no separate "AI"
  module — recommendations were added as BrainEngine functions beside
  suggestQuest (which is kept untouched for compatibility) and the
  V24 Coach v3 thoughts (untouched).
- **Real Cleared stage structure**: stages are 0..5 with stage 5 as the
  finale (OFF mode and tap-to-skip jump to 5). The AI section lives
  inside the stage>=5 block, so it never appears mid-celebration.
- **Real suggestQuest signature**: suggestQuest(quests) returns one
  SuggestedQuest; the new smartQuestOptions(quests, goals) is a
  separate function — the old one still exists and still works.
- **Real catalog vs brief names**: see mapping table above; scoring
  contains-matches real strings rather than assuming the brief's
  category list.
- **Concierge slot count**: brief said "4-slot" but listed five slots;
  five were built and the section title says "Five smart picks".

## V27 features — all survive (verified by grep/diff)

Recurring quests (repeatRule/repeatDays/seriesId/seriesStreak/subtasks,
MIGRATION_9_10, auto-spawn on completion and on settle), rollover
"↪ Follow Tomorrow" + "+30m"/"+1h" snooze on QuestDetail, routine
templates on Create, subtask checklists (Subtasks.parse/serialize/
count), Daily Activity Reminders (DailyActivityPrefs, own prefs file,
+5 coins on check-off with ledger entry), QuestBoard "Routines" filter
chip, Coach habit-chain lines, Home "↪ Tomorrow" quick rollover,
series pill + "Stop repeating", Aegis shields (CelebrationPrefs),
Store Forge card (150 coins), 9-axis radar on Profile, Sanctuary
pause mode, persistent voucher favourites, FocusBattleRing +
OverdriveActionButton on QuestDetail, Next Treat strip on Home,
dual-curve anatomy + scanline + node mini-levels (V13 node geometry
and V19 pre-coloured anatomy_red/yellow fill untouched — no
ColorFilter.tint anywhere near the anatomy cutout). QuestDetailScreen
and CreateQuestScreen are byte-identical to V27.

## Strict-rule compliance (verified by grep)

- Zero `setExpedited` in the whole app source. ReminderScheduler
  calls in touched code remain inside try { } catch (_: Exception) { }.
- `FastOutLinearInEasing` only — zero occurrences of the bare
  `FastOutLinearEasing` string outside the correct name. (The two
  `initialValue` hits in Components.kt are pre-existing
  InfiniteTransition.animateFloat calls in BiometricAnatomyScanner,
  where initialValue IS legal; no animateFloatAsState call in V28
  code uses initialValue.)
- No `padding()` overload mixing, no Brush+Color mixing in one
  conditional background(), no extension called by fully-qualified
  path, no @Ignore annotation on any computed function (the one
  "@Ignore" text hit is a pre-existing comment in Entities.kt
  explaining why @Ignore must NOT be used), Field enums UPPER_SNAKE,
  weight() only inside RowScope/ColumnScope.
- WorkManager: no new schedules were added, so no new schedule call
  needed wrapping; the existing wrapped calls are untouched.

## Verification (before reporting done)

- String-aware brace/bracket/paren balance: **0/0 across all 14
  modified files** (Components, Brain, Engines, HomeScreen,
  QuestClearedScreen, StoreScreen, QuestBoardScreen, LostScreen,
  ChallengesScreen, PurchasesScreen, ProfileScreen, FieldDetailScreen,
  ProgressScreen, build.gradle.kts).
- Import sweep per file: every new symbol imported (see §0.2).
- Greps: zero setExpedited; zero bad FastOutLinearEasing; zero
  initialValue on animateFloatAsState; zero @Ignore annotations;
  versionCode 280 / versionName "28.0.0-v28"; DB version still 10;
  NO migration added (database package byte-identical to V27).
- Diff vs LifeQuestV27 limited to exactly the intended files:
  build.gradle.kts (version lines only), Components.kt, Brain.kt,
  Engines.kt, HomeScreen.kt, QuestClearedScreen.kt, StoreScreen.kt,
  QuestBoardScreen.kt, LostScreen.kt, ChallengesScreen.kt,
  PurchasesScreen.kt, ProfileScreen.kt, FieldDetailScreen.kt,
  ProgressScreen.kt. Nothing else differs.
- NOT verified (honest): the project could NOT be compiled here (no
  Android SDK on this machine), and on-device behaviour (install,
  Store open time, recommendation quality on a real catalog profile)
  was not measured. The user should build V28 in Android Studio and
  confirm on their phone; any V27 compile issue would surface in the
  V28 build too, since V28's changes are additive on V27's code.
