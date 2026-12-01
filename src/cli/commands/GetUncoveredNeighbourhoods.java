package cli.commands;

import cli.commands.interfaces.LoadCommand;
import cli.helpers.ParsingHelper;
import cli.printers.TablePrinter;
import database_client.DBLoader;
import records.UncoveredNeighbourhoodInfo;
import java.sql.SQLException;
import java.util.ArrayList;

public class GetUncoveredNeighbourhoods implements LoadCommand {
    private static final String KEYWORD = "uncoveredNeighbourhoods";
    private static final String DESCRIPTION = "Find top 10 neighbourhoods with the highest share of addresses outside any plow zone compared to the city average";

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
        int minAddresses = in.getInt("Enter the minimum number of addresses per neighbourhood: ");

        ArrayList<UncoveredNeighbourhoodInfo> results = db.getUncoveredNeighbourhoods(minAddresses);
        if (results.isEmpty()) {
            System.out.println("No matching results found.");
            return;
        }

        TablePrinter printer = new TablePrinter(
                new String[] { "Neighbourhood", "Total", "Uncovered", "% Uncovered", "Pts Above City" },
                new int[] { 30, 10, 12, 14, 16 });
        printer.printHeader();

        for (UncoveredNeighbourhoodInfo r : results) {
            printer.printRow(new String[] {
                    r.neighbourhood(),
                    String.valueOf(r.total()),
                    String.valueOf(r.uncovered()),
                    String.format("%.2f%%", r.pctUncovered()),
                    String.format("%+.2f", r.pointsAboveCity())
            });
        }
    }
}