package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.WardAddressPrinter;
import database_client.DBLoader;
import records.WardAddressInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetAboveAverageWards implements LoadCommand {
    private static final String KEYWORD = "aboveAverageWards";
    private static final String DESCRIPTION = "Find wards with above-average address counts in their division";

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
        ArrayList<WardAddressInfo> results = db.getAboveAverageWards();
        if (results.isEmpty()) {
            System.out.println("No matching results found.");
            return;
        }
        WardAddressPrinter printer = new WardAddressPrinter(results);
        for (WardAddressInfo result : results) {
            printer.printRow(result);
        }
    }
}
