package de.hsh.metaheuristics;

/**
 * A problem instance. Nodes are numbered 0 to size-1, a tour is an array of node numbers.
 */
public sealed interface Problem permits TspProblem, SopProblem {

    String name();

    int size();

    /** Cost of travelling directly from one node to another. */
    int cost(int from, int to);

    /** Checks the tour and calculates its cost. Does not modify the tour. */
    Evaluation evaluate(int[] tour);
}
