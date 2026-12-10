# Roadmap (from your spec §17 / Master Spec §15)

## V33 — Current state (33.0.0-v33, versionCode 330, DB v11, API 36, offline Android only)

V33 adds on top of V32: Life Intelligence — on-device rules coach (companion reactions with dedup/cooldowns, workload/capacity + goal reality planners, non-diagnostic overload guardrails, weekly review with stated denominators, focus/breakdown tools), an optional daily check-in (Room `CheckInEntity`, one row per day, via additive MIGRATION_10_11 — the only schema change), one shared anatomy health state (5 states, today-only), a rebuilt Lost/Recovery screen, 7-step onboarding with preserved save integrity, a new `intelligence` hub route (bottom bar still 5), 2 new notification channels, and the quiet-hours bypass toggle. No new dependencies, no game-rule/formula/pricing changes, no INTERNET. Toolchain: AGP 8.10.0 + Gradle **8.11.1**, JVM ≤ 23 (use JVM 21 — Java 25 breaks Gradle 8.11.x sync). Shipped in this tree: everything in the V32 paragraph below, plus the V33 items above. Catalogues: 129 rewards / 16 categories, 50 challenges. Release docs: `release/` (audit, checklist, privacy draft, listing draft, data-safety sheet, 88-row manual QA matrix + V33 appendix, known issues, iOS note). **Not yet verified anywhere:** no build, test, or device run in the docs environment — see `release/RELEASE_CHECKLIST.md` and `release/KNOWN_ISSUES.md`. Historical `WHATS_NEW_V*.md` files are untouched records; this roadmap's V1–V3 sections below are the original spec plan, retained for context, with V1.1 items now marked against V33 reality. V33 verification status: code complete, NOT build/device verified here — see `WHATS_NEW_V33.md` §§6–8. Health apps declaration: OWNER CONFIRMATION REQUIRED before Play submission (check-in) — see `WHATS_NEW_V33.md` §7 item 9.

## V1 — Playable Core ✅ scaffolded (superseded by V32 above)
Home, Create Quest + lock, evidence deps, quest states, XP/coins/levels, difficulty gating, transaction history, 3 Basic + dynamic rewards, Lost screen, basic abilities.

### V1.1 — finish first (in order) — status at V32
1. Camera capture screen (start/end) with CameraX — ✅ DONE in V31 (in-app CameraX screen; timestamp overlay not claimed).
2. Full Create Quest pickers — ✅ DONE (field/difficulty/date/time/repeat/subtasks/notes/goal/reminder).
3. Quest detail / Quest Mode screen — ✅ DONE (universal detail screen per Master Spec §3).
4. Store slot composition — ✅ SUPERSEDED by the V30/V31 Store (Discover / Browse all / Wishlist + Economy & milestones, detail-first buying).
5. Radar chart + XP progress + calendar heatmap — ✅ DONE in Progress (year heatmap is a single Canvas in V32 — P2 resolved in source, unmeasured on device; see `WHATS_NEW_V32.md` §4).
6. Load remaining catalog entries to reach the full 318 — ❌ SUPERSEDED: shipped catalog is 129 rewards / 16 categories; do not quote 318 as a target without a new product decision.
7. Recovery-expiry worker (WorkManager, offline) moving PENDING → DEAD — ✅ DONE.
8. Simulate economy: run 30 fake days through `Formulas` — ⏳ NOT DONE as a simulation run; formulas are unit-tested (242 JVM tests counted in V33 — unrun here) instead.

## V2 — Deep Product
Goals, Challenges, advanced analytics, reward personalization from interests, schedule conflict detection, anatomy + orbital home visual — ✅ MOSTLY DONE in V32 (Goals, Challenges, concierge picks, overlap warning, anatomy home). NOT done and NOT adopted: dynamic pricing with fatigue + decay (pricing is deliberately STATIC in V32; Weekend −20% only override), Habits as a separate system (daily activities + recurring quests cover the need), Achievements, Projects/Milestones as separate models.

## V3 — LifeQuest Intelligence
Adaptive scheduling from stored events, workload prediction, difficulty recommendations, automatic quest decomposition, long-term forecasting. Explainable + reversible recommendations only. — ⏳ PARTLY DONE in V33, on-device rules only (no LLM/cloud): companion reactions, workload/capacity + goal reality planners, overload guardrails, weekly review, focus/breakdown tools, all local. Forecasting/prediction remain undone; nothing in V33 claims them.

## Later / optional
Skill tree, world map, pets/cosmetics, friends + co-op quests, leaderboards (note: these need internet — keep them optional so the core stays offline), seasonal, wearables, prestige — plus the carried-forward P2 backlog (see `release/KNOWN_ISSUES.md` §D and `WHATS_NEW_V32.md` §7): weekly planning/calendar, full export/import, widgets, extra notification actions, dedicated routine overview (V27 Routines filter covers the core need today), decorative variants. Challenge difficulty/duration surfacing is RESOLVED in V32 via the display-time lookup (no schema change). iOS is a separate port, not a roadmap item for this Android tree — see `release/IOS_READINESS_NOTE.md`.
