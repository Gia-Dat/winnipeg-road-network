package cli;
import cli.commands.*;
import cli.commands.inserts.*;
import cli.commands.interfaces.Command;
import cli.commands.interfaces.EraseCommand;
import cli.commands.interfaces.LoadCommand;
import cli.commands.interfaces.WriteCommand;
import cli.helpers.ParsingHelper;
import database_client.DBEraser;
import database_client.DBLoader;
import database_client.DBWriter;
import java.util.Scanner;
import static cli.helpers.ConsoleFeedbackHelper.*;

/**
 * Responsible for running the main command loop.
 */
public class CommandExecutor {
    private static final String QUIT_CMD_KEYWORD = "quit";
    private static final String HELP_CMD_KEYWORD = "help";

    private static final Command[] COMMANDS = new Command[]{
        new GetRoadInfo(),
        new ComputeLanePercentage(),
        new GetAboveAverageWards(),

        new GetMultiPlowZonedNeighbourhoods(),
        new GetPlowZoneImpact(),
        new GetAddressPlowZone(),

        new GetSplitNeighbourhoods(),
        new GetSharedNeighbourhoods(),

        new InsertRoad(),
        new InsertSegment(),
        new InsertSpeedLimit(),
        new InsertSchoolZone(),
        new InsertPlowZone(),
        new InsertSchoolDivision(),
        new InsertSchoolDivisionWard(),
        new InsertNeighbourhood(),
        new InsertNeighbourhoodWard(),
        new InsertAddress(),
        new DeleteAll()
    };

    /**
     * Prints a welcome message, then runs the main command loop until
     * the user enters 'quit'.
     */
    public static void run(Scanner in, DBWriter dbw, DBLoader dbl, DBEraser dbe) {
        title("CITY OF WINNIPEG ROAD NETWORK");
        System.out.printf(
            "Welcome! Type '%s' for a list commands, or '%s' to quit.\n",
            HELP_CMD_KEYWORD, QUIT_CMD_KEYWORD
        );

        String rawInput;
        ParsingHelper parser = new ParsingHelper(in, dbl);

        while (true) {
            cursor();
            rawInput = in.nextLine().toLowerCase().trim();

            // Handle "special" commands
            if (rawInput.equals(HELP_CMD_KEYWORD)) {
                printCommands();
                continue;
            } else if (rawInput.equals(QUIT_CMD_KEYWORD)) {
                break;
            }

            // Find the command using its keyword
            Command toExecute = null;
            for (Command cmd : COMMANDS) {
                if (rawInput.equals(cmd.getKeyword().toLowerCase())) {
                    toExecute = cmd;
                }
            }

            try {
                if (toExecute instanceof WriteCommand) {
                    ((WriteCommand) toExecute).execute(parser, dbw, dbl);
                } else if (toExecute instanceof LoadCommand) {
                    ((LoadCommand) toExecute).execute(parser, dbl);
                } else if (toExecute instanceof EraseCommand) {
                    ((EraseCommand) toExecute).execute(parser, dbe);
                } else {
                    error(String.format(
                        "Invalid command: '%s'. Enter '%s' for a " +
                        "list of valid commands.",
                        rawInput, HELP_CMD_KEYWORD
                    ));
                }
            } catch (Exception e) {
                ExceptionHandler.printErrorMsg(e);
            }
        }
    }

    private static void printCommands() {
        title("COMMANDS");

        boolean insertHeaderPrinted = false;

        for (Command cmd : COMMANDS) {
            if (cmd.getKeyword().toLowerCase().startsWith("insert")) {

                if (!insertHeaderPrinted) {
                    System.out.println("\n===== INSERT COMMANDS =====");
                    insertHeaderPrinted = true;
                }

                System.out.printf(
                    "%s - %s\n",
                    cmd.getKeyword(),
                    cmd.getDescription()
                );
            } else {
                System.out.printf(
                    "%s - %s\n",
                    cmd.getKeyword(),
                    cmd.getDescription()
                );
            }
        }
    }
}
