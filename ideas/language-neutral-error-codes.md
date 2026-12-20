# Error codes plus message templates instead of hard-coded German texts

Status: adopted
Date found: 2026-12-20

Validation errors are German strings in the code. Use an enum of error codes and render texts in the UI. Makes the data comparable and testable.

2026-12-20: Implemented as `ViolationType` and `Evaluation`.
