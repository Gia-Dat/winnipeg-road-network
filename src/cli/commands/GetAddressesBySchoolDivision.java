package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.AddressBySchoolDivisionPrinter;
import database_client.DBLoader;
import records.AddressesBySchoolDivision;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetAddressesBySchoolDivision implements LoadCommand {
    private static final String KEYWORD = "schoolDivisionAddresses";
    private static final String DESCRIPTION =
        "Get the total addresses count and the number within a school zone " +
        "for each school division.";

    public String getKeyword() {
        return KEYWORD;
    }

    public String getDescription() {
        return DESCRIPTION;
    }

    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        ArrayList<AddressesBySchoolDivision> results
            = db.getAddressesBySchoolDivision();

        AddressBySchoolDivisionPrinter printer =
            new AddressBySchoolDivisionPrinter();

        for (AddressesBySchoolDivision result : results) {
            printer.printRow(result);
        }
    }
}
