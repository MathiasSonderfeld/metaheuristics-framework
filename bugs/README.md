# Known bugs

| Item | Status |
|---|---|
| [Closing tour detection compares Integer objects by reference](path-closing-compares-integers-by-reference.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [singleEvaluate can replace a valid best with an invalid result](single-evaluate-ignores-validity-when-picking-best.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [evaluate removes the last element from the caller's path list](evaluate-mutates-the-callers-path.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [SOPNode ids come from a static counter that is never reset](sop-node-id-counter-is-static.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [Dataset parser relies on fixed line positions and string heuristics](parser-depends-on-fixed-line-positions.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [Evaluation counter and iteration are plain ints in a class that uses ConcurrentHashMap](evaluation-counter-is-not-thread-safe.md) | fixed (legacy code was not adopted; the redesign avoids it) |
| [finish() iterates a ConcurrentHashMap, so iteration lines come out unordered](finish-prints-best-per-iteration-in-random-order.md) | fixed (legacy code was not adopted; the redesign avoids it) |
