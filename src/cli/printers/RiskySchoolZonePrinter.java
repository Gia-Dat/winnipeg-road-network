package cli.printers;

import records.RiskySchoolZone;
import records.RoadInfo;
import records.SpeedLimit;

public class RiskySchoolZonePrinter {
    private final TablePrinter tablePrinter;

    public RiskySchoolZonePrinter() {
        this.tablePrinter = new TablePrinter(
            new String[]{
                    "Road Name",
                    "Maximum Speed Limit (Km/h)",
                    "Speed Limit Changes"
            },
            new int[]{
                    20, 27, 20
            }
        );
    }

    public void printHeader() {
        this.tablePrinter.printHeader();
    }

    public void printRow(RiskySchoolZone risky) {
        this.tablePrinter.printRow(
                new String[]{
                        String.format("%s %s", risky.roadName(), risky.roadQualifier()),
                        Integer.toString(risky.maxKmPerHour()),
                        Integer.toString(risky.limitSegments())
                }
        );
    }
}
