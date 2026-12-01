package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import records.Neighbourhood;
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
    public void execute(
        ParsingHelper in, DBWriter dbw, DBLoader dbl
    ) throws SQLException, PrimaryKeyException {
        Neighbourhood neighbourhood = in.getNeighbourhoodAsForeignKey(
            "Enter neighbourhood name: "
        );
        int wardID = in.getPositiveInt("Enter ward ID: ");

        if (dbl.getNeighbourhoodWard(neighbourhood, wardID) != null) {
            throw new PrimaryKeyException(
                "neighbourhood ward",
                new String[]{
                    neighbourhood.name(), Integer.toString(wardID)
                }
            );
        }

        dbw.insertNeighbourhoodWard(neighbourhood.name(), wardID);

        success("Neighbourhood ward added.");
    }
}
