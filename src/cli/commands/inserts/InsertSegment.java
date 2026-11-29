package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.Road;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertSegment implements WriteCommand {
    private final String KEYWORD = "insertSegment";
    private final String DESCRIPTION =
            "Adds a segment to the database for a given road.";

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

        String streetClass = in.getString("Enter street class: ");
        int numLanes = in.getPositiveInt("Enter number of lanes: ");
        boolean oneWay = in.getBoolean(
            "Enter whether or not this segment is a one-way: "
        );

        if (dbl.getSegment(road, startMeasure) != null) {
            throw new PrimaryKeyException(
                "segment",
                new String[]{
                    road.name(), road.qualifier(),
                    Double.toString(startMeasure)
                }
            );
        }

        dbw.insertSegment(
            road.name(), road.qualifier(), startMeasure, endMeasure,
            streetClass, numLanes, oneWay
        );

        success("Segment added.");
    }
}
