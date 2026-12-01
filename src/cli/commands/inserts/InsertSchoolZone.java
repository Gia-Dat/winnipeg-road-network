package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.SpeedLimit;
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
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        SpeedLimit speedLimit = in.getSpeedLimitAsForeignKey(
            "Enter road name: ", "Enter road qualifier: ",
            "Enter speed limit start measure: "
        );
        String schoolName = in.getString("Enter school name: ");
        String effectiveDaysDesc = in.getString(
            "Enter a description of the school zone's effective days: "
        );
        String effectiveTimesDesc = in.getString(
            "Enter a description of the school zone's effective times: "
        );

        if (dbl.getSchoolZone(speedLimit) != null) {
            throw new PrimaryKeyException(
                "school zone",
                new String[]{
                    speedLimit.road().name(),
                    speedLimit.road().qualifier(),
                    Double.toString(speedLimit.startMeasure())
                }
            );
        }

        dbw.insertSchoolZone(
            speedLimit.road().name(), speedLimit.road().qualifier(),
            speedLimit.startMeasure(), schoolName, effectiveDaysDesc,
            effectiveTimesDesc
        );

        success("School zone added.");
    }
}
