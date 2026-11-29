package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertSchoolDivision implements WriteCommand {
    private static final String KEYWORD = "insertSchoolDivision";
    private static final String DESCRIPTION = "Adds a school division to the database.";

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
        String schoolDivisionName = in.getString(
            "Enter school division name: "
        );
        String schoolDivisionUrl = in.getString(
            "Enter school division url: "
        );

        db.insertSchoolDivision(schoolDivisionName, schoolDivisionUrl);

        success("School division added.");
    }
}
