package de.hsh.metaheuristics;

/** Checks shared by all problem types. */
final class TourValidation {

    private TourValidation() {
    }

    /**
     * Checks that the tour visits every node 0 to size-1 exactly once.
     *
     * @return the violation, or null if the tour is a permutation
     */
    static Evaluation checkPermutation(int[] tour, int size) {
        if (tour.length != size) {
            return Evaluation.invalid(ViolationType.WRONG_LENGTH, -1);
        }
        boolean[] alreadyVisited = new boolean[size];
        for (int node : tour) {
            if (node < 0 || node >= size) {
                return Evaluation.invalid(ViolationType.UNKNOWN_NODE, node);
            }
            if (alreadyVisited[node]) {
                return Evaluation.invalid(ViolationType.DUPLICATE_NODE, node);
            }
            alreadyVisited[node] = true;
        }
        return null;
    }
}
