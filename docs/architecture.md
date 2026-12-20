# Architecture

Package `de.hsh.metaheuristics`. Status 2026-12-20: core model and parser exist; run protocol and solver API are not built yet (see `docs/roadmap.md` and `discussions/`).

## Problem model
- `Problem` (sealed): `name()`, `size()`, `cost(from, to)`, `evaluate(int[] tour)`. Nodes are 0-based, tours are `int[]`.
- `TspProblem`: coordinates, rounded Euclidean cost `(int)(distance + 0.5)`, tour is a cycle (cost includes the way back).
- `SopProblem`: full cost matrix; `-1` in row i column j means j before i. A tour is a path from node 0 to node size-1.
- `Evaluation(cost, violation, node)`: invalid tours have cost `Long.MAX_VALUE` and a `ViolationType` code. The framework never produces texts; the UI renders the codes.
- `TourValidation`: permutation check shared by both problems (length, unknown node, duplicate).

## Instance files
- `InstanceParser.read(Path)`: keyword based header (`KEY : value`), then `NODE_COORD_SECTION` (TSP, EUC_2D only) or `EDGE_WEIGHT_SECTION` (SOP, FULL_MATRIX only). Anything else throws `InvalidInstanceException` with file, line and reason. ISO-8859-1 so that special characters in comments cannot fail the read.

## Legacy structure (replaced, kept only for reference in `Fitness_library`)
- `Fitness`, `Evaluable`, `parser`: see `docs/findings.md`.
