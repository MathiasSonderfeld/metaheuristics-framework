# evaluate removes the last element from the caller's path list

Status: fixed in tsp-fitness-library (still to be pinned by a test once the code is imported)
How: effectiveLength() no longer removes from the list
Date found: 2026-12-20

`Evaluable.getPath()` may return the caller's list. `evaluate` calls `path.remove(...)` on it, so the caller's data changes silently.

Expected: arguments are never modified.
