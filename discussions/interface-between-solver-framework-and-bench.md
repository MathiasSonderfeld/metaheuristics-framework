# Interface design: solver API and run protocol

Status: open, proposal waiting for the lecturer's decision
Date: 2026-12-20

## Question
How do students write a solver, and how does the bench learn what a run does?
Two interfaces are involved: the Java API students code against (A) and the protocol between a running submission and the bench (B).

## Background
Legacy: students call `fitness.evaluate(path, iteration)` themselves and the library prints one text line per iteration; the bench parses it with a regex (see `bugs/` in `metaheuristics-bench`). Problems: a stray `println` breaks parsing, no time budget, the student decides the iteration count, no extension point, fitness is computed inside the untrusted process.

Constraints (see `docs/decisions.md`): Java only, equal run time per submission, best fitness at the end wins, parallel runs, single executable bench.

## Proposal A: Java API for students
```java
public interface Solver {
    String name();
    void solve(Problem problem, SolverContext context) throws Exception;
}

public sealed interface Problem permits TspProblem, SopProblem {
    int size();
    int cost(int from, int to);          // for delta evaluation, e.g. in 2-opt
}

public interface SolverContext {
    Evaluation evaluate(int[] tour);     // validates, counts, remembers the best valid tour, reports it
    boolean isTimeUp();
    Duration timeLeft();
    RandomGenerator random();            // seeded by the bench, makes runs reproducible
    void metric(String name, double value);   // optional named series, e.g. "temperature"
}

public record Evaluation(long cost, boolean valid, Violation violation) {}
```
- Students write only `solve`; the template `main` is one line: `Runner.run(new MySolver(), args)`.
- The framework owns time, counting, best tracking and reporting. Students can no longer lie about the iteration or forget to report.
- Tours are 0-based `int[]` (TSPLIB ids minus one). TSP is a cycle, SOP is a path from node 0 to node n-1 with precedence constraints.
- `context` is thread safe, so solvers may use their own threads.
- Time is cooperative (`isTimeUp`), plus a watchdog in the framework (after the deadline plus a grace period it emits `finish` and halts the JVM) and a hard kill by the bench as last resort.

## Proposal B: protocol, JSON lines, version 1
- Command line: `java -jar submission.jar run --instance <file> --time-limit-ms 60000 --seed 7`, plus `--describe` (prints solver name and protocol version, then exits).
- The framework keeps the real stdout for the protocol and redirects `System.out` to stderr at startup. Student `println`s therefore cannot corrupt the protocol, and the bench shows stderr as the console of the run. No sockets or files needed.
- One JSON object per line, field `type`. Unknown types and unknown fields must be ignored: this is the extension mechanism.
```
{"type":"hello","protocol":1,"solver":"AntColony","instance":"a280","seed":7}
{"type":"improvement","timeMs":1520,"evaluations":3400,"cost":3120,"tour":[0,5,12,...]}
{"type":"metric","timeMs":1600,"name":"temperature","value":0.83}
{"type":"progress","timeMs":2000,"evaluations":9100}
{"type":"finish","reason":"timeUp","timeMs":60001,"evaluations":1200000,"cost":2701}
{"type":"error","message":"..."}
```
- `improvement` is rate limited (for example at most 10 per second, the final best is always sent) to keep the volume small for large instances.
- Verification: the bench does not trust the reported cost. The final tour is re-checked by `java -jar framework.jar verify --instance <file> --tour <file>`, so the evaluator exists once, in Java.
- Timestamps are taken in the submission starting when `solve` begins, so JVM start-up and parsing do not count.

## Options considered for the event channel
- stdout with the redirect trick (proposed): simplest, portable, nothing to configure.
- Dedicated file or named pipe: needs per-run paths, Windows differences.
- Local TCP socket: firewall prompts, port management.

## Open questions for the lecturer
1. 0-based tours in the API (proposed) or keep the TSPLIB 1-based ids students already know?
2. Is re-verification of the final tour by the bench wanted (protects against cheating and bugs), or is trusting the reported cost enough?
3. Hard rule on time: kill after limit plus grace (proposed 2 s), or wait for the solver to return?

## Recommendation
Adopt A and B as above. Implement as: protocol spec first, then `Problem`/parser with tests against known TSPLIB optima, then `Solver`/`SolverContext`/`Runner`.
