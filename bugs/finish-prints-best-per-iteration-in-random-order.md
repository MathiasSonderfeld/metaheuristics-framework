# finish() iterates a ConcurrentHashMap, so iteration lines come out unordered

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`Fitness.finish` prints `bestOf` keys in hash order. Consumers that parse the output cannot rely on the order. Use a sorted structure.

2026-12-20: There is no per-iteration map any more; events are written in time order.
