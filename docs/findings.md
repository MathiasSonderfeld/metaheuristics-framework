# Findings

## Legacy library (`Fitness_library`, 2019) — reliable, read in full on 2026-12-20
- 8 Java files in `src/src/com/hsh` (note the doubled `src`), no build tool, no tests.
- `tsp-fitness-library` on GitHub is a light clean-up of it: Gradle 9.9.1, Java 25 toolchain, standard layout. It already fixes four of the bugs found in the legacy code (see `bugs/`: closing-tour comparison, validity in best-of, mutation of the caller's path, ordered `finish()`), merged the evaluate variants, and validates the dataset header. Still open there: static `SOPNode.ID_COUNT`, positional header parsing, thread safety of the counters, type as string, German messages, no tests, no time budget. Verified by reading the sources on 2026-12-20, not yet by running tests.
- Distances are rounded Euclidean (`(int)(sqrt + 0.5)`), as in TSPLIB EUC_2D. Not yet verified against known optima.
- See `bugs/` for the defects found by reading.

## Instance files in `~/IdeaProjects/afsa/{tsp,sop}` (checked 2026-12-20)
- The new `InstanceParser` reads 118 of 119 files (EUC_2D TSP, SOP full matrix). Verified by a one-off run over both folders, not part of the test suite because the folders are outside this repository.
- `linhp318.tsp` is rejected on purpose: it contains a `FIXED_EDGES_SECTION` (edges that must be part of the tour). The legacy library silently ignored that section, so its fitness values for this file were not comparable with the published optimum 41345. Supporting fixed edges would need a new constraint type; until then the file should be left out of the dataset folder.
- SOP matrix convention: `-1` in row i, column j means node j must be visited before node i; the matrix is preceded by the dimension once more.
