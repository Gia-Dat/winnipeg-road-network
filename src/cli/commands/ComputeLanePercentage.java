package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import java.sql.SQLException;

public class ComputeLanePercentage implements LoadCommand {
    private static final String KEYWORD = "lanePercent";
    private static final String DESCRIPTION =
        "Computes the percentage of a given road with a specific number of lanes";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(ParsingHelper in, DBLoader db) throws SQLException {
        String roadName = in.getString("Enter road name: ");
        String roadQualifier = in.getString("Enter road qualifier (e.g. A, B): ");
        int numLanes = in.getPositiveInt("Enter number of lanes: ");

        double percentage = db.getLaneCountPercentage(
                roadName, roadQualifier, numLanes
        );

        System.out.printf("%.2f%%\n", percentage);
    }
}
