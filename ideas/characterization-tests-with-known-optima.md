# Characterisation tests against known TSPLIB and SOP results

Status: rejected
Date found: 2026-12-20

Before refactoring, pin the current behaviour: tour lengths of known tours (for example berlin52 optimal tour = 7542), invalid tours, SOP constraint violations. Currently there are no tests at all.

2026-12-20: Decided by the lecturer: unit tests use hand-made instances; real TSPLIB files are only used for parser tests.
