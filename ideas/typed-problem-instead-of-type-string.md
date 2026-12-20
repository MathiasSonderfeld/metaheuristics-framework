# Replace the dataset type string by types

Status: adopted
Date found: 2026-12-20

`dataset.getType().equals("SOP")` is scattered over `Fitness` and `Dataset`. Use a `Problem` interface with `TspProblem` and `SopProblem` (sealed types in Java 25), each knowing its own validation and cost rules.

2026-12-20: Implemented as sealed `Problem` with `TspProblem` and `SopProblem`.
