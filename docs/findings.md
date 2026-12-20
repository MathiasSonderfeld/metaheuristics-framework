# Findings

## Legacy library (`Fitness_library`, 2019) — reliable, read in full on 2026-12-20
- 8 Java files in `src/src/com/hsh` (note the doubled `src`), no build tool, no tests.
- `tsp-fitness-library` on GitHub is a light clean-up of it: Gradle 9.9.1, Java 25 toolchain, standard layout. It already fixes four of the bugs found in the legacy code (see `bugs/`: closing-tour comparison, validity in best-of, mutation of the caller's path, ordered `finish()`), merged the evaluate variants, and validates the dataset header. Still open there: static `SOPNode.ID_COUNT`, positional header parsing, thread safety of the counters, type as string, German messages, no tests, no time budget. Verified by reading the sources on 2026-12-20, not yet by running tests.
- Distances are rounded Euclidean (`(int)(sqrt + 0.5)`), as in TSPLIB EUC_2D. Not yet verified against known optima.
- See `bugs/` for the defects found by reading.
