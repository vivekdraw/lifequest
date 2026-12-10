# LifeQuest V23 — the demo, imported into the real app (23.0.0-v23)

Built from V22-FIXED. Database stays v9. No new tables, no migration, no new
dependencies, no internet permission. Every new feature below is UI over data
the app already had. Nothing was removed — every old section, card and button
is still there.

## In simple words, per screen

### Today (Home)
- KEPT: your own anatomy figure and field icons, exactly as they were — the
  demo's simpler figure and icons were NOT copied, because you said yours are
  better. The figure, node positions, health fill, Coach and suggestion are
  untouched.
- ADDED at the top: "Good Morning" / "Good Afternoon" / "Good Evening"
  (morning 5–12, afternoon 12–17, evening otherwise), and a profile bubble at
  the top-right that opens your Profile.
- ADDED under the level bar: a small stats strip — day streak, coins, quests
  done, and today's open quests.

### Quests (Quest History)
- KEPT: everything — stats strip, Goals section, date strip, filters, the
  full timeline list, the "N quests on this page" bubble.
- ADDED: a Challenges section inside Quests showing your open challenges
  (tap one to open the Challenges page); a search box for quest titles;
  a recap strip (this week / this month: quests done and XP); an "On This
  Day" card showing a quest you cleared on this date in a past year, with a
  Hide button that hides it for this session only (nothing is deleted).
- Quest cards now show field and difficulty as coloured bubbles.

### Create Quest
- KEPT: everything — required * marks, Notes, extra-reminder chips,
  goal-alignment card, Coach hint, exact clock time, difficulty locks,
  save → Home, and the Commit safety net.
- ADDED only looks and motion: picked minute chips, field cells and
  difficulty cards gently grow when selected, and every card got a soft
  accent glow frame. Zero behaviour change.

### Quest Mode (single quest page)
- KEPT: all logic — status actions, evidence capture, recovery and penalty
  bubbles, proof photos, cleared flow, delete rules.
- ADDED design: a glowing hero header in the quest's field colour, an
  evidence-state row ("Start ✓ captured / End · waiting"), rounded action
  buttons, and a celebration card when a quest is cleared.

### Store
- KEPT: every V22 section and all logic — Today's Treats with the midnight
  countdown, Featured This Week, Weekend Special, Browse grid with chips,
  search, Affordable/Wishlist toggles and sorts, Season nodes, Memory Album,
  Wishlist grid, tier ceremony + Share-plan, Exchange, Coach pick, For You
  Now / Almost Yours / Dream / Recommended / Recent. Prices and the 129
  rewards are untouched.
- ADDED: a "Fresh This Week" row (a new weekly set every Monday, picked by
  an offline weekly seed, since rewards carry no date); a tier filter
  (Common → Legendary) and a "Tier" sort in Browse; a bright tier-coloured
  glow bar across the top of every treat tile.

### Progress
- KEPT: Character tab, Analytics tab, stat tiles, weekly/monthly charts,
  month calendar, badges.
- ADDED: recap cards (this week / this month), a tappable year heatmap
  (GitHub-style grid of the last 364 days — tap a day to see its quests
  and XP), and a hideable "On This Day" card.

### Purchases (voucher wallet)
- KEPT: all logic — voucher expiry rules, redeem confirmation, star rating
  and fun/again/worth feedback, taste stats. Expired vouchers are still
  archived, never deleted. All bottom-bar buttons are unchanged — unlike
  the demo, Purchases keeps its own dedicated button.
- ADDED: three tabs with counts — To enjoy / Enjoyed / Expired; vouchers
  sorted soonest-expiring first; staged countdown colours (red under 24
  hours, amber 24–72 hours, green beyond); a 24-hour urgency banner and a
  7-day warning banner; a "New this week" row (bought in the last 7 days);
  search, tier filter, and favourites (heart on each voucher + a
  Favourites-only toggle).

### Lost (recovery)
- KEPT: doom tiers, recovery plan, challenges, 7-day dots, soonest-recovery
  box, all logic. Nothing about how quests die or recover changed.
- RESTYLED ONLY to look like an emergency: bright emergency-red hero
  gradient, red/amber hazard stripes above the hero, the doom box and the
  dead section, thicker red borders, a red URGENT pill on the quest that
  dies first, and a stronger danger meter. Black background stays, text
  stays readable.

### Profile
- KEPT: header card, "Your best", notifications help, journey card, stat
  tiles, About-you form, difficulty unlocks, privacy note.
- ADDED the demo profile design: a 24-segment XP bar with a next-rank
  preview; a full rank ladder (Starter → Godlike) with "YOU ARE HERE";
  8 ability cards showing score, mini-level, field quests and score to the
  next mini-level — tap one to open that field's page; a badge cabinet
  (earned badges in gold, locked ones as grey silhouettes with the plain
  unlock rule written out, grouped by theme); an expanded "Your best"
  (best day + longest streak, computed from your quest dates); a year card
  (this year's quests and XP); a roadmap strip (next rank, next badge,
  next difficulty).

## Honest notes and things deliberately NOT added
- The demo's simpler anatomy and icons were not imported — you prefer the
  app's own. The V13-approved node positions and the V19 fill are untouched.
- The demo had no dedicated Purchases button. The app keeps all its buttons;
  the bottom bars are exactly as they were.
- The research idea of a rest / holiday / illness flag that pauses recovery
  windows and the doom meter was NOT added: it would change quest lifecycle
  rules, and V23 was scoped as additive UI only. It is a candidate for a
  later version with your go-ahead.
- Purchases favourites are session-only (they reset when the app restarts)
  because no database change was allowed in V23.
- Profile ability cards say "score to next mini-level" rather than "XP to
  next level" because abilities run on score (0–100), not XP.
- Store "Fresh This Week" rotates by week (new every Monday) rather than by
  a "new item" date, because rewards carry no date.
- Spec formulas, quest lifecycle, Commit safety net, evidence handling,
  store buy/ceremony logic, season milestones, loyalty rule, doom tiers,
  voucher expiry rules and rewards_catalog.json (129 entries) are all
  untouched.

## Audit result (static only — please read)
- No Android SDK exists on this machine, so the app could NOT be compiled
  here. This must be built on your Mac, like every version before it.
- Static audit passed: the string-aware scanner (skips strings, chars and
  comments) reports balance 0/0 across all Kotlin files, with no duplicated
  lines from span edits. Every new symbol was checked against its file's
  imports; shared values were hoisted to function tops; no Brush/Color
  mixing in one background; no padding-overload mixing; weight() only
  inside Row/Column scopes; enum cases in UPPER_SNAKE; no colour-filter
  tinting on cutouts.
- Changed files only: build.gradle.kts (version), MainActivity.kt (one line:
  Profile now receives nav), and the 9 screen files listed above. Everything
  else is byte-identical to V22-FIXED.
