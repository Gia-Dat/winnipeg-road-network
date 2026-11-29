package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertSpeedLimit implements WriteCommand {
    private static final String KEYWORD = "insertSpeedLimit";
    private static final String DESCRIPTION =
            "Adds a speed limit to the database for a given road segment.";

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

        double[] measures = in.getStartAndEndMeasures(
            "Enter start measure: ", "Enter end measure: "
        );
        double startMeasure = measures[0];
        double endMeasure = measures[1];

        int maxKmPerHour = in.getPositiveInt(
            "Enter the speed limit (in km/h): "
        );

        db.insertSpeedLimit(
            roadName, roadQualifier, startMeasure, endMeasure, maxKmPerHour
        );

        success("Speed limit added.");
    }
}
