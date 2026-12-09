package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import records.MultiPZNeighbourhoodInfo;
import cli.printers.MultiPZNeighbourhoodPrinter;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetMultiPlowZonedNeighbourhoods implements LoadCommand{
    private static final String KEYWORD = "multiPzNeighbourhoods";
    private static final String DESCRIPTION
        = "Find all neighbourhoods serviced by multiple plow zones";
    public GetMultiPlowZonedNeighbourhoods() {}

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
        ArrayList<MultiPZNeighbourhoodInfo> results = db.getMultiPZNeighbourhoods();

        MultiPZNeighbourhoodPrinter printer = new MultiPZNeighbourhoodPrinter();
        for (MultiPZNeighbourhoodInfo result : results) {
            printer.printRow(result);
        }
    }
}