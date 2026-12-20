# singleEvaluate can replace a valid best with an invalid result

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`singleEvaluate` only compares fitness. A path with a missing node gets a lower fitness than a complete tour, so it replaces the best of the iteration.

The batch variant `evaluate(Evaluable[])` handles validity, the single variant does not. Expected: invalid results never beat valid ones. See also `ideas/unify-evaluate-variants.md`.

2026-12-20: Invalid evaluations have cost Long.MAX_VALUE and `RunSession` only keeps valid tours (`RunSessionTest.invalidTourIsCountedButNeverReported`).
