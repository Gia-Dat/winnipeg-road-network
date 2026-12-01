package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.TablePrinter;
import database_client.DBLoader;
import records.SchoolDivision;
import java.sql.SQLException;
import java.util.ArrayList;
import static cli.helpers.ConsoleFeedbackHelper.error;

public class GetSharedNeighbourhoods implements LoadCommand {
    private static final String KEYWORD = "sharedNeighbourhoods";
    private static final String DESCRIPTION = "Find neighbourhoods shared by two school divisions";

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
        SchoolDivision divisionA = in.getSchoolDivisionAsForeignKey("Enter first school division: ");
        SchoolDivision divisionB;
        while (true) {
            divisionB = in.getSchoolDivisionAsForeignKey("Enter second school division: ");
            if (!divisionA.name().equalsIgnoreCase(divisionB.name())) {
                break;
            }
            error("Please choose a different school division.");
        }

        ArrayList<String> results = db.getSharedNeighbourhoods(divisionA.name(), divisionB.name());
        if (results.isEmpty()) {
            System.out.println("No shared neighbourhoods found.");
            return;
        }
        int width = 15;
        for (String result : results) {
            width = Math.max(width, result.length());
        }
        TablePrinter printer = new TablePrinter(new String[]{"Neighbourhood"}, new int[]{width});
        printer.printHeader();
        for (String result : results) {
            printer.printRow(new String[]{result});
        }
    }
}
