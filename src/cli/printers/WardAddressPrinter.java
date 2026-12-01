package cli.printers;
import records.WardAddressInfo;
import java.util.List;

public class WardAddressPrinter {
    private final TablePrinter tablePrinter;

    public WardAddressPrinter(List<WardAddressInfo> results) {
        int divisionWidth = 15;
        int urlWidth = 11;
        for (WardAddressInfo row : results) {
            divisionWidth = Math.max(divisionWidth, row.schoolDivisionName().length());
            urlWidth = Math.max(urlWidth, row.websiteUrl().length());
        }
        this.tablePrinter = new TablePrinter(
            new String[]{"School Division", "Ward ID", "Website URL", "Addresses"},
            new int[]{divisionWidth, 11, urlWidth, 12}
        );
        this.tablePrinter.printHeader();
    }

    public void printRow(WardAddressInfo row) {
        this.tablePrinter.printRow(new String[]{
            row.schoolDivisionName(), Integer.toString(row.wardID()),
            row.websiteUrl(), Integer.toString(row.addresses())
        });
    }
}
