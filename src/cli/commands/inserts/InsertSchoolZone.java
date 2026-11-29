package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertSchoolZone implements WriteCommand {
    private static final String KEYWORD = "insertSchoolZone";
    private static final String DESCRIPTION =
            "Adds a school zone to the database for a given speed limit.";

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
        String roadName = in.getString("Enter road name: ");
        String roadQualifier = in.getString("Enter road qualifier: ");
        double segmentStartMeasure = in.getNonNegativeDouble(
        "Enter the start measure of the corresponding speed limit: "
        );
        String schoolName = in.getString("Enter school name: ");
        String effectiveDaysDesc = in.getString(
            "Enter a description of the school zone's effective days: "
        );
        String effectiveTimesDesc = in.getString(
            "Enter a description of the school zone's effective times: "
        );

        db.insertSchoolZone(
            roadName, roadQualifier, segmentStartMeasure, schoolName,
            effectiveDaysDesc, effectiveTimesDesc
        );

        success("School zone added.");
    }
}
