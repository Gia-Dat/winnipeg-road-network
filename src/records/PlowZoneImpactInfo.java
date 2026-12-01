package records;

public record PlowZoneImpactInfo(
    String plowZone,
    int addressCount,
    int neighbourhoodCount,
    int wardCount
) {}