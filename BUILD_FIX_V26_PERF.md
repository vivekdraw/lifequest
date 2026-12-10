# BUILD_FIX_V26_PERF — Store lag fix (same version, no new version number)

## The problem, in plain words

Opening the Store took about 2 seconds on a budget phone because the Store
screen built EVERYTHING at once: the hero, every treats row, the season
track, every recommendation card, the whole wishlist grid, up to 40 browse
tiles, the whole memory album, and recent activity — all composed the
moment the screen opened, even the parts far below the fold that you
cannot see yet.

Worse, every one of those lists was rebuilt from scratch on EVERY
recomposition. The Store listens to six live data feeds (rewards, player,
quests, ledger, purchases, wishlist), so any small change — buying a
treat, toggling a heart — recomposed the whole screen and re-ran every
filter, shuffle and sort, including daily/weekly shuffles and sorts whose
price comparisons run again and again.

## The fix (StoreScreen.kt only)

1. **Lazy loading.** The screen root changed from one scrolling `Column`
   (which composes all children immediately) to a single `LazyColumn`.
   Every section is now a lazy item, and it is only composed when you
   scroll near it. The browse, wishlist and album grids are no longer one
   giant block either: each grid ROW is its own lazy item, so only the
   rows on screen exist. Card lists (For You Now, Almost Yours, Dream
   Rewards, Universal, Recommended) are keyed lazy items too.
2. **Remembered lists.** Every derived list (today's picks, daily treats,
   featured bundle, weekend special, fresh week, season milestones,
   recommendations, wishlist, browse filters/sorts, memory album) is now
   wrapped in `remember(...)` keyed on exactly its inputs. Shuffles and
   sorts run only when their inputs actually change — never again just
   because the screen recomposed. Cheap one-number values (loyalty
   status, the midnight countdown, coin yardsticks) stayed plain, because
   they cost nothing and the countdown must refresh on recomposition.
3. **Entrance animation capped.** Only the first 8 browse tiles play the
   cascade entrance animation. Tiles after that appear instantly with no
   animation state at all (before, all 40 tiles each ran their own
   animation). TreatTile itself never used the spring-tap effect, so no
   tile click behaviour changed.
4. **Stable keys.** Every lazy list now has keys (namespaced per list, so
   the same reward appearing in two lists can never collide), plus a
   content type where it helps reuse. This stops cards from being
   confused with each other when lists change.

## What did NOT change (on purpose)

- Same sections, same order, same content: hero, Today's Treats,
  Featured This Week, Weekend Special, Fresh This Week, Season of Real
  Life, Exchange, Coach thought, Universal Rewards, Recommended,
  Aegis Shield Forge, For You Now, Almost Yours, Dream Rewards,
  Wishlist, Browse, Memory Album, Recent activity.
- Same prices, same filters, same seeds, same caps (8 treats, 6 fresh,
  5 dreams, 40 unfiltered browse tiles), same buy flow, same claim
  ceremony (now drawn as an overlay above the list, so it still shows
  over everything), same wishlist toggling, same Forge card, same
  Sanctuary/pause handling.
- No database change (still v9), no new dependency, no internet
  permission, same version (260 / 26.0.0-v26). No motion tokens,
  transition durations, celebration components, anatomy particles, or
  spec formulas were touched.

## Two small things found while refactoring

- The old "Fresh This Week" section declared its own `weekSeed` that
  shadowed the featured-bundle `weekSeed` (two different week values
  sharing one name). It is now called `freshWeekSeed`, so the two can
  never be confused. The values themselves are unchanged.
- The old code computed the season nodes' pop animation for all six
  nodes at open. They now animate when the season section scrolls into
  view, which may replay the little pop if you scroll away and back.
  That is cosmetic only.

## Honest limits

- This was verified by static audit only: the file balances, every
  section is present in the original order, and all list keys are
  unique. There is no Android SDK on this machine, so it could not be
  compiled here — please build on the Mac and report any error.
- Other screens still use the old scrolling-Column pattern, but none
  of them has the Store's scale of work (a 129-item catalogue plus 40
  tiles plus every section at once). The only plausible next candidate
  is Progress: its year heatmap composes all 364 day cells at once.
  Left alone for now, since the complaint was the Store.
