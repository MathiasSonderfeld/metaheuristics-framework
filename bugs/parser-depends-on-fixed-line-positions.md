# Dataset parser relies on fixed line positions and string heuristics

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`Parser.read` assumes name on line 1, type on line 2 or 3, dimension on the next line, and for SOP detects the start of the matrix by `row.contains(size + "")`.

Reproduce: a TSPLIB file with a COMMENT line or different key order, or a SOP file where the dimension number appears in a header line. Expected: keyword based parsing (`KEY : value` until the data section) and clear errors for unsupported formats.

Update 2026-12-20: `tsp-fitness-library` already validates the header and throws `IOException` with a message, but the fixed line order and the `row.contains(size)` heuristic for SOP are still there.

2026-12-20: `InstanceParser` is keyword based and reports file, line and reason (`InstanceParserTest`). 118 of 119 sample instances read; see `docs/findings.md`.
