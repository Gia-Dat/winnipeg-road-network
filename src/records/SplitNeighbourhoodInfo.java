package records;

public record SplitNeighbourhoodInfo(
    String neighbourhood,
    int divisions,
    String dominantDivision,
    double pctInDominant
) {}
