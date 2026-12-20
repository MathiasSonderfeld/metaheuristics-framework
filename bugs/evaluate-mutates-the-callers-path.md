# evaluate removes the last element from the caller's path list

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`Evaluable.getPath()` may return the caller's list. `evaluate` calls `path.remove(...)` on it, so the caller's data changes silently.

Expected: arguments are never modified.

2026-12-20: `Problem.evaluate` never modifies the tour; `RunSession` clones the best tour (`RunSessionTest.bestTourIsNotAffectedWhenTheCallerChangesItsArrayAfterwards`).
