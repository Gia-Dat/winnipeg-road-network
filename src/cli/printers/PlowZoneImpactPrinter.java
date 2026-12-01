package cli.printers;

import records.PlowZoneImpactInfo;

public class PlowZoneImpactPrinter {

    public void printRow(PlowZoneImpactInfo info) {

        System.out.println();
        System.out.println("========== PLOW ZONE IMPACT REPORT (#) ==========");
        System.out.printf("Plow Zone:                %s%n",
                info.plowZone());
        System.out.printf("Addresses Covered:        %d%n",
                info.addressCount());
        System.out.printf("Neighbourhoods Served:    %d%n",
                info.neighbourhoodCount());
        System.out.printf("Neighbourhood Wards:      %d%n",
                info.wardCount());
        System.out.println();
    }
}