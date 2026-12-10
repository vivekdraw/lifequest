# LifeQuest V24 — What's New (24.0.0-v24)

Three things only, done properly. Nothing else was added, and nothing
good was removed — things were only moved to the one screen where they
belong, or merged so they stop repeating.

> Honest note first: this version was checked very carefully on this
> machine (every screen read, every bracket and import checked), but it
> could NOT be compiled here because this machine has no Android SDK.
> Please build it on your Mac exactly like the last versions. If the
> build shows any error, send a screenshot of the error and it will be
> fixed the same way as before.

Database stays version 9. No new permission, no internet, no new
library. Your quests, coins, XP, purchases and wishlist are untouched.

---

## 1. No more repeated things on different screens

I opened the app as a user, screen by screen, and wrote down every fact
that showed up in more than one place. The new rule is simple: **every
fact has ONE home screen where its full section lives. Any other screen
may show at most one short line that you can tap to jump to that home
screen — never a second full section.**

### What moved where (and why)

**Today screen — one HUD, each fact exactly once.**
Before, Today showed your level twice (the pill bar and the level bar),
your coins twice (the pill bar and the stats strip), and your streak
twice (the pill bar and the stats strip). Now there is ONE compact card
under the greeting: level + XP bar + "N XP to next level" + coins +
streak, each shown once. The separate stats strip is gone. The greeting
and the profile bubble at the top-right stay exactly as they were, and
the anatomy figure and its icons were not touched at all.

**Profile entry — only the top-right bubble now.**
Before, you could open Profile two ways: the bubble at the top-right of
Today AND an item in the bottom bar. Now only the top-right bubble
opens Profile. The bottom bar is: Today · Quests · + · Store ·
Progress. Progress takes the freed slot because it is already a real
destination. If you would rather have the Profile item in the bar
instead of the bubble, say one word and it will be flipped back — the
change is one small piece of code.

**Progress vs Profile — two different jobs now.**
Before, both screens showed ability cards, badges, "Your best", rank
ladders and XP bars, so they felt like the same screen twice.
- **Progress = TIME view only.** Charts, the year heatmap, recap cards,
  weekly trends, streak history, and On This Day. Everything about
  *when* you did things lives here.
- **Profile = IDENTITY view only.** Your rank + segmented XP bar +
  next-rank preview, the rank ladder, the 8 ability cards, the badge
  cabinet, the expanded "Your best" card, and the roadmap strip.
  The year card on Profile is now one tappable line: "YEAR so far: N
  quests · M XP — see your year in Progress →". No second heatmap, no
  weekly chart, no recap cards on Profile.
- Progress now starts with one tappable line: "See your character →"
  which opens Profile. Profile now carries a still picture of the
  anatomy figure (the live animated fill stays only on Today, where it
  belongs).

**Quests screen — quests only.**
The stats strip (Done this week / Open today / Lost total) is gone —
it only repeated Today, Progress and Lost headlines. The recap strip is
now one tappable line: "This week: N done · M XP — full recap in
Progress →". On This Day moved out of Quests completely — it lives on
Progress now. Quests, Goals, Challenges and History themselves are all
still there, untouched.

**Store — coins shown once.**
The coin balance appears once, in the hero at the top. Prices on cards
and "Earn X more" bars are the Store's own job, so those stay. The
Store's Coach boxes (two of them before) are merged into one — see
Coach below.

**Lost — recovery only.**
Lost keeps its own job: the doom meter, the recovery plan, and the
counts of quests in recovery and dead. It no longer restates totals
that belong to Quests. One small wording change: the top band of the
meter used to say "DOOMED". It now says **"Overloaded"** — same meter,
same rules, kinder word, matching the language the research suggested
(missed / in recovery / expired, never failed or doomed).

