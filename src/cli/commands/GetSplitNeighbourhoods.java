package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.SplitNeighbourhoodPrinter;
import database_client.DBLoader;
import records.SplitNeighbourhoodInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetSplitNeighbourhoods implements LoadCommand {
    private static final String KEYWORD = "splitNeighbourhoods";
    private static final String DESCRIPTION = "Find neighbourhoods split across school divisions";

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
        ArrayList<SplitNeighbourhoodInfo> results = db.getSplitNeighbourhoods();
        if (results.isEmpty()) {
            System.out.println("No matching results found.");
            return;
        }
        SplitNeighbourhoodPrinter printer = new SplitNeighbourhoodPrinter(results);
        for (SplitNeighbourhoodInfo result : results) {
            printer.printRow(result);
        }
    }
}
