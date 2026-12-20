# Findings

## Legacy library (`Fitness_library`, 2019) — reliable, read in full on 2026-12-20
- 8 Java files in `src/src/com/hsh` (note the doubled `src`), no build tool, no tests.
- `tsp-fitness-library` on GitHub is a light clean-up of it: Gradle 9.9.1, Java 25 toolchain, standard layout. The bugs below are still present there (checked by diffing the sources; only the `sop`/`tsp` flags and a few lines differ).
- Distances are rounded Euclidean (`(int)(sqrt + 0.5)`), as in TSPLIB EUC_2D. Not yet verified against known optima.
- See `bugs/` for the defects found by reading.
