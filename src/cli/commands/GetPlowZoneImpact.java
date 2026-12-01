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
    public void execute(ParsingHelper in, DBLoader db)throws SQLException {

        String plowZone = in.getString(
            "Enter plow zone ID (e.g. A,B,V): "
        );

        try {
            PlowZoneImpactInfo result =db.getPlowZoneImpact(plowZone);
            PlowZoneImpactPrinter printer = new PlowZoneImpactPrinter();
            printer.printRow(result);

        } catch (SQLException e) {
            System.out.println(
                "No matching plow zone was found. " +
                "Try an existing zone ID."
            );
        }
    }
}
