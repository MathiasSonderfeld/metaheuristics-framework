# Interface design: solver API and run protocol

Status: part B decided 2026-12-20 (see `docs/decisions.md`), part A deferred, trust model and hard time limit proposed below
Date: 2026-12-20

## Question
How do students write a solver, and how does the bench learn what a run does?
Two interfaces are involved: the Java API students code against (A) and the protocol between a running submission and the bench (B).

## Background
Legacy: students call `fitness.evaluate(path, iteration)` themselves and the library prints one text line per iteration; the bench parses it with a regex (see `bugs/` in `metaheuristics-bench`). Problems: a stray `println` breaks parsing, no time budget, the student decides the iteration count, no extension point, fitness is computed inside the untrusted process.

Constraints (see `docs/decisions.md`): Java only, equal run time per submission, best fitness at the end wins, parallel runs, single executable bench.

## Proposal A: Java API for students (deferred: lecturer does not like it yet, to be discussed later)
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
- Command line, no subcommand: `java -jar submission.jar --instance <file> --time-limit-ms 60000 --seed 7`, plus `--describe` (prints solver name and protocol version, then exits).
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
- Timestamps in the events are informational only (see trust model).

## Trust model (the submission process is untrusted)
A student JVM can forge anything it writes, including by bypassing the stdout redirect (`new FileOutputStream(FileDescriptor.out)`) or by patching framework classes. The design therefore does not try to protect the framework inside the student JVM. It makes forgery useless:
- Only the tour counts. Reported `cost`, `evaluations` and `timeMs` are shown but never used for ranking.
- The bench validates every `improvement` tour with a trusted judge: a long-lived Java process that ships with the bench, loads the instance once and answers `{valid, cost}` per tour (same validation and cost code as the framework, one implementation).
- The bench stamps the arrival time of each tour with its own clock, starting when it sends the start of the run. Tours arriving after the time limit are ignored. Result of a run = last accepted improvement within the limit.
- Dataset folders must not contain optimal tours (`*.opt.tour`), and ranking should use instances the students have not seen.
- Not prevented: hard-coded known solutions for public instances, reading other files, using more cores than agreed. Mitigation is organisational (hidden instances, code review of the top submissions), not technical.
- The bench needs a Java 25 runtime on the lecturer's machine (for submissions and the judge); it is not bundled.

## Options considered for the event channel
- stdout with the redirect trick (proposed): simplest, portable, nothing to configure.
- Dedicated file or named pipe: needs per-run paths, Windows differences.
- Local TCP socket: firewall prompts, port management.

## Decided 2026-12-20
- Tours are 0-based. Verification of results by trusted code is mandatory.
- JSON lines over redirected stdout, command line parameters as above.

## Still open
- Hard rule on time. Because the bench ignores tours after the limit by its own clock, killing is only about freeing resources. Proposal: kill the process after limit plus 2 s grace.
- Whether the judge validates every improvement (proposal, cheap: O(n) per tour) or only the final one.

## Recommendation
Adopt A and B as above. Implement as: protocol spec first, then `Problem`/parser with tests against known TSPLIB optima, then `Solver`/`SolverContext`/`Runner`.
