package records;

public record UncoveredNeighbourhoodInfo(
        String neighbourhood,
        int total,
        int uncovered,
        double pctUncovered,
        double pointsAboveCity) {
}
