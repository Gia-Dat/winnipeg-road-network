package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertRoad implements WriteCommand {
    private static final String KEYWORD = "insertRoad";
    private static final String DESCRIPTION = "Adds a road to the database.";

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
        String name = in.getString("Enter road name: ");
        String qualifier = in.getString("Enter road qualifier: ");

        double[] measures = in.getStartAndEndMeasures(
            "Enter start measure: ", "Enter end measure: "
        );
        double startMeasure = measures[0];
        double endMeasure = measures[1];

        db.insertRoad(name, qualifier, startMeasure, endMeasure);

        success("Road added.");
    }
}
