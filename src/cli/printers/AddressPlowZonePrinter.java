package cli.printers;

import java.util.ArrayList;

public class AddressPlowZonePrinter {

    public void printRow(
            int streetNumber,
            String roadName,
            ArrayList<String> zones
    ) {

        System.out.println();
        System.out.println("========== PLOW ZONE LOOKUP ==========");
        System.out.printf("Address: %d %s%n", streetNumber, roadName);

        if (zones.isEmpty()) {
            System.out.println("No plow zones found.");
            return;
        }

        System.out.println();
        System.out.println("Plow Zones Serving This Address:");

        for (String zone : zones) {
            System.out.printf(" - Zone %s%n", zone);
        }

        System.out.printf("%nTotal Zones: %d%n", zones.size());
    }
}