package cli.printers;
import records.SchoolDivision;

public class SchoolDivisionPrinter {
    private final TablePrinter tablePrinter;

    public SchoolDivisionPrinter() {
        this.tablePrinter = new TablePrinter(
            new String[]{"School Division Name", "Website URL"},
            new int[]{25, 50}
        );

        this.tablePrinter.printHeader();
    }

    public void printRow(SchoolDivision schoolDivision) {
        this.tablePrinter.printRow(
            new String[]{
                schoolDivision.name(),
                schoolDivision.websiteUrl()
            }
        );
    }
}
