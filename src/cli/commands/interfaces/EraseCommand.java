package cli.commands.interfaces;
import cli.helpers.ParsingHelper;
import database_client.DBEraser;
import java.sql.SQLException;

/**
 * Represents a command allowing the user to delete data from the database.
 */
public interface EraseCommand extends Command {
    String getKeyword();
    String getDescription();
    void execute(ParsingHelper in, DBEraser db) throws SQLException;
}
