package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.RoadInfoPrinter;
import database_client.DBLoader;
import records.RoadInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetRoadInfo implements LoadCommand {
    private static final String KEYWORD = "roadInfo";
    private static final String DESCRIPTION =
        "Get detailed information by segment for a road";

    public GetRoadInfo() {}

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
        String roadName = in.getString("Enter road name eg(Heather Rd): ");

        ArrayList<RoadInfo> results = db.getRoadInfo(roadName);

        RoadInfoPrinter printer = new RoadInfoPrinter();
        for (RoadInfo result : results) {
            printer.printRow(result);
        }
    }
}
