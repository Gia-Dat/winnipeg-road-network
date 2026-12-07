package cli.commands.inserts;
import cli.commands.interfaces.WriteCommand;
import cli.exceptions.PrimaryKeyException;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import database_population.Populate;
import java.sql.SQLException;

public class PopulateAll implements WriteCommand {
    private static final String KEYWORD = "populateAll";
    private static final String DESCRIPTION = "Populates all tables using the City's of Winnipeg's data.";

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
        Populate.main(new String[]{});
    }
}
