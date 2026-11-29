package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertSchoolDivisionWard implements WriteCommand {
    private static final String KEYWORD = "insertSchoolDivisionWard";
    private static final String DESCRIPTION =
            "Adds a ward to the database for a given school division.";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(ParsingHelper in, DBWriter db) throws SQLException {
        String divisionName = in.getString(
            "Enter school division name: "
        );
        int wardID = in.getPositiveInt("Enter ward ID: ");

        db.insertSchoolDivisionWard(divisionName, wardID);

        success("School division ward added.");
    }
}
