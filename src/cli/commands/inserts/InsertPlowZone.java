package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertPlowZone implements WriteCommand {
    private static final String KEYWORD = "insertPlowZone";
    private static final String DESCRIPTION = "Adds a plow zone to the database.";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        String zoneID = in.getString("Enter zone ID: ");
        String zoneName = in.getString("Enter zone name: ");

        if (dbl.getPlowZone(zoneID) != null) {
            throw new PrimaryKeyException(
                "plow zone",
                new String[]{zoneID}
            );
        }

        dbw.insertPlowZone(zoneID, zoneName);

        success("Plow zone added.");
    }
}
