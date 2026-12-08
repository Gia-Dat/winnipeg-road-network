package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.RiskySchoolZonePrinter;
import cli.printers.RoadSpeedLimitChangesPrinter;
import cli.printers.WardAddressPrinter;
import database_client.DBLoader;
import records.RiskySchoolZone;
import records.RoadSpeedLimitChanges;
import records.SpeedLimit;
import records.WardAddressInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetRoadsWithMostSpeedLimitChanges implements LoadCommand {
    private static final String KEYWORD = "mostSpeedLimitChanges";
    private static final String DESCRIPTION = "Prints the top 50 roads with the most speed limit changes";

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

        ArrayList<RoadSpeedLimitChanges> results = db.getRoadsWithMostSpeedLimitChanges();

        RoadSpeedLimitChangesPrinter printer = new RoadSpeedLimitChangesPrinter();
        printer.printHeader();
        for (RoadSpeedLimitChanges result : results) {
            printer.printRow(result);
        }
    }
}
