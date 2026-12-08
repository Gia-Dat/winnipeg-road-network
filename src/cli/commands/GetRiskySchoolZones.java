package cli.commands;
import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.RiskySchoolZonePrinter;
import cli.printers.WardAddressPrinter;
import database_client.DBLoader;
import records.RiskySchoolZone;
import records.SpeedLimit;
import records.WardAddressInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetRiskySchoolZones implements LoadCommand {
    private static final String KEYWORD = "fluctuatingSpeedLimits";
    private static final String DESCRIPTION = "Finds roads that contain both segments with high speed limits and segments with school zones.";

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

        int minimumSpeedLimit = in.getInt("Enter minimum speed limit (e.g. 50, 60): ");

        ArrayList<RiskySchoolZone> results = db.getRiskySchoolZones(minimumSpeedLimit);
        if (results.isEmpty()) {
            System.out.println("No matching results found.");
            return;
        }
        RiskySchoolZonePrinter printer = new RiskySchoolZonePrinter();
        printer.printHeader();
        for (RiskySchoolZone result : results) {
            printer.printRow(result);
        }
    }
}
