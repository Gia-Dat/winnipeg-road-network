import cli.CommandExecutor;
import cli.ExceptionHandler;
import database_client.DBConnection;
import database_client.DBEraser;
import database_client.DBLoader;
import database_client.DBWriter;
import java.sql.Connection;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = new DBConnection().connection()) {
            // Initialize dependencies
            Scanner in = new Scanner(System.in);
            DBWriter dbw = new DBWriter(conn);
            DBLoader dbl = new DBLoader(conn);
            DBEraser dbe = new DBEraser(conn);

            // Run the REPL
            CommandExecutor.run(in, dbw, dbl, dbe);

            in.close();
        } catch (Exception e) {
            ExceptionHandler.printErrorMsg(e);
        }
    }
}
