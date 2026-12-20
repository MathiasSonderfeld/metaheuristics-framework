package de.hsh.metaheuristics;

import java.util.ArrayList;
import java.util.List;

/**
 * Sequential ordering problem: a path from the first to the last node that respects precedence constraints.
 * A cost of -1 in row i, column j means that node j must be visited before node i.
 */
public final class SopProblem implements Problem {
    private final String name;
    private final int[][] costs;
    private final int[][] predecessors;

    public SopProblem(String name, int[][] costs) {
        this.name = name;
        this.costs = new int[costs.length][];
        for (int node = 0; node < costs.length; node++) {
            if (costs[node].length != costs.length) {
                throw new IllegalArgumentException("cost matrix must be square, row " + node + " has "
                        + costs[node].length + " entries instead of " + costs.length);
            }
            this.costs[node] = costs[node].clone();
        }
        this.predecessors = findPredecessors(costs);
    }

    private static int[][] findPredecessors(int[][] costs) {
        int[][] result = new int[costs.length][];
        for (int node = 0; node < costs.length; node++) {
            List<Integer> required = new ArrayList<>();
            for (int other = 0; other < costs.length; other++) {
                if (costs[node][other] == -1) {
                    required.add(other);
                }
            }
            result[node] = required.stream().mapToInt(Integer::intValue).toArray();
        }
        return result;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int size() {
        return costs.length;
    }

    @Override
    public int cost(int from, int to) {
        return costs[from][to];
    }

    @Override
    public Evaluation evaluate(int[] tour) {
        Evaluation violation = TourValidation.checkPermutation(tour, size());
        if (violation != null) {
            return violation;
        }
        if (tour[0] != 0 || tour[tour.length - 1] != size() - 1) {
            return Evaluation.invalid(ViolationType.WRONG_START_OR_END, -1);
        }
        boolean[] alreadyVisited = new boolean[size()];
        long totalCost = 0;
        for (int position = 0; position < tour.length; position++) {
            int node = tour[position];
            for (int required : predecessors[node]) {
                if (!alreadyVisited[required]) {
                    return Evaluation.invalid(ViolationType.PRECEDENCE_VIOLATED, node);
                }
            }
            alreadyVisited[node] = true;
            if (position > 0) {
                totalCost += cost(tour[position - 1], node);
            }
        }
        return Evaluation.valid(totalCost);
    }
}
