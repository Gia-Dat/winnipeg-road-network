package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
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
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        String name = in.getString("Enter neighbourhood name: ");

        if (dbl.getNeighbourhood(name) != null) {
            throw new PrimaryKeyException(
                "neighbourhood",
                new String[]{name}
            );
        }

        dbw.insertNeighbourhood(name);

        success("Neighbourhood added.");
    }
}