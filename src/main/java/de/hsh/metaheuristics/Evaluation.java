package de.hsh.metaheuristics;

/**
 * Result of evaluating a tour. Lower cost is better.
 *
 * @param cost       tour cost, {@link Long#MAX_VALUE} for an invalid tour so that it never looks better than a valid one
 * @param violation  {@link ViolationType#NONE} for a valid tour
 * @param node       the node at which the violation was detected, -1 if not applicable
 */
public record Evaluation(long cost, ViolationType violation, int node) {

    public static Evaluation valid(long cost) {
        return new Evaluation(cost, ViolationType.NONE, -1);
    }

    public static Evaluation invalid(ViolationType violation, int node) {
        return new Evaluation(Long.MAX_VALUE, violation, node);
    }

    public boolean isValid() {
        return violation == ViolationType.NONE;
    }
}
