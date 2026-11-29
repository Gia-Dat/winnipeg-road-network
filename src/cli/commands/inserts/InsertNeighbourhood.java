package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class InsertNeighbourhood implements WriteCommand {
    private static final String KEYWORD = "insertNeighbourhood";
    private static final String DESCRIPTION = "Adds a neighbourhood to the database.";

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
        String name = in.getString("Enter neighbourhood name: ");

        db.insertNeighbourhood(name);

        success("Neighbourhood added.");
    }
}