package cli.printers;

/**
 * Prints a header and a corresponding set of rows to the terminal as a table
 * with fixed-width columns.
 * Elements shorter than the column width are padded with spaces, and those
 * longer than the column width are truncated. All elements are left-aligned.
 * Assumes that the length of the given column header array and the lengths of
 * the given row arrays are equal.
 */
public class TablePrinter {
    private final String[] columnHeaders;

    private final int[] columnWidths;
    private final String THREE_DOTS = "...";
    private final String VERTICAL_DELIMITER = " | ";
    private final String HORIZONTAL_DELIMITER = "-";

    public TablePrinter(String[] columnHeaders) {
        this.columnHeaders = columnHeaders;
        this.columnWidths = new int[columnHeaders.length];
        java.util.Arrays.fill(this.columnWidths, 15);
    }

    public TablePrinter(String[] columnHeaders, int[] columnWidths) {
        if (columnHeaders.length != columnWidths.length) {
            throw new IllegalArgumentException("One width is required per column.");
        }
        for (int width : columnWidths) {
            if (width < THREE_DOTS.length()) {
                throw new IllegalArgumentException("Column width must be at least 3.");
            }
        }
        this.columnHeaders = columnHeaders;
        this.columnWidths = columnWidths.clone();
    }

    public void printHeader() {
        this.printRow(this.columnHeaders);

        for (int i = 0; i < this.tableWidth(); i++) {
            System.out.print(HORIZONTAL_DELIMITER);
        }
        System.out.println();
    }

    public void printRow(String[] row) {
        for (int i = 0; i < row.length; i++) {
            printAsColWidth(row[i], columnWidths[i]);

            if (i != row.length - 1) {
                System.out.print(VERTICAL_DELIMITER);
            }
        }
        System.out.println();
    }

    private void printAsColWidth(String text, int columnWidth) {
        text = this.padIfLessThanColLength(text, columnWidth);
        text = this.truncateIfExceedsColLength(text, columnWidth);

        System.out.print(text);
    }

    private String padIfLessThanColLength(String text, int columnWidth) {
        StringBuilder padder = new StringBuilder(text);

        while (padder.length() < columnWidth) {
            padder.append(" ");
        }

        return padder.toString();
    }

    private String truncateIfExceedsColLength(String text, int columnWidth) {
        if (text.length() > columnWidth) {
            text = text.substring(
                0, columnWidth - THREE_DOTS.length()
            );
            text += "...";
        }

        return text;
    }

    private int tableWidth() {
        int numColumns = this.columnHeaders.length;

        return java.util.Arrays.stream(columnWidths).sum() +
                ((numColumns - 1) * VERTICAL_DELIMITER.length());
    }
}
