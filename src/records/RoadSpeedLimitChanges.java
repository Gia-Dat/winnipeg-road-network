package records;

public record RoadSpeedLimitChanges(
        String roadName,
        String roadQualifier,
        int speedLimitChanges,
        int schoolZones
) {
}
