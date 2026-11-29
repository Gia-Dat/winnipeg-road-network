package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.SchoolDivision;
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
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        SchoolDivision schoolDivision = in.getSchoolDivisionAsForeignKey(
            "Enter school division name: "
        );
        int wardID = in.getPositiveInt("Enter ward ID: ");

        if (dbl.getSchoolDivisionWard(schoolDivision, wardID) != null) {
            throw new PrimaryKeyException(
                "school division ward",
                new String[]{
                    schoolDivision.name(), Integer.toString(wardID)
                }
            );
        }

        dbw.insertSchoolDivisionWard(schoolDivision.name(), wardID);

        success("School division ward added.");
    }
}
