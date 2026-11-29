package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertNeighbourhoodWard implements WriteCommand {
    private static final String KEYWORD = "insertNeighbourhoodWard";
    private static final String DESCRIPTION =
            "Adds a ward to the database for a given neighbourhood.";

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
        String neighbourhoodName = in.getString(
            "Enter neighbourhood name: "
        );
        int wardID = in.getPositiveInt("Enter ward ID: ");

        db.insertNeighbourhoodWard(neighbourhoodName, wardID);

        success("Neighbourhood ward added.");
    }
}
