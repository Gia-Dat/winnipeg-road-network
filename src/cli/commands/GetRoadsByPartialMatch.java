package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.TablePrinter;
import database_client.DBLoader;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetRoadsByPartialMatch implements LoadCommand {
    private static String KEYWORD = "searchRoads";
    private static String DESCRIPTION =
        "Search all roads by a keyword and get partial matches.";

    public String getKeyword() { return KEYWORD; }

    public String getDescription() { return DESCRIPTION; }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        String keyword = in.getString(
            "Enter the keyword by which to search roads: "
        );

        ArrayList<String> roadNames = db.getRoadsByPartialMatch(keyword);

        TablePrinter printer = new TablePrinter(
            new String[]{"Road Name"}, new int[]{40}
        );
        printer.printHeader();

        for (String name : roadNames) {
            printer.printRow(new String[]{name});
        }
    }
}
