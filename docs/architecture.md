# Architecture

Package `de.hsh.metaheuristics`. Status 2026-12-20: problem model, parser, run protocol pieces and run state exist; the solver API and the `main` entry point are not built yet (see `docs/roadmap.md` and `discussions/`).

## Problem model
- `Problem` (sealed): `name()`, `size()`, `cost(from, to)`, `evaluate(int[] tour)`. Nodes are 0-based, tours are `int[]`.
- `TspProblem`: coordinates, rounded Euclidean cost `(int)(distance + 0.5)`, tour is a cycle (cost includes the way back).
- `SopProblem`: full cost matrix; `-1` in row i column j means j before i. A tour is a path from node 0 to node size-1.
- `Evaluation(cost, violation, node)`: invalid tours have cost `Long.MAX_VALUE` and a `ViolationType` code. The framework never produces texts; the UI renders the codes.
- `TourValidation`: permutation check shared by both problems (length, unknown node, duplicate).

## Instance files
- `InstanceParser.read(Path)`: keyword based header (`KEY : value`), then `NODE_COORD_SECTION` (TSP, EUC_2D only) or `EDGE_WEIGHT_SECTION` (SOP, FULL_MATRIX only). Anything else throws `InvalidInstanceException` with file, line and reason. ISO-8859-1 so that special characters in comments cannot fail the read.

## Run
- `RunConfiguration.parse(args)`: `--instance`, `--time-limit-ms`, `--seed` (default 0), optional `--target-cost` (the known optimum, passed by the bench), `--describe`. Unknown or malformed parameters throw `IllegalArgumentException` naming the parameter.
- `ProtocolChannel.takeOverStandardOutput()`: returns a writer on the real stdout and redirects `System.out` to stderr.
- `EventWriter`: JSON lines, protocol version 1: `hello`, `improvement`, `metric`, `finish`, `error`. Field `type` first, flushed per line. Readers ignore unknown types and fields.
- `RunSession`: counts evaluations, keeps a copy of the best valid tour, writes at most one `improvement` per 100 ms (a held-back best is sent later or in `finish`), `isFinished()` is true at the time limit or when the best cost is at or below the target. `finish()` writes the `finish` event once with reason `targetReached`, `timeUp` or `solverReturned`. Thread safe through `synchronized`.
- Not built yet: the watchdog that halts the JVM after the limit, `hello` and `error` wiring, the solver API and `main`.

## Legacy structure (replaced, kept only for reference in `Fitness_library`)
- `Fitness`, `Evaluable`, `parser`: see `docs/findings.md`.
