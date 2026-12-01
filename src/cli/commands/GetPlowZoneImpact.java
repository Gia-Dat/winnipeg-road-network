package cli.commands;

import java.sql.SQLException;
import java.util.ArrayList;

import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import records.PlowZoneImpactInfo;
import cli.printers.PlowZoneImpactPrinter;

public class GetPlowZoneImpact implements LoadCommand{
    private static final String KEYWORD = "plowZoneImpactReport";
    private static final String DESCRIPTION = " Given a Plow Zone report its reach (impact of outage)";
    public GetPlowZoneImpact() {}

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
        ArrayList<PlowZoneImpactInfo> results = db.getPlowZoneImpact();

        PlowZoneImpactPrinter printer = new PlowZoneImpactPrinter();
        for (PlowZoneImpactInfo result : results) {
            printer.printRow(result);
        }
    }
    
}
