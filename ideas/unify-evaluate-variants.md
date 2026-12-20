# Merge evaluate and singleEvaluate

Status: open
Date found: 2026-12-20

`evaluate(Evaluable[])` and `singleEvaluate` duplicate the validation and best-of logic and already diverged (see bug `single-evaluate-ignores-validity-when-picking-best`).
