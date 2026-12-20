package de.hsh.metaheuristics;

import java.util.function.LongSupplier;

/**
 * State of one run: counts evaluations, remembers the best valid tour, reports improvements
 * and knows when the run is over (time limit or known optimum reached).
 */
public final class RunSession {
    // Large instances produce thousands of improvements; the bench does not need more than this
    private static final long REPORT_INTERVAL_MILLIS = 100;
    private static final long NANOS_PER_MILLI = 1_000_000;

    private final Problem problem;
    private final RunConfiguration configuration;
    private final EventWriter eventWriter;
    private final LongSupplier nanoClock;
    private final long startNanos;

    private long evaluations;
    private long bestCost = Long.MAX_VALUE;
    private int[] bestTour;
    private boolean bestIsReported;
    private long lastReportMillis = Long.MIN_VALUE / 2;
    private boolean targetReached;
    private boolean finished;

    public RunSession(Problem problem, RunConfiguration configuration, EventWriter eventWriter,
                      LongSupplier nanoClock) {
        this.problem = problem;
        this.configuration = configuration;
        this.eventWriter = eventWriter;
        this.nanoClock = nanoClock;
        this.startNanos = nanoClock.getAsLong();
    }

    /** Evaluates the tour and keeps it if it is the best valid one so far. The array is not kept. */
    public synchronized Evaluation evaluate(int[] tour) {
        evaluations++;
        Evaluation evaluation = problem.evaluate(tour);
        if (evaluation.isValid() && evaluation.cost() < bestCost) {
            bestCost = evaluation.cost();
            bestTour = tour.clone();
            bestIsReported = false;
            targetReached = configuration.targetCost().isPresent() && bestCost <= configuration.targetCost().getAsLong();
        }
        reportBestIfDue();
        return evaluation;
    }

    public synchronized boolean isFinished() {
        return targetReached || elapsedMillis() >= configuration.timeLimitMillis();
    }

    /** Writes the finish event with the best result. Does nothing if the run was already finished. */
    public synchronized void finish() {
        if (finished) {
            return;
        }
        finished = true;
        String reason = targetReached ? "targetReached"
                : elapsedMillis() >= configuration.timeLimitMillis() ? "timeUp" : "solverReturned";
        if (bestTour == null) {
            eventWriter.finishWithoutResult(reason, elapsedMillis(), evaluations);
            return;
        }
        eventWriter.finish(reason, elapsedMillis(), evaluations, bestCost, bestTour);
    }

    private void reportBestIfDue() {
        if (bestTour == null || bestIsReported || elapsedMillis() - lastReportMillis < REPORT_INTERVAL_MILLIS) {
            return;
        }
        eventWriter.improvement(elapsedMillis(), evaluations, bestCost, bestTour);
        bestIsReported = true;
        lastReportMillis = elapsedMillis();
    }

    private long elapsedMillis() {
        return (nanoClock.getAsLong() - startNanos) / NANOS_PER_MILLI;
    }
}
