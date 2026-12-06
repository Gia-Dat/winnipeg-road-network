package cli.printers;
import records.Address;

public class AddressPrinter {
    private final TablePrinter tablePrinter;

    public AddressPrinter() {
        this.tablePrinter = new TablePrinter(
            new String[]{
                "Street Number", "Road", "Neighbourhood & Ward",
                "School Division & Ward", "Plow Zone", "Latitude", "Longitude"
            },
            new int[]{
                15, 25, 25, 25, 15, 25, 25
            }
        );

        this.tablePrinter.printHeader();
    }

    public void printRow(Address address) {
        String plowZone = "N/A";
        if (address.plowZoneID() != null) {
            plowZone = address.plowZoneID();
        }

        this.tablePrinter.printRow(
            new String[]{
                Integer.toString(address.streetNumber()),
                String.format("%s (%s)", address.roadName(), address.roadQualifier()),
                String.format("%s - %d", address.neighbourhood(),
                    address.neighbourhoodWard()),
                String.format("%s - %d", address.schoolDivision(),
                    address.schoolDivisionWard()),
                plowZone,
                Double.toString(address.latitude()),
                Double.toString(address.longitude())
            }
        );
    }
}
