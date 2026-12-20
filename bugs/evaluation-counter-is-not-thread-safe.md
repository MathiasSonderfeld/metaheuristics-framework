# Evaluation counter and iteration are plain ints in a class that uses ConcurrentHashMap

Status: fixed (legacy code was not adopted; the redesign avoids it)
Date found: 2026-12-20

`Fitness.count` and `iteration` are incremented without synchronisation although the class otherwise suggests thread safety. With parallel evaluation the counts are wrong.

2026-12-20: `RunSession` methods are synchronized. Not covered by a concurrency test yet.
