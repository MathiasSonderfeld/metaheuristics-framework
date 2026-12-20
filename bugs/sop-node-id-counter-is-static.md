# SOPNode ids come from a static counter that is never reset

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`SOPNode.ID_COUNT` is a static field. Reading a second SOP dataset in the same JVM (or a test suite) starts the ids where the first one stopped, so `getNodeByID(1)` returns null.

Expected: ids restart per dataset (the dataset should assign them).

Update 2026-12-20: still present in `tsp-fitness-library` (`SOPNode.ID_COUNT`).

2026-12-20: No node objects or static counters any more; `InstanceParser` builds a self-contained `SopProblem` per file (`InstanceParserTest`).
