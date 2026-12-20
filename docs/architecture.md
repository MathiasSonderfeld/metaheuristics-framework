# Architecture

Nothing has been built in this repository yet. Planned: see `docs/roadmap.md`.

## Legacy structure (to be replaced)
- `Fitness`: evaluates paths, validates them, keeps the best result per iteration, prints it to stdout.
- `Evaluable` / `EvaluationResult`: a path with fitness, validity and error text.
- `parser`: `Parser` reads TSPLIB-like files into a `Dataset` of `TSPNode` or `SOPNode`.
- Communication with the competition environment: one text line per iteration on stdout.
