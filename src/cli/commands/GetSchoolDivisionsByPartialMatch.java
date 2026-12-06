package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.SchoolDivisionPrinter;
import database_client.DBLoader;
import records.SchoolDivision;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetSchoolDivisionsByPartialMatch implements LoadCommand {
    private static final String KEYWORD = "searchSchoolDivisions";
    private static final String DESCRIPTION =
        "Search all school divisions by a keyword and get partial matches.";

    public String getKeyword() { return KEYWORD; }

    public String getDescription() { return DESCRIPTION; }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        String keyword = in.getString(
            "Enter keyword by which to search school divisions (e.g. St James): "
        );

        ArrayList<SchoolDivision> divisions
            = db.getSchoolDivisionsByPartialMatch(keyword);

        SchoolDivisionPrinter printer = new SchoolDivisionPrinter();
        for (SchoolDivision division : divisions) {
            printer.printRow(division);
        }
    }
}
