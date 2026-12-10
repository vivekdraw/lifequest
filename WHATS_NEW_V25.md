# LifeQuest V25 — What's New

**Version:** 25.0.0-v25 (versionCode 25) · **Database:** v9, unchanged — no
schema change, no new tables, your saved data is safe. **No new
dependencies, no internet permission, fully offline as always.**

Base: LifeQuestV24, including the V24-FIXED reminder fix. Verified before
building: `Reminders.kt` contains **zero** `setExpedited` lines (the
delayed+expedited combination throws at build time — that was the V24
"Add it" crash, and it stays fixed).

## The idea

V24 cleaned the app up. V25 makes it feel alive — but in the same strict
hierarchy the animation research recommends: tiny instant feedback for
every tap, a short staged reveal for a finished quest, and a full-screen
takeover ONLY for a level-up. Everything is built with Jetpack Compose's
own animation tools (springs, count-ups, Canvas particles). No Lottie,
no Rive, no downloads.

## The new setting: Celebrations (Profile screen, bottom)

- **Full** (default): everything below.
- **Calm**: short fades only — no confetti, no light rays, no pops.
- **Off**: instant state changes, no celebration animation at all.
- Stored on your phone (SharedPreferences). Every celebration longer
  than a second is **tappable to skip** — nothing ever traps you.

## What was added, and where it plays

**Every minute (these make the app feel alive):**
1. **Spring checkmark pop** — the check on a completed quest row in Quest
   History springs in with a little overshoot (~350 ms).
2. **XP/coin count-up + flying "+N XP"** — on the Quest Cleared screen
   the numbers tick up from 0 with ease-out (~900 ms) while "+N XP"
   floats up and fades.
3. **XP bar with a pale ghost-gain segment** — the Today HUD bar and the
   Cleared screen bar now fill with a pale ghost showing the gain still
   to come, then settle (~800 ms).
7. **Streak flame pulse + calendar-cell fill** — the 🔥 streak number on
   Today pulses once when your streak grows; today's cell on the Progress
   year heatmap pops when its first quest of the day lands.
10. **Screen transitions** — all screen changes now use the same
    300 ms enter (fade + small slide) / 150 ms exit, so moving from a
    quest card to its detail page feels like one continuous move. The
    detail page's field-colour hero matches the card's colour. (Built
    with NavHost's own transitions, not the experimental shared-element
    API, so the build stays safe.)
11. **Staggered list + skeleton** — Quest History rows fade/slide in
    staggered on first load (rows finish in ~1 s total); while the
    first data is arriving, shimmer skeleton rows show instead of a
    blank page.

**Celebration depth:**
4. **Canvas confetti burst** — a small burst on every quest clear; a
   bigger double burst when it was the last open quest of the day
   ("All of today's quests done").
5. **Staged quest-cleared sheet** — the Cleared screen now reveals in
   order: checkmark pop → title → count-up → bar fill → reward card,
   staggered ~220 ms apart. Tap anywhere to jump to the end.
8. **Season node glow + unlock ripple** — in the Store's Season track,
   a milestone you can claim pops once when the Store opens; the
   moment you claim one, an expanding ring ripples out from its node.
9. **Reward card flip** — the claim ceremony card now flips from its
   "?" back to the reward's face (450 ms), like turning over a card
   you earned.

**Rarest moment, most polished:**
6. **Level-up takeover** — when a clear pushes you up a level, the
   screen dims, slow golden light rays turn, your new level badge
   springs in, and before/after stats (XP, coins) stagger in. Tap
   anywhere (or the button) to dismiss.

Also: primary buttons on the Cleared screen now shrink to 0.97 while
pressed (150 ms) for instant tap feedback; other buttons keep the
built-in Material ripple.

## Motion tokens used (same everywhere)

Press 150 ms · small change 250 ms · screen change 300 ms · celebration
~900 ms · confetti ~1100 ms · takeover 3–5 s, skippable. Easings:
standard FastOutSlowIn, enter LinearOutSlowIn, exit FastOutLinear.
Playful pops use a spring with damping 0.6 (gentle overshoot); routine
UI uses damping 1.0 (no bounce).

## Deliberately NOT added

No loot-box/gacha openings, no near-miss teases, no pay-to-win
sparkle, no shaming animations for missed days, no unskippable
celebrations, no flashing FOMO badges. Quests and rewards stay real;
nothing fictional was introduced.

## Untouched, as required

Formulas, V13 field-node geometry, V19 anatomy fill, the 129-reward
catalog, voucher expiry rules, exchange rates, season milestones, the
loyalty rule, doom tiers, quest lifecycle, Commit hardening, the V24
dedup structure (each fact still has exactly one home screen), Coach
v3's label-free rule (no tone names anywhere), and the V24-FIXED
reminder fix. All V24 features stay.

## Audit result

- String-aware balance scanner over all 29 Kotlin files: **0/0**
  (braces, parentheses, brackets all balanced).
- Import sweep: every symbol added to an edited file has its import in
  that same file; no duplicate imports; no `weight()` outside a
  Row/Column scope; no mixed Brush/Color conditional backgrounds; no
  mixed padding overloads.
- Diff vs LifeQuestV24: only the intended files changed
  (build.gradle, MainActivity, Cleared, Home, Profile, Progress,
  QuestBoard, Store) plus two new files
  (`core/ui/Motion.kt` — tokens + celebration setting,
  `core/ui/Celebrations.kt` — all animation pieces).

## Honest note

This could NOT be compiled here — there is no Android SDK on this
machine. Please build it on your Mac and send any error screenshot the
same way as before. The animations are all Compose built-ins, so they
should compile cleanly, but the phone is the real test for how they
feel: if anything drops frames on your TECNO, tell me which animation
and I'll cut its particle count first.
