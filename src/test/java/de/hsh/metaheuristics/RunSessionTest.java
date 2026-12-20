package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.nio.file.Path;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

class RunSessionTest {
    private static final long NANOS_PER_MILLI = 1_000_000;

    // 3-4-5 rectangle: the tour around it (0-1-2-3) costs 14, the crossing tour 0-2-1-3 costs 18
    private final TspProblem rectangle = new TspProblem("rectangle",
            new double[]{0, 0, 4, 4}, new double[]{0, 3, 3, 0});
    private final int[] bestTour = {0, 1, 2, 3};
    private final int[] worseTour = {0, 2, 1, 3};

    private final StringWriter output = new StringWriter();
    private long nowNanos = 0;

    private RunSession startSession(long timeLimitMillis, OptionalLong targetCost) {
        RunConfiguration configuration = new RunConfiguration(Path.of("rectangle.tsp"), timeLimitMillis, 0,
                targetCost, false);
        return new RunSession(rectangle, configuration, new EventWriter(output), () -> nowNanos);
    }

    private void advanceMillis(long milliseconds) {
        nowNanos += milliseconds * NANOS_PER_MILLI;
    }

    private String[] writtenLines() {
        return output.toString().isEmpty() ? new String[0] : output.toString().split("\n");
    }

    @Test
    void reportsFirstValidTourAsImprovement() {
        RunSession session = startSession(1000, OptionalLong.empty());
        advanceMillis(5);

        Evaluation evaluation = session.evaluate(worseTour);

        assertTrue(evaluation.isValid());
        assertEquals("{\"type\":\"improvement\",\"timeMs\":5,\"evaluations\":1,\"cost\":"
                + evaluation.cost() + ",\"tour\":[0,2,1,3]}", writtenLines()[0]);
    }

    @Test
    void doesNotReportTourThatIsNotBetter() {
        RunSession session = startSession(1000, OptionalLong.empty());
        session.evaluate(bestTour);
        advanceMillis(500);

        session.evaluate(worseTour);
        session.evaluate(bestTour);

        assertEquals(1, writtenLines().length);
    }

    @Test
    void invalidTourIsCountedButNeverReported() {
        RunSession session = startSession(1000, OptionalLong.empty());

        Evaluation evaluation = session.evaluate(new int[]{0, 1, 2});
        session.finish();

        assertFalse(evaluation.isValid());
        assertEquals("{\"type\":\"finish\",\"reason\":\"solverReturned\",\"timeMs\":0,\"evaluations\":1}",
                writtenLines()[0]);
    }

    @Test
    void improvementsCloserThanTheReportIntervalAreHeldBackAndStillEndUpInFinish() {
        RunSession session = startSession(10_000, OptionalLong.empty());
        session.evaluate(worseTour);                 // reported at 0 ms
        advanceMillis(10);
        session.evaluate(bestTour);                  // better, but only 10 ms later: held back
        advanceMillis(10);

        session.finish();

        String[] lines = writtenLines();
        assertEquals(2, lines.length);
        assertTrue(lines[1].startsWith("{\"type\":\"finish\""), lines[1]);
        assertTrue(lines[1].contains("\"cost\":14,\"tour\":[0,1,2,3]"), lines[1]);
    }

    @Test
    void reportsHeldBackImprovementOnceTheIntervalHasPassed() {
        RunSession session = startSession(10_000, OptionalLong.empty());
        session.evaluate(worseTour);
        advanceMillis(10);
        session.evaluate(bestTour);
        advanceMillis(200);

        session.evaluate(bestTour);

        assertEquals(2, writtenLines().length);
        assertTrue(writtenLines()[1].contains("\"cost\":14"), writtenLines()[1]);
    }

    @Test
    void isFinishedWhenTimeLimitIsReached() {
        RunSession session = startSession(1000, OptionalLong.empty());
        advanceMillis(999);
        assertFalse(session.isFinished());

        advanceMillis(1);

        assertTrue(session.isFinished());
    }

    @Test
    void isFinishedWhenTargetCostIsReached() {
        RunSession session = startSession(1000, OptionalLong.of(14));
        session.evaluate(worseTour);
        assertFalse(session.isFinished());

        session.evaluate(bestTour);

        assertTrue(session.isFinished());
        session.finish();
        assertTrue(writtenLines()[writtenLines().length - 1].contains("\"reason\":\"targetReached\""));
    }

    @Test
    void finishReportsTimeUpWhenTheLimitWasReached() {
        RunSession session = startSession(1000, OptionalLong.empty());
        session.evaluate(bestTour);
        advanceMillis(1000);

        session.finish();

        assertTrue(writtenLines()[1].contains("\"reason\":\"timeUp\""), writtenLines()[1]);
    }

    @Test
    void finishWritesOnlyOnce() {
        RunSession session = startSession(1000, OptionalLong.empty());

        session.finish();
        session.finish();

        assertEquals(1, writtenLines().length);
    }

    @Test
    void bestTourIsNotAffectedWhenTheCallerChangesItsArrayAfterwards() {
        RunSession session = startSession(1000, OptionalLong.empty());
        int[] tour = {0, 1, 2, 3};
        session.evaluate(tour);
        tour[1] = 3;

        session.finish();

        assertTrue(writtenLines()[1].contains("\"tour\":[0,1,2,3]"), writtenLines()[1]);
    }
}
