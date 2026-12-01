package records;

public record AddressesBySchoolDivision(
    String schoolDivisionName,
    int totalAddressesInDivision,
    int numAddressesInSchoolZone,
    double percentOfAddressesInSchoolZone
) {}
