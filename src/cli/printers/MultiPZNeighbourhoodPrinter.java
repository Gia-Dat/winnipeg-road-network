package cli.printers;
import records.MultiPZNeighbourhoodInfo;

public class MultiPZNeighbourhoodPrinter {
    private final TablePrinter tablePrinter;

    public MultiPZNeighbourhoodPrinter() {
        this.tablePrinter = new TablePrinter(
                new String[]{
                    "Neighbourhood Name", "(#) Plow Zones Assigned"
                }
        );

        this.tablePrinter.printHeader();
    }

    public void printRow(MultiPZNeighbourhoodInfo info) {
        this.tablePrinter.printRow(
                new String[]{
                    info.neighbourhood(), Integer.toString(info.zoneCount())
                }
        );
    }
}