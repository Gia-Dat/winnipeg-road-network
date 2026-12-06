package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.AddressPrinter;
import database_client.DBLoader;
import records.Address;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetAddressesByPartialMatch implements LoadCommand {
    private static final String KEYWORD = "searchAddresses";
    private static final String DESCRIPTION =
        "Search all addresses by street and road, including partial matches.";

    public String getKeyword() { return KEYWORD; }

    public String getDescription() { return DESCRIPTION; }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        String keywords = in.getString(
            "Enter address description (e.g. 3000 Pembina Hwy): "
        );

        ArrayList<Address> addresses = db.getAddressesByPartialMatch(keywords);

        AddressPrinter printer = new AddressPrinter();
        for (Address address : addresses) {
            printer.printRow(address);
        }
    }
}
