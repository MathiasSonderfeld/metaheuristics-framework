package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TspProblemTest {
    // 3-4-5 rectangle: edge lengths 3, 4, 3, 4 around the cycle 0-1-2-3
    private final TspProblem rectangle = new TspProblem("rectangle",
            new double[]{0, 0, 4, 4},
            new double[]{0, 3, 3, 0});

    @Test
    void tourCostIsSumOfEdgesIncludingTheWayBackToTheStart() {
        Evaluation evaluation = rectangle.evaluate(new int[]{0, 1, 2, 3});

        assertTrue(evaluation.isValid());
        assertEquals(14, evaluation.cost());
    }

    @Test
    void costUsesTsplibRoundingToNearestInteger() {
        TspProblem roundingProblem = new TspProblem("rounding",
                new double[]{0, 2.5, 1, 0},
                new double[]{0, 0, 2, 1.4});

        assertEquals(3, roundingProblem.cost(0, 1)); // 2.5 rounds up
        assertEquals(2, roundingProblem.cost(0, 2)); // sqrt(5) = 2.236 rounds down
    }

    @Test
    void rejectsTourThatDoesNotVisitAllNodes() {
        Evaluation evaluation = rectangle.evaluate(new int[]{0, 1, 2});

        assertFalse(evaluation.isValid());
        assertEquals(ViolationType.WRONG_LENGTH, evaluation.violation());
    }

    @Test
    void rejectsTourThatVisitsANodeTwice() {
        Evaluation evaluation = rectangle.evaluate(new int[]{0, 1, 1, 3});

        assertEquals(ViolationType.DUPLICATE_NODE, evaluation.violation());
        assertEquals(1, evaluation.node());
    }

    @Test
    void rejectsTourWithUnknownNode() {
        assertEquals(ViolationType.UNKNOWN_NODE, rectangle.evaluate(new int[]{0, 1, 2, 4}).violation());
        assertEquals(ViolationType.UNKNOWN_NODE, rectangle.evaluate(new int[]{0, 1, 2, -1}).violation());
    }

    @Test
    void invalidTourNeverLooksBetterThanAValidOne() {
        Evaluation invalid = rectangle.evaluate(new int[]{0, 1, 2});

        assertTrue(invalid.cost() > rectangle.evaluate(new int[]{0, 1, 2, 3}).cost());
    }

    @Test
    void reportsSizeAndName() {
        assertEquals(4, rectangle.size());
        assertEquals("rectangle", rectangle.name());
    }
}
