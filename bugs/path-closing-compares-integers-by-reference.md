# Closing tour detection compares Integer objects by reference

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`Fitness.evaluate` and `singleEvaluate` use `path.get(0) == path.get(path.size() - 1)` on `ArrayList<Integer>`.

Reproduce: evaluate a path whose first and last id are equal and above 127 (cached Integer range ends at 127), e.g. a tour over 300 nodes that starts and ends at node 200.

Expected: the duplicate closing node is removed. Actual: it is kept, so the path is reported invalid (too many nodes). Works by accident for ids up to 127.

Fix: compare with `equals`.

2026-12-20: A tour no longer repeats its start node, so there is nothing to compare. A repeated start counts as DUPLICATE_NODE (`TspProblemTest`).
