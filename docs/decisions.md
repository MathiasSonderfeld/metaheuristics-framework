# Decisions

## 2026-12-20: Language and tooling
- Java 25 (current LTS) and Gradle for everything on the Java side. Reason: lecturer's choice, matches the already modernised `tsp-fitness-library`.

## 2026-12-20: Only Java submissions
- No Python or other languages. The protocol does not need to be language independent.

## 2026-12-20: Comparison rule
- Every submission gets about the same run time. The best fitness at the end decides. Fitness over time is for display only.

## 2026-12-20: Parallel runs
- Parallel runs are allowed. Default parallelism: number of cores minus one, configurable.

## 2026-12-20: New repositories
- Two new public repositories `metaheuristics-framework` and `metaheuristics-bench`. The old folders `Fitness_library` and `Wettbewerbsumgebung` stay untouched as reference.
- Code base for the framework: https://github.com/MathiasSonderfeld/tsp-fitness-library (Gradle, Java 25, already reorganised).

## 2026-12-20: Distribution
- The bench is shipped as a single executable per platform, no installer. UI technology: Electron (current version) with Vue 3.

## 2026-12-20: Run protocol
- Tours are 0-based `int[]`.
- The submission is started as `java -jar x.jar --instance <file> --time-limit-ms <n> --seed <n>` (no subcommand), `--describe` prints metadata.
- Events are JSON lines on the real stdout; `System.out` is redirected to stderr by the framework. Unknown event types and fields are ignored (extension mechanism).
- Validation and cost calculation are done by the framework. The lecturer ensures the framework code in a submission equals the published release (the framework reports version and class hash in `hello`). No separate judge in the bench. Details in `discussions/interface-between-solver-framework-and-bench.md`.

## Open questions
- Solver API for students (part A of the discussion) is deferred.
- Hard time limit: see the discussion (proposal: kill after limit plus 2 s).
