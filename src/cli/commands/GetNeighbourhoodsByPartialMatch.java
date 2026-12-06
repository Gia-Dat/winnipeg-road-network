package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.TablePrinter;
import database_client.DBLoader;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetNeighbourhoodsByPartialMatch implements LoadCommand {
    private static final String KEYWORD = "searchNeighbourhoods";
    private static final String DESCRIPTION =
        "Search all neighbourhoods by a keyword and get partial matches.";

    public String getKeyword() { return KEYWORD; }

    public String getDescription() { return DESCRIPTION; }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        String keyword = in.getString(
            "Enter keyword by which to search neighbourhoods (e.g. Richmond): "
        );

        ArrayList<String> neighbourhoodNames
            = db.getNeighbourhoodsByPartialMatch(keyword);

        TablePrinter printer = new TablePrinter(
            new String[]{"Neighbourhood Name"},
            new int[]{30}
        );
        printer.printHeader();

        for (String name : neighbourhoodNames) {
            printer.printRow(new String[]{name});
        }
    }
}
