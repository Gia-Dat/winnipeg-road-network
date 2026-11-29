package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.Road;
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
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        Road road = in.getRoadAsForeignKey(
            "Enter road name: ", "Enter road qualifier: "
        );

        double[] measures = in.getStartAndEndMeasures(
            "Enter start measure: ", "Enter end measure: "
        );
        double startMeasure = measures[0];
        double endMeasure = measures[1];

        int maxKmPerHour = in.getPositiveInt(
            "Enter the speed limit (in km/h): "
        );

        if (dbl.getSpeedLimit(road, startMeasure) != null) {
            throw new PrimaryKeyException(
                "speed limit",
                new String[]{
                    road.name(), road.qualifier(), Double.toString(startMeasure)
                }
            );
        }

        dbw.insertSpeedLimit(
            road.name(), road.qualifier(), startMeasure, endMeasure, maxKmPerHour
        );

        success("Speed limit added.");
    }
}
