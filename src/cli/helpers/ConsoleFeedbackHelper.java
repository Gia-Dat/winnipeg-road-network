package cli.helpers;

/**
 * Utility responsible for formatting console output.
 */
public class ConsoleFeedbackHelper {
    private static final String ERROR_MSG_PREFIX = "[ERROR] ";
    private static final String SUCCESS_MSG_PREFIX = "[SUCCESS] ";

    private static final String CURSOR = "> ";

    private static final String TITLE_PADDING = "=";
    private static final int TITLE_LENGTH = 72;

    private static final String RED = "\033[31m";
    private static final String GREEN = "\033[32m";
    private static final String BLUE = "\033[34m";
    private static final String RESET = "\033[0m";

    private static final String BOLD = "\033[1m";
    private static final String BLINK = "\033[5m";

    /**
     * Prints the given string as bolded blue text, centered and padded on
     * either side with '='.
     */
    public static void title(String text) {
        text = text.toUpperCase();

        int requiredPadding = Math.max(
                0,
                (TITLE_LENGTH - text.length() - 2) / 2
        );

        String paddedText =
                TITLE_PADDING.repeat(requiredPadding) +
                        String.format(" %s ", text) +
                        TITLE_PADDING.repeat(requiredPadding);

        if (paddedText.length() == TITLE_LENGTH - 1) {
            paddedText += TITLE_PADDING;
        }

        System.out.printf(
                "%s%s%s%s\n",
                BOLD, BLUE, paddedText, RESET
        );
    }

    /**
     * Prints the given string as red text prefixed with '[ERROR] '.
     */
    public static void error(String msg) {
        System.out.printf(
            "%s%s%s%s\n",
            RED, ERROR_MSG_PREFIX, msg, RESET
        );
    }

    /**
     * Prints the given string as green text prefixed with '[SUCCESS] '.
     */
    public static void success(String msg) {
        System.out.printf(
            "%s%s%s%s\n",
            GREEN, SUCCESS_MSG_PREFIX, msg, RESET
        );
    }

    /**
     * Prints a blinking cursor to the terminal.
     */
    public static void cursor() {
        System.out.printf(
            "\n%s%s%s",
            BLINK, CURSOR, RESET
        );
    }
}
