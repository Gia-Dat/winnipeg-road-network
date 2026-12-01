package cli.commands;
import cli.commands.interfaces.EraseCommand;
import cli.helpers.ParsingHelper;
import database_client.DBEraser;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.success;

public class DeleteAll implements EraseCommand {
    private static final String KEYWORD = "clear";
    private static final String DESCRIPTION = "Deletes all data in the database";


    @Override
    public String getKeyword() {
        return KEYWORD;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(ParsingHelper in, DBEraser db) throws SQLException {
        String confirmation =  in.getOptionalString(String.format(
            "[!] Type '%s' again to confirm that you want to delete ALL data: ",
            KEYWORD
        ));

        if (confirmation != null && confirmation.equals(KEYWORD)) {
            db.deleteAll();

            success("All data has been deleted.");
        } else {
            System.out.println("Operation cancelled.");
        }
    }
}
