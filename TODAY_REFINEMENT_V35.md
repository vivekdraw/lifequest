# TODAY_REFINEMENT_V35 — Today screen + Settings (same 350 / DB 13)

Six requested changes, applied to `LifeQuestV35` only. No database
change, no new routes/screens/permissions, no reward/streak/buff/
formula/price logic touched. The Lost screen, its route, and the
quest PENDING/DEAD data model are untouched — only the Today
screen's entry blocks were removed (the route stays reachable
from QuestBoard, Settings, Profile, FieldDetail, and Coach).

## 1. Lost & Recovery removed from Today (HomeScreen.kt)
- Deleted the conditional "Recovery needed" danger card (shown
  only when pendingToday > 0 || deadToday > 0) AND the
  always-visible "Lost & recovery" entry card. Both navigated to
  the "lost" route; both are the same feature surface, so both go.
- Deleted the orphaned `recoveryCount` / `lostCount` vals, used
  only by the removed entry. `pendingToday` / `deadToday` stay:
  they feed AnatomyState, the health pill, and the mascot line.
- The Next-up hero stays: it is the urgent-quest card (detail
  navigation), not Lost UI, even when it surfaces a PENDING quest.
- No empty whitespace left: both blocks took their trailing
  spacers with them; the Column chain is continuous.

## 2. Reorder: mascot -> Quarter Block -> buttons -> Today's Quest
- `ChronoQuarterBanner` moved from above the mascot to directly
  below the mascot section (figure + health pill + mascot line).
  Order now: header, HUD tiles + XP bar, Next-up hero, mascot,
  Quarter Block, quick-access row, Daily Activity Reminders card,
  Today's Quest list, then the existing cards below. The banner's
  quarter filter still applies only to the Today's Quest list;
  `quarterFilter` state is declared above both positions, so the
  move changes no state or filtering behaviour.

## 3. Quarter completion percentage (ChronoQuarterBanner.kt)
- The expanded section now shows a pill, "NN% through", beside
  the "Next quarter in H:MM" line, above the same progress bar.
- Time-based, matching the existing paradigm: the fraction is
  `ChronoQuarters.quarterProgressFraction` (elapsed / total for
  the CURRENT quarter's real window — Dawn/Zenith 6h, Dusk 4h,
  Night 8h — never an assumed 6 hours), animated with the
  existing `animatedProgress`, clamped 0–100. It is labelled
  "through", never "completed": it measures time passed, not
  quests finished. Updates on the banner's existing minute tick;
  no new tick was added.

## 4. Reward Shop & My Fun Library row (HomeScreen.kt)
- NEW `HomeQuickAccessRow`: a Row with two `weight(1f)` cards,
  12.dp spacing, 56.dp tall, 16.dp corners, tonal
  `SurfaceRaised` fill (no border — the filled-card system has
  none), distinct icons (Storefront in Gold for the shop,
  CardGiftcard in violet for the library) + concise labels.
- Press treatment reuses the existing `bounceClick` helper
  (0.95f scale-down + haptic tick) — no new press machinery.
- Destinations are the existing routes: "store" (titled "Your
  Store") and "purchases" (titled "My Purchases"). No new
  screens; the row only surfaces them on Today.

## 5. Minimalist spacing (HomeScreen.kt)
- Major-section spacers standardised 10.dp -> 12.dp (within the
  requested 12–16.dp); screen padding was already 16.dp and is
  unchanged. Intra-card spacers (4/6/8.dp) untouched.
- No redundant dividers existed on Home (zero Divider calls);
  `LQFilledCard` already draws no border/gradient, so no
  card restyle was needed. All sections kept, same relative
  order except the briefed reorder; nothing removed besides #1.

## 6. Daily Activity Reminders toggle — ALREADY PRESENT, verified
- NO code change. The toggle already exists in Settings >
  Notifications ("Daily activity reminders"), bound to
  `NotificationPrefs.dailyEnabled` (SharedPreferences
  `lifequest_v30_prefs`, key `notif_daily`, default true).
- Wiring verified end to end: OFF -> `DailyActivityScheduler.
  scheduleAll` cancels every activity's unique work (regular +
  quiet-deferred copies) and schedules nothing; ON ->
  scheduleAll reschedules all enabled activities; the worker
  re-checks the flag before posting and re-schedules through
  the gated `scheduleAll`; BootReceiver re-arm goes through the
  same gate. No duplicate toggle or second prefs key was added.
- Note: no quarter-transition notifications exist in this app
  (the reckoning is an in-app overlay), so the toggle governs
  the daily-activity workers only, as its existing subtitle
  says. Nothing was invented for the subtitle's wording.

## Verification
- Balance scanner 0/0 on 95 files; diff vs FIXED-4 zip = exactly
  HomeScreen.kt + ChronoQuarterBanner.kt; versionCode 350, DB 13
  unchanged; getStateFlow 0; no INTERNET permission change.
- Not compiled/tested here (no SDK/Java) — Mac build required.
  First checks on the phone: Lost blocks gone with no gap and
  no other section moved except the briefed reorder; banner
  below the mascot with a live "% through" pill; Shop/Library
  row press feel + both destinations; reminders toggle OFF
  cancels pings and ON restores them (existing behaviour).
