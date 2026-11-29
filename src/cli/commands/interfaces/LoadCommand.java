package cli.commands.interfaces;
import cli.helpers.ParsingHelper;
import database_client.DBLoader;
import database_client.DBWriter;
import java.sql.SQLException;

/**
 * Represents a command allowing the user to load data from the database.
 */
public interface LoadCommand extends Command {
    String getKeyword();
    String getDescription();
    void execute(ParsingHelper in, DBLoader db) throws SQLException;
}
