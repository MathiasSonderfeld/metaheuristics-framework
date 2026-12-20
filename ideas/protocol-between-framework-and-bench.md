# Versioned JSON-lines protocol replaces stdout regex parsing

Status: open
Date found: 2026-12-20

Today the bench parses `Iteration: N -- Fitness: N -- Valid: .. -- Path: [..]` from stdout with a regex. A stray `System.out.println` of a student breaks it.

Proposal: the framework emits versioned JSON lines (events `start`, `improvement`, `finish`, `error`, each with a timestamp) on a channel students do not write to (for example a dedicated file descriptor, a local socket or a file passed by argument). Java only, so no language independence is needed. Decide the channel in `docs/decisions.md`.
