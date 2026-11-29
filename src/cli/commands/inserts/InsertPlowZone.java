package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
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
    public void execute(ParsingHelper in, DBWriter db) throws SQLException {
        String zoneID = in.getString("Enter zone ID: ");
        String zoneName = in.getString("Enter zone name: ");

        db.insertPlowZone(zoneID, zoneName);

        success("Plow zone added.");
    }
}
