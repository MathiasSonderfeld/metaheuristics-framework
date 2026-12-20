# AGENTS.md

Java 25 / Gradle framework for the master's project "metaheuristic for TSP and SOP": problem definitions, parser, fitness evaluation, solver template and the protocol to the benchmark environment `metaheuristics-bench`.

## Repository structure (the repository is the shared memory)

| Location | Content |
|---|---|
| `AGENTS.md` | Rules for everyone working here (humans and agents), build/run commands |
| `docs/architecture.md` | How the code works **now**; updated in the same commit as every behaviour change |
| `docs/overview.md` | Explanation for humans: what the project does, abstract first, then detail |
| `docs/roadmap.md` | Ordered TODO list |
| `docs/history.md` | Chronicle of notable stages |
| `docs/findings.md` | What we know about the system, how reliable, with evidence |
| `docs/decisions.md` | Decisions with reasons, and open questions; never deleted, only marked superseded |
| `ideas/` | One file per idea (`<kebab-slug>.md`), index in `ideas/README.md` |
| `bugs/` | One file per known unfixed bug, index in `bugs/README.md` |
| `discussions/` | Topics needing a joint decision, index in `discussions/README.md` |

## Rules

- Everything written to files is English. The lecturer communicates in German.
- Use absolute dates (YYYY-MM-DD). No running numbers in file names.
- Test-driven: failing test first, then the smallest implementation. Every bug fix starts with a test reproducing it.
- Names are descriptive camelCase, no abbreviations, no single-letter names.
- Work directly on `main` while the project is being set up (decided 2026-12-20). Switch to one branch per topic once a running prototype exists.
- A commit contains code and its documentation.
- New dependencies only after asking.

## Build and run

Not set up yet. Planned: `./gradlew build` and `./gradlew test` (Gradle wrapper, Java 25 toolchain).
