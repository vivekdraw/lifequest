# Build fix for V22 (25 Oct 2026)

ERRORS (from the screenshot):
  StoreScreen.kt :438 and :442 — "Unresolved reference 'streakDays'."

CAUSE:
  In V22 the hero card declares `streakDays` inside its own inner
  layout block, so only the hero can see it. The Season track
  further down the same screen (Week Warrior, Legend Month) uses
  the same name — but from outside that block, it does not exist.
  A scope mistake, not a logic mistake.

FIX (this zip, two lines):
  StoreScreen.kt — `streakDays` is now declared once at the top of
  the screen (next to questsDone), and the hero's own copy of the
  line is removed. Hero and Season track now share the same value.

NOTHING ELSE CHANGED.

NOTE ON THE THIRD ERROR: the screenshot also shows one error
under ":app:kspDebugKotlin", but its detail line is collapsed, so
it cannot be read from the screenshot. Nothing in V22 touches the
database code that ksp processes, so it is most likely a knock-on
of the failed compile. If it is still there after this fix, expand
that error group and send the line — it will be fixed the same way.
