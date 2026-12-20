# evaluate removes the last element from the caller's path list

Status: open
Date found: 2026-12-20

`Evaluable.getPath()` may return the caller's list. `evaluate` calls `path.remove(...)` on it, so the caller's data changes silently.

Expected: arguments are never modified.
