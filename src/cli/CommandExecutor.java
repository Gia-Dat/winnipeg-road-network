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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import static cli.helpers.ConsoleFeedbackHelper.*;

/**
 * Responsible for running the main command loop.
 */
public class CommandExecutor {
    private static final String QUIT_CMD_KEYWORD = "quit";
    private static final String HELP_CMD_KEYWORD = "help";

    private static final LoadCommand[] LOAD_COMMANDS = {
        new GetRoadsByPartialMatch(),
        new GetAddressesByPartialMatch(),
        new GetNeighbourhoodsByPartialMatch(),
        new GetSchoolDivisionsByPartialMatch(),
        new GetRoadInfo(),
        new ComputeLanePercentage(),
        new GetAboveAverageWards(),

        new GetMultiPlowZonedNeighbourhoods(),
        new GetPlowZoneImpact(),
        new GetAddressPlowZone(),

        new GetSplitNeighbourhoods(),
        new GetSharedNeighbourhoods(),
        new GetAddressesBySchoolDivision(),
        new GetNeighbourhoodsWithPartialPlowZoneCoverage(),
        new GetUncoveredNeighbourhoods(),
        new GetRiskySchoolZones(),
        new GetRoadsWithMostSpeedLimitChanges()
    };

    private static final WriteCommand[] INSERT_COMMANDS = {
            new PopulateAll(),
            new InsertRoad(),
            new InsertSegment(),
            new InsertSpeedLimit(),
            new InsertSchoolZone(),
            new InsertPlowZone(),
            new InsertSchoolDivision(),
            new InsertSchoolDivisionWard(),
            new InsertNeighbourhood(),
            new InsertNeighbourhoodWard(),
            new InsertAddress()
    };

    private static final EraseCommand[] ERASE_COMMANDS = {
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
                HELP_CMD_KEYWORD, QUIT_CMD_KEYWORD);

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
            for (Command cmd : getAllCommands()) {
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
                            rawInput, HELP_CMD_KEYWORD));
                }
            } catch (Exception e) {
                ExceptionHandler.printErrorMsg(e);
            }
        }
    }

    /**
     * Returns all insert, load, and erase commands in a single list.
     */
    private static Command[] getAllCommands() {
        ArrayList<Command> commands = new ArrayList<>();

        commands.addAll(Arrays.asList(INSERT_COMMANDS));
        commands.addAll(Arrays.asList(LOAD_COMMANDS));
        commands.addAll(Arrays.asList(ERASE_COMMANDS));

        return commands.toArray(new Command[0]);
    }

    /**
     * Prints all commands, grouped by load/insert/delete.
     */
    private static void printCommands() {
        title("LOAD COMMANDS");
        for (LoadCommand cmd : LOAD_COMMANDS) {
            printCommand(cmd);
        }
        System.out.println();

        title("INSERT COMMANDS");
        for (WriteCommand cmd : INSERT_COMMANDS) {
            printCommand(cmd);
        }
        System.out.println();

        title("DELETE COMMANDS");
        for (EraseCommand cmd : ERASE_COMMANDS) {
            printCommand(cmd);
        }
    }

    private static void printCommand(Command cmd) {
        System.out.printf(
                "%s - %s\n",
                cmd.getKeyword(),
                cmd.getDescription());
    }
}
