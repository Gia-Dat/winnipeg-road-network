package records;

public record Address(
    int streetNumber,
    String roadName,
    String roadQualifier,
    String neighbourhood,
    int neighbourhoodWard,
    String schoolDivision,
    int schoolDivisionWard,
    String plowZoneID,
    double latitude,
    double longitude
) {}
