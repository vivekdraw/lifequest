# WHAT'S NEW — LifeQuest V25.1 (25.1.0-v25.1, DB v9)

A new-style version built from the pasted upgrade suite — carefully
adapted to the real app, not pasted blindly. The paste claimed to be
drop-in; it was not. Every adaptation below is deliberate, and every
guardrail from V25 holds: DB stays v9 (no schema change), no new
dependencies, no internet permission, Compose built-ins only, all V25
animations intact, V24-FIXED reminder fix intact.

## Where each new piece is visible

- **Every screen change** — all navigation now uses the new motion
  suite: 320 ms fade + rise + slight scale-in when entering, 200 ms
  fade + scale-out when leaving (was 300/150 ms plain fades).
- **Profile hero** — the static anatomy picture is now a Biometric
  Anatomy Scanner: the figure breathes gently, radar rings pulse
  behind it, and a laser scanline sweeps over it. Its status comes
  from the SAME today-health computation Today uses: no dead quests
  and nothing pending = OPTIMAL (green figure); pending quests =
  CAUTION (yellow figure); any dead quest today = CRITICAL (red
  figure). Today itself is untouched — its approved anatomy, node
  positions, node sizes, and red-climb fill are exactly as before.
- **Quest Cleared** — clearing a quest now plays a full-screen
  celebration: an expanding energy shockwave ring plus 75 physics
  particles with gravity and drag (~1.6 s), instead of the two
  confetti bursts. The finale card (goal-boost note, Coach thought,
  buttons) is now a glass card with a neon green rim.
- **Store Browse grid** — treat tiles now cascade in staggered,
  row by row, instead of appearing all at once. The Wishlist grid
  and QuestBoard are unchanged (QuestBoard already staggers).
- **Store season milestones** — each milestone's thin progress line
  is now a neon bar: gradient fill with a glowing spark at the tip,
  same progress value as before.
- **Today coin pill** — the coin number now counts up/down
  animatedly when your balance changes, instead of jumping.
- **Profile celebration chips** — Full / Calm / Off chips now press
  with a tactile scale-down + slight 3D tilt, instead of a flat tap.
- **For future use (in the code, not yet on a screen)** — a snappy
  spring, a heroic bounce spring, and a holographic shimmer sweep
  for rare cards are ready in the motion suite.

## Adaptations made vs the pasted suite (and why)

1. **Motion.kt was MERGED, not replaced.** The paste replaced the
   whole file, which would have deleted `Motion`, `CelebrationMode`,
   `CelebrationPrefs`, and `rememberCelebrationMode` that screens
   import. All V25 code stays exactly as it was; the new
   `LifeQuestMotion`, `bounceClick`, `CascadeEntrance`, and
   `holographicShimmer` were added below it.
2. **Explicit imports everywhere.** The paste used wildcard imports
   (`animation.*`, `runtime.*`) and one broken import
   (`animation. Crossfade` with a space). All imports are explicit,
   project-style, and verified present in their files.
3. **No `FastOutLinearEasing`.** The paste never used it, and none
   was introduced; exits use the real `FastOutLinearInEasing`.
4. **No `initialValue` in `animateFloatAsState`.** The pasted
   suite's entrance animations relied on patterns that are legal
   only where they belong: `InfiniteTransition.animateFloat` (used
   by the shimmer and the scanner) legally takes `initialValue`,
   and that is the only place it appears. All
   `animateFloatAsState` calls use target values only.
5. **No `Random` particles.** The pasted burst used
   `kotlin.random.Random`. Every particle here is derived
   deterministically from its index (golden-angle spread), matching
   the app's existing ConfettiBurst standard — same burst every
   time, no surprises.
6. **No invented data.** The paste's wiring snippet used
   `userHpPercent`, `quest.xpReward`, and `onQuestClick` — none of
   these exist in this app (there is no HP, and quest worth is
   deliberately hidden until cleared, per spec). All wiring uses
   real fields: today's dead/pending counts for scanner status,
   `RewardEntity.rarity` is NOT claimed anywhere (the Cleared
   finale card has no reward entity, so `isRare = false` and
   `onClick = null` because its buttons already handle clicks).
7. **No nested clickables, no doubled animations.** The glass card
   on Cleared has `onClick = null` (its buttons click, not the
   card). CascadeEntrance went to the Browse grid only, not
   QuestBoard (which already staggers). Season bars changed, but
   the Today HUD bar and Cleared bar keep GhostXpBar. The two
   ConfettiBursts were removed from Cleared when the overlay
   arrived (ConfettiBurst code itself stays in the file).
8. **Scanner glow colours follow the app, not the paste.** The
   paste used cyan/amber/crimson; the scanner uses the app's own
   health colours (green / gold / penalty red) so the Profile hero
   always agrees with Today.
9. **Removed dead code from the paste's path:** the unused
   `Motion.playful()` / `routine()` helpers from V25-FIXED stay
   removed; the new suite's springs are used where specified.
10. **Home anatomy untouched.** Nothing in `HomeScreen`'s
    `AnatomyStage`, node geometry, or V19 fill was modified — only
    the coin pill's number rendering changed.

## Audit

- String-aware balance scanner: 0/0 across all `.kt` files.
- Grep-verified: zero `FastOutLinearEasing`, zero `initialValue`
  in `animateFloatAsState` (the only `initialValue` uses are the
  legal `InfiniteTransition.animateFloat` ones), zero qualified
  `foundation.clickable(` calls, zero `setExpedited`, zero
  `kotlin.random`, zero invented fields.
- Diff vs LifeQuestV25: only the intended files changed
  (build.gradle.kts version, MainActivity, Motion, Components,
  Celebrations, Home, Store, Profile, Cleared). QuestBoard,
  Formulas, node geometry, V19 fill, rewards catalog (129 entries),
  voucher expiry, exchange rates, season milestones, loyalty rule,
  doom tiers, quest lifecycle, Commit hardening, Coach v3
  label-free rule, and V24 dedup structure are all untouched.

## Honest note

This could not be compiled here (no Android SDK on this machine),
so please build it on your Mac and report any error the same way.
