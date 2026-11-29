package cli;
import cli.exceptions.PrimaryKeyException;
import java.sql.SQLException;
import static cli.helpers.ConsoleFeedbackHelper.error;

/**
 * Prints error messages to the terminal based on exception types.
 */
public class ExceptionHandler {
    public static void printErrorMsg(Exception e) {
        if (e instanceof PrimaryKeyException) {
            PrimaryKeyException pke = (PrimaryKeyException) e;

            error(String.format(
                "A(n) %s already exists with the identifiers: %s.",
                pke.getTableName().toLowerCase().trim(),
                joinStringArray(pke.getPrimaryKeyAttributes())
            ));
        } else if (e instanceof SQLException) {
            error(String.format(
                "An unexpected database error occurred: %s", e.getMessage()
            ));
        } else {
            error(String.format(
                "An unexpected error occurred: %s",
                e.getMessage()
            ));
        }
    }

    private static String joinStringArray(String[] arr) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < arr.length; i++) {
            result.append(String.format(
                "'%s'", arr[i]
            ));

            if (i != arr.length - 1) {
                result.append(", ");
            }
        }

        return result.toString();
    }
}
