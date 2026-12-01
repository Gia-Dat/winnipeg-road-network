package cli.printers;
import records.AddressesBySchoolDivision;

public class AddressBySchoolDivisionPrinter {
    private final TablePrinter tablePrinter;

    public AddressBySchoolDivisionPrinter() {
        this.tablePrinter = new TablePrinter(
            new String[]{
                "School Division", "Total Addresses",
                "Addresses In School Zones", "Percentage In School Zones"
            },
            new int[]{25, 15, 25, 30}
        );

        this.tablePrinter.printHeader();
    }

    public void printRow(AddressesBySchoolDivision addressesBySchoolDivision) {
        this.tablePrinter.printRow(
            new String[]{
                addressesBySchoolDivision.schoolDivisionName(),
                Integer.toString(addressesBySchoolDivision.totalAddressesInDivision()),
                Integer.toString(addressesBySchoolDivision.numAddressesInSchoolZone()),
                String.format("%.2f", addressesBySchoolDivision.percentOfAddressesInSchoolZone())
            }
        );
    }
}
