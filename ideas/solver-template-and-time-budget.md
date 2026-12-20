# Solver template with enforced time budget

Status: in progress
Date found: 2026-12-20

Abstract class `Solver` with `solve(Problem, Budget)`. The framework owns the loop around evaluation, enforces the time budget (same run time for all submissions), records improvements with timestamps and returns the best valid result. Include an example metaheuristic.

2026-12-20: Time limit and target cost are handled by `RunSession`. The solver API (`Solver`, `SolverContext`) is deferred, see `discussions/`.
