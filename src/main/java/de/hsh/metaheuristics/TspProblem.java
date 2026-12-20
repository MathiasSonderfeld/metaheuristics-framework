package de.hsh.metaheuristics;

/** Symmetric travelling salesman problem with rounded Euclidean distances (TSPLIB EUC_2D). */
public final class TspProblem implements Problem {
    private final String name;
    private final double[] xCoordinates;
    private final double[] yCoordinates;

    public TspProblem(String name, double[] xCoordinates, double[] yCoordinates) {
        if (xCoordinates.length != yCoordinates.length) {
            throw new IllegalArgumentException("x and y coordinates need the same length");
        }
        this.name = name;
        this.xCoordinates = xCoordinates.clone();
        this.yCoordinates = yCoordinates.clone();
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int size() {
        return xCoordinates.length;
    }

    @Override
    public int cost(int from, int to) {
        double xDifference = xCoordinates[from] - xCoordinates[to];
        double yDifference = yCoordinates[from] - yCoordinates[to];
        return (int) (Math.sqrt(xDifference * xDifference + yDifference * yDifference) + 0.5);
    }

    @Override
    public Evaluation evaluate(int[] tour) {
        Evaluation violation = TourValidation.checkPermutation(tour, size());
        if (violation != null) {
            return violation;
        }
        long totalCost = cost(tour[tour.length - 1], tour[0]);
        for (int position = 1; position < tour.length; position++) {
            totalCost += cost(tour[position - 1], tour[position]);
        }
        return Evaluation.valid(totalCost);
    }
}
