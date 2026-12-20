# Closing tour detection compares Integer objects by reference

Status: fixed in tsp-fitness-library (still to be pinned by a test once the code is imported)
How: uses equals() now
Date found: 2026-12-20

`Fitness.evaluate` and `singleEvaluate` use `path.get(0) == path.get(path.size() - 1)` on `ArrayList<Integer>`.

Reproduce: evaluate a path whose first and last id are equal and above 127 (cached Integer range ends at 127), e.g. a tour over 300 nodes that starts and ends at node 200.

Expected: the duplicate closing node is removed. Actual: it is kept, so the path is reported invalid (too many nodes). Works by accident for ids up to 127.

Fix: compare with `equals`.
