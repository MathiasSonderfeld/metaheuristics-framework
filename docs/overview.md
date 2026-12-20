A Java framework for a master's project: students transfer a metaheuristic onto the TSP and the SOP.

The framework provides the problem definitions, the dataset parser, the fitness evaluation and a template students build their solver on. It reports every improvement to the benchmark environment (`metaheuristics-bench`), which runs and compares the submissions.

In detail: students implement a solver, the framework gives it a fixed time budget, evaluates every candidate tour, checks validity and emits progress events. The submission with the best fitness at the end of equal run time wins.
