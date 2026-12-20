package de.hsh.metaheuristics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SopProblemTest {
    // A -1 in row i, column j means: node j must be visited before node i.
    // Here node 1 must come before node 2. Node 0 is the start, node 3 the end.
    private final SopProblem problem = new SopProblem("small", new int[][]{
            { 0,  1,  2, 100},
            {-1,  0,  3,   4},
            {-1, -1,  0,   5},
            {-1,  6,  7,   0}});

    @Test
    void pathCostIsSumOfEdgesWithoutReturnToTheStart() {
        Evaluation evaluation = problem.evaluate(new int[]{0, 1, 2, 3});

        assertTrue(evaluation.isValid());
        assertEquals(1 + 3 + 5, evaluation.cost());
    }

    @Test
    void rejectsPathThatVisitsANodeBeforeItsPredecessor() {
        Evaluation evaluation = problem.evaluate(new int[]{0, 2, 1, 3});

        assertEquals(ViolationType.PRECEDENCE_VIOLATED, evaluation.violation());
        assertEquals(2, evaluation.node());
    }

    @Test
    void rejectsPathThatDoesNotStartAtFirstNode() {
        Evaluation evaluation = problem.evaluate(new int[]{1, 0, 2, 3});

        assertEquals(ViolationType.WRONG_START_OR_END, evaluation.violation());
    }

    @Test
    void rejectsPathThatDoesNotEndAtLastNode() {
        Evaluation evaluation = problem.evaluate(new int[]{0, 1, 3, 2});

        assertEquals(ViolationType.WRONG_START_OR_END, evaluation.violation());
    }

    @Test
    void rejectsPathWithWrongLengthOrDuplicates() {
        assertEquals(ViolationType.WRONG_LENGTH, problem.evaluate(new int[]{0, 1, 3}).violation());
        assertEquals(ViolationType.DUPLICATE_NODE, problem.evaluate(new int[]{0, 1, 1, 3}).violation());
    }

    @Test
    void costBetweenTwoNodesIsTheMatrixEntry() {
        assertEquals(6, problem.cost(3, 1));
    }
}
