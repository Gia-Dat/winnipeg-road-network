package cli.printers;
import records.SplitNeighbourhoodInfo;
import java.util.List;
import java.util.Locale;

public class SplitNeighbourhoodPrinter {
    private final TablePrinter tablePrinter;

    public SplitNeighbourhoodPrinter(List<SplitNeighbourhoodInfo> results) {
        int nameWidth = 15;
        int divisionWidth = 17;
        for (SplitNeighbourhoodInfo row : results) {
            nameWidth = Math.max(nameWidth, row.neighbourhood().length());
            divisionWidth = Math.max(divisionWidth, row.dominantDivision().length());
        }
        this.tablePrinter = new TablePrinter(
            new String[]{"Neighbourhood", "Divisions", "Dominant Division", "Dominant %"},
            new int[]{nameWidth, 9, divisionWidth, 10}
        );
        this.tablePrinter.printHeader();
    }

    public void printRow(SplitNeighbourhoodInfo row) {
        this.tablePrinter.printRow(new String[]{
            row.neighbourhood(), Integer.toString(row.divisions()),
            row.dominantDivision(), String.format(Locale.ROOT, "%.1f%%", row.pctInDominant())
        });
    }
}
