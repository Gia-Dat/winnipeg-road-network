package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import java.io.IOException;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.*;

public class PopulateAll implements WriteCommand {
    private static final String KEYWORD = "populateAll";
    private static final String DESCRIPTION
        = "Populates all tables using the City's of Winnipeg's data.";

    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(ParsingHelper in, DBWriter dbw, DBLoader dbl)
        throws SQLException, PrimaryKeyException {
        try {
            ProcessBuilder dbPopulator = new ProcessBuilder(
                "python",
                "database_population/populate.py"
            );

            dbPopulator.inheritIO();

            Process dbPopulation = dbPopulator.start();

            if (dbPopulation.waitFor() != 0) {
                error("Database population failed.");
            } else {
                success("Database successfully populated.");
            }

        } catch (IOException | InterruptedException e) {
            error(String.format(
                "Database population failed: %s",
                e.getMessage()
            ));
        }
    }
}