**Kept exactly as they were (their own job, not duplicates):**
Purchases' taste card (your redeemed count, coins spent, average
rating) — that is the wallet's own summary. The Lost hero counts.
The Quest Cleared reveal lines ("You are now Level X · Balance N
coins") — that is the celebration screen's own moment. Goals,
Challenges and Field Detail had no stats blocks, so nothing changed
there. Quest detail and Create show only that one quest's own data.

---

## 2. Coach v3 — a companion that actually watches your life

The old Coach picked a fixed style label (motherlike, teacherlike,
harsh, soft) and showed that label on screen. **All tone labels are
gone, everywhere.** There is no "motherlike" or "teacherlike" text left
in the app. The Coach now speaks in one plain quote-style bubble with
a 💬 mark and the word "Coach" — no label, no coloured tone chip.

**What the Coach now knows (all from your existing data, nothing new
stored):** your level and XP to the next rank; your coins; your current
streak and your longest streak; how many quests you finished, have open
or missed today; what happened yesterday; your field scores, your
quietest field, your busiest field, and fields with no quest this week;
your doom level, your soonest recovery quest, and how much XP you kept
from quests in recovery (70%); your Season progress, next milestone and
coins to reach it; goals due in the next 7 days and their progress;
your open challenges; unredeemed vouchers and the soonest expiry; your
recent purchases and your top-rated treats; this week vs last week;
your best day; and your next difficulty unlock and what it still needs.

**How it talks:** every comment names a real thing — an actual quest
title, a field, or a number — never a generic "good job". It rotates
its lines by day, so the same situation does not repeat the same words
two days running. It is time-aware: morning plans the day, afternoon
pushes, evening reviews. It celebrates cleared quests, streak
milestones (including 30 days and weekly multiples), rank-ups and
badges. On Lost it is gentle: missed, in recovery, expired, rest day —
never failed, doomed or wasted. It is still fully offline and
rules-based — no network, no chatbot, nothing leaves your phone.

**Where it appears (8 places, each with words for THAT screen, never
the same line pasted everywhere):**
1. **Today** — a thought of the day + 2–3 short facts.
2. **Quest detail** — a thought about THIS quest: its field,
   difficulty, and whether it is in recovery.
3. **Lost** — a recovery thought: what you kept, what to rescue first.
4. **Store** — one pick line (what you can afford, from categories you
   loved) + a thought about what you can afford or a treat you loved.
   The Exchange hint above it is now plain text, not a second Coach
   voice.
5. **Progress** — a weekly review thought (this week vs last week,
   best day, longest streak).
6. **Profile** — an identity thought: your rank, your next badge, your
   strongest field.
7. **Create** — a thought tied to the field and difficulty you just
   chose, while you are creating. The goal hint line lost its "Coach"
   branding ("💡 Coach tip:" → "💡 Tip:") so the bubble is the screen's
   single Coach voice; the hint itself works exactly as before.
8. **Quest Cleared** — a celebration with the real numbers, the quest
   title, and a line if you ranked up.

The old Coach functions are still in the code (so nothing that
referenced them breaks), but no screen calls them any more.

---

## 3. The app icon — what it means, and the files

LifeQuest finally has its own launcher icon, made to show the app's
purpose at a glance: **real-life quests lead to growth and real
rewards.**

- **Dark rounded square** — the app's pitch-black look.
- **A violet (#A259FF) to pink (#FF6EC7) gradient orbit ring** — your
  daily quests orbiting your life, in the app's own colours.
- **A gold (#FFC94D) star at the top** — the real reward you earn.
- **White steps climbing upward in the middle** — growth through
  quests, one step at a time.
- No text, no tiny details, so it stays clear even at 48dp small size.

**Files added:**
- `app/src/main/res/drawable/ic_launcher_foreground.xml` — the ring,
  star and steps as a vector (108×108).
- `app/src/main/res/drawable/ic_launcher_background.xml` — the dark
  background.
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` and
  `ic_launcher_round.xml` — the adaptive icon (Android 8 and newer
  masks it to the phone's icon shape).
- `app/src/main/res/mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi/` —
  `ic_launcher.png` (48/72/96/144/192) and `ic_launcher_round.png`
  (same art clipped in a circle), drawn oversized and shrunk for clean
  edges, for older Android versions.
- `AndroidManifest.xml` — only `android:icon` and `android:roundIcon`
  added. Package name and everything else untouched. All four XML files
  were checked well-formed and every manifest reference resolves to a
  file that exists.

---

## Audit result

- Read every screen (Home, Quests, Quest detail, Create, Store,
  Purchases, Lost, Challenges, Progress, Profile, Goals, Field Detail,
  Quest Cleared), the bottom-bar code, the shared components, and the
  Coach engine.
- Final bracket/import scan over all app code: **0 problems.**
- No screen shows a tone label any more (checked by search).
- Spec formulas, the anatomy figure and its icon positions, the reward
  catalogue (129 entries), voucher expiry rules, exchange rates, season
  milestones, the loyalty rule, doom tiers, quest lifecycle rules and
  the Commit save protection are all **byte-identical to V23** — only
  the files listed in the version notes changed.
- What this check cannot do: compile the app. Please build on your Mac
  and report the result, good or bad.
