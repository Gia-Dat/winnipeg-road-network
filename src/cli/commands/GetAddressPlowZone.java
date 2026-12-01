package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.AddressPlowZonePrinter;
import database_client.DBLoader;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetAddressPlowZone implements LoadCommand {
    private static final String KEYWORD = "addressPlowZone";
    private static final String DESCRIPTION = "Find all plow zones that may service a given address (service calls)";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
        
    @Override
    public void execute(ParsingHelper in, DBLoader db) throws SQLException {

        int streetNumber = in.getInt("Enter street (address) number (e.g. 49, 73): ");
        String roadName = in.getString("Enter road name (e.g. Heather Rd, Ferngrove walk, Main St): ");

        try {
            ArrayList<String> zones = db.getAddressPlowZones(streetNumber, roadName);

            if (zones.isEmpty()) {
                System.out.println("No matching address was found.");
                System.out.println("Check the street number and road name and try again.");
                return;
            }

            AddressPlowZonePrinter printer = new AddressPlowZonePrinter();
            printer.printRow(streetNumber, roadName, zones);

        } catch (SQLException e) {
            System.out.println("Unable to locate that address.");
            System.out.println("Example inputs: '49 Heather Rd' or '73 Ferngrove walk'.");
        }
    }

}
