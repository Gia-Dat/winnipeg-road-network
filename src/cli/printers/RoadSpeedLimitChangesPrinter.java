package cli.printers;

import records.RiskySchoolZone;
import records.RoadSpeedLimitChanges;

public class RoadSpeedLimitChangesPrinter {
    private final TablePrinter tablePrinter;

    public RoadSpeedLimitChangesPrinter() {
        this.tablePrinter = new TablePrinter(
            new String[]{
                    "Road Name",
                    "Speed Limit Changes",
                    "School Zones"
            },
            new int[]{
                    20, 20, 15
            }
        );
    }

    public void printHeader() {
        this.tablePrinter.printHeader();
    }

    public void printRow(RoadSpeedLimitChanges speedLimitChanges) {
        this.tablePrinter.printRow(
                new String[]{
                        String.format("%s %s", speedLimitChanges.roadName(), speedLimitChanges.roadQualifier()),
                        Integer.toString(speedLimitChanges.speedLimitChanges()),
                        Integer.toString(speedLimitChanges.schoolZones())
                }
        );
    }
}
