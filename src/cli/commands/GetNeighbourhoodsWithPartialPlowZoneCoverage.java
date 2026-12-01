package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.TablePrinter;
import database_client.DBLoader;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetNeighbourhoodsWithPartialPlowZoneCoverage implements LoadCommand {
    private static String KEYWORD = "neighbourhoodsSharedByPlowZones";
    private static String DESCRIPTION =
        "Get all neighbourhoods that are only partially covered by some plow zone.";

    public String getKeyword() {
        return KEYWORD;
    }

    public String getDescription() {
        return DESCRIPTION;
    }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        ArrayList<String> results =
            db.getNeighbourhoodsWithPartialPlowzoneCoverage();

        TablePrinter printer = new TablePrinter(
            new String[]{"Neighbourhood"}, new int[]{30}
        );
        printer.printHeader();

        for (String result : results) {
            printer.printRow(new String[]{result});
        }
    }
}
