package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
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
    public void execute(ParsingHelper in, DBWriter db) throws SQLException {
        int streetNum = in.getPositiveInt("Enter the street number: ");
        double latitude = in.getLatitude("Enter the latitude: ");
        double longitude = in.getLongitude("Enter the longitude: ");
        String roadName = in.getString("Enter road name: ");
        String roadQualifier = in.getString("Enter road qualifier: ");
        String neighbourhoodName = in.getString(
            "Enter neighbourhood name: "
        );
        int neighbourhoodWardID = in.getPositiveInt(
            "Enter neighbourhood ward ID: "
        );
        String schoolDivisionName = in.getString(
            "Enter school division name: "
        );
        int schoolDivisionWardID = in.getPositiveInt(
            "Enter school division ward ID: "
        );
        String plowZone = in.getOptionalString(
            "Enter plow zone ID (optional): "
        );

        db.insertAddress(
            streetNum, latitude, longitude, roadName, roadQualifier,
            neighbourhoodName, neighbourhoodWardID, schoolDivisionName,
            schoolDivisionWardID, plowZone
        );

        success("Address added.");
    }
}
