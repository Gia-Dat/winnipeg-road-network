package cli.commands.interfaces;
import cli.helpers.ParsingHelper;
import database_client.DBWriter;
import java.sql.SQLException;

/**
 * Represents a command allowing the user to add data to the database.
 */
public interface WriteCommand extends Command {
    String getKeyword();
    String getDescription();
    void execute(ParsingHelper in, DBWriter db) throws SQLException;
}
