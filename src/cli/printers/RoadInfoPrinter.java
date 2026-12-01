package cli.printers;
import records.RoadInfo;

/**
 * Prints RoadInfo records to the terminal in tabular form.
 */
public class RoadInfoPrinter {
    private final TablePrinter tablePrinter;

    public RoadInfoPrinter() {
        this.tablePrinter = new TablePrinter(
                new String[]{
                    "Road", "Speed Limit (km/h)", "Lanes", "Street Class",
                    "One Way", "Start Measure", "End Measure",
                },
                new int[]{30, 20, 10, 15, 10, 15, 15}
        );

        this.tablePrinter.printHeader();
    }

    public void printRow(RoadInfo roadInfo) {
        String maxKmPerHour = "N/A";
        if (roadInfo.maxKmPerHour() != null) {
            maxKmPerHour = Integer.toString(roadInfo.maxKmPerHour());
        }

        this.tablePrinter.printRow(
                new String[]{
                    String.format("%s %s", roadInfo.roadName(), roadInfo.roadQualifier()),
                    maxKmPerHour,
                    Integer.toString(roadInfo.numLanes()),
                    roadInfo.streetClass(),
                    Boolean.toString(roadInfo.oneWay()),
                    Double.toString(roadInfo.startMeasure()),
                    Double.toString(roadInfo.endMeasure()),
                }
        );
    }
}
