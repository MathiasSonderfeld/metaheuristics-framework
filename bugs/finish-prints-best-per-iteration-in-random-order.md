# finish() iterates a ConcurrentHashMap, so iteration lines come out unordered

Status: open
Date found: 2026-12-20

`Fitness.finish` prints `bestOf` keys in hash order. Consumers that parse the output cannot rely on the order. Use a sorted structure.
