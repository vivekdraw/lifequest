# LifeQuest Architecture — Offline-First, Expandable

## Engines (from spec §2) → code

| Engine | Code | Offline? |
|---|---|---|
| Quest Engine | `feature/quest/`, `QuestEntity`, `QuestDao` | Yes — Room |
| Progression Engine | `core/engine/Engines.kt` → `ProgressionEngine` | Yes |
| Economy Engine | `Formulas.taskCoins`, Transaction ledger | Yes |
| Evidence System | CameraX, `filesDir/evidence/` (private) | Yes — no gallery, no upload |
| Reward Engine | `RewardEngine.dailyDynamic` (date-seeded) | Yes |
| Pricing Engine | `Formulas.rewardPrice` (bounded 0.85–2.00×) | Yes |
| Analytics Engine | Derived from ledger + quest events | Yes |
| Adaptive Engine (V3) | *Not in V1 by design* — reads stored events later | Later |

## Data flow

```
Create Quest → (60-min edit window) → Lock → Start + start photo → ACTIVE
→ Finish + end photo → on-time? → ProgressionEngine.completeQuest()
→ XP txn + Coin txn → level check → ability delta → store refresh inputs
Missed → PENDING (recovery window by duration) → recover at 70% coins / reduced XP
       → expiry → DEAD (Lost screen)
Buy Reward → coin check → PurchaseEntity → cooldown + demand count → price moves
```

## Offline guarantees

- No `INTERNET` permission in `AndroidManifest.xml`
- No remote config, no analytics SDK, no login
- Daily store refresh uses the device date as seed — same day, same store, no server
- WorkManager jobs (recovery checks) run on-device

## Expansion rules

1. New data = new Room entity + migration (never destructive wipe).
2. New screen = new `feature/<name>/` package + one NavHost entry.
3. New game rule = change `Models.kt` formulas only — engines call it, UI never hardcodes numbers.
4. New rewards = JSON only.
