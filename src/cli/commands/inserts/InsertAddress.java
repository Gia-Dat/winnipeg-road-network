package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.NeighbourhoodWard;
import records.PlowZone;
import records.Road;
import records.SchoolDivisionWard;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertAddress implements WriteCommand {
    private static final String KEYWORD = "insertAddress";
    private static final String DESCRIPTION =
            "Adds an address to the database on a given road, in specific " +
            "neighbourhood and school division wards, and in a given " +
            "plow zone.";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(ParsingHelper in, DBWriter dbw, DBLoader dbl) throws SQLException {
        int streetNum = in.getPositiveInt("Enter the street number: ");
        double latitude = in.getLatitude("Enter the latitude: ");
        double longitude = in.getLongitude("Enter the longitude: ");
        Road road = in.getRoadAsForeignKey(
            "Enter road name: ", "Enter road qualifier: "
        );
        NeighbourhoodWard neighbourhoodWard = in.getNeighbourhoodWardAsForeignKey(
            "Enter neighbourhood name: ", "Enter ward ID: "
        );
        SchoolDivisionWard schoolDivisionWard = in.getSchoolDivisionWardAsForeignKey(
            "Enter school division name: ", "Enter ward ID: "
        );
        PlowZone plowZone = in.getPlowZoneAsOptForeignKey(
            "Enter plow zone ID (optional): "
        );

        String zoneID = null;
        if (plowZone != null) {
            zoneID = plowZone.zoneID();
        }

        dbw.insertAddress(
            streetNum, latitude, longitude, road.name(), road.qualifier(),
            neighbourhoodWard.neighbourhood().name(),
            neighbourhoodWard.wardID(),
            schoolDivisionWard.schoolDivision().name(),
            schoolDivisionWard.wardID(), zoneID
        );

        success("Address added.");
    }
}
