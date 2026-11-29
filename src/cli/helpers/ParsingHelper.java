package cli.helpers;
import java.util.Scanner;
import static cli.helpers.ConsoleFeedbackHelper.error;

/**
 * Repeatedly prompts the user for an input of a specific type, parses it,
 * and returns it once it is valid.
 */
public class ParsingHelper {
    private final Scanner in;

    public ParsingHelper(Scanner in) {
        this.in = in;
    }

    /**
     * Prompts the user with the given message until they enter a non-empty
     * string, then returns the trimmed value.
     */
    public String getString(String prompt) {
        String text = null;

        do {
            if (text != null) {
                error("Please enter a non-empty value.");
            }

            System.out.print(prompt);
            text = this.in.nextLine().trim();
        } while (text.isEmpty());

        return text;
    }

    /**
     * Prompts the user with the given message and returns their input as a
     * trimmed string. If their input is empty or only whitespace, returns null.
     */
    public String getOptionalString(String prompt) {
        System.out.print(prompt);
        String text = this.in.nextLine().trim();

        if (text.isEmpty()) {
            text = null;
        }

        return text;
    }

    /**
     * Prompts the user with the given message until they enter an integer,
     * then returns that value as an int.
     */
    public int getInt(String prompt) {
        String raw = null;
        Integer number = null;

        do {
            if (raw != null) {
                error(String.format(
                    "'%s' is not a valid integer.", raw
                ));
            }

            System.out.print(prompt);
            raw = this.in.nextLine().trim();

            try {
                number = Integer.parseInt(raw);
            } catch (NumberFormatException ignored) {}
        } while (number == null);

        return number;
    }

    /**
     * Prompts the user with the given message until they enter a floating-point
     * value, then returns that value as a double.
     */
    public Double getDouble(String prompt) {
        String raw = null;
        Double number = null;
        do {
            if (raw != null) {
                error(String.format(
                    "'%s' is not a valid number.", raw
                ));
            }

            System.out.print(prompt);
            raw = this.in.nextLine().trim();

            try {
                number = Double.parseDouble(raw);
            } catch (NumberFormatException ignored) {}
        } while (number == null);

        return number;
    }

    /**
     * Prompts the user with the given message until they enter '0' or '1', then
     * returns the corresponding boolean.
     */
    public boolean getBoolean(String prompt) {
        final String FALSE = "0";
        final String TRUE = "1";

        String raw = null;
        Boolean bool = null;

        do {
            if (raw != null) {
                error(String.format(
                    "'%b' is not a valid boolean value (enter %s or %s).",
                    raw, FALSE, TRUE
                ));
            }

            System.out.print(prompt);
            raw = this.in.nextLine().trim().toLowerCase();

            if (raw.equals(FALSE)) {
                bool = false;
            } else if (raw.equals(TRUE)) {
                bool = true;
            }
        } while (bool == null);

        return bool;
    }

    /**
     * Prompts the user with the given message until they enter a positive
     * integer, then returns that value as an int.
     */
    public int getPositiveInt(String prompt) {
        Integer number = null;
        do {
            if (number != null) {
                error(String.format(
                        "'%d' is not a positive integer.", number
                ));
            }

            number = getInt(prompt);
        } while (number < 1);

        return number;
    }

    /**
     * Prompts the user with the given message until they enter a non-negative
     * floating-point value then returns that value as a double.
     */
    public Double getNonNegativeDouble(String prompt) {
        Double number = null;
        do {
            if (number != null) {
                error(String.format(
                        "'%f' is not a non-negative number.", number
                ));
            }

            number = getDouble(prompt);
        } while (number < 0);

        return number;
    }

    /**
     * Prompts the user with the given message until they enter a valid latitude
     * (a floating-point value in the interval [-90, 90]) then returns that
     * value as a double.
     */
    public double getLatitude(String prompt) {
        final double MIN_LATITUDE = -90;
        final double MAX_LATITUDE = 90;

        Double latitude = null;
        do {
            if (latitude != null) {
                error(String.format(
                    "Latitude should be between %.2f and %.2f (inclusive).",
                     MIN_LATITUDE, MAX_LATITUDE
                ));
            }

            latitude = getDouble(prompt);
        } while (latitude < MIN_LATITUDE || latitude > MAX_LATITUDE);

        return latitude;
    }

    /**
     * Prompts the user with the given message until they enter a valid longitude
     * (a floating-point value in the interval [-180, 180]) then returns that
     * value as a double.
     */
    public double getLongitude(String prompt) {
        final double MIN_LONGITUDE = -180;
        final double MAX_LONGITUDE = 180;

        Double longitude = null;
        do {
            if (longitude != null) {
                error(String.format(
                    "Longitude should be between %.2f and %.2f (inclusive).",
                    MIN_LONGITUDE, MAX_LONGITUDE
                ));
            }

            longitude = getDouble(prompt);
        } while (longitude < MIN_LONGITUDE || longitude > MAX_LONGITUDE);

        return longitude;
    }

    /**
     * Prompts the user with the given messages until they enter start and
     * end measures that are non-negative floating-point values, with
     * the start measure less than or equal to the end measure. Returns the
     * values as an array of double of the form [start, end].
     */
    public double[] getStartAndEndMeasures(
        String startMeasurePrompt, String endMeasurePrompt
    ) {
        Double startMeasure = null;
        Double endMeasure = null;

        do {
            if (startMeasure != null) {
                error(String.format(
                    "Start measure '%.2f' should not be greater than " +
                    "end measure '%.2f'.",
                    startMeasure, endMeasure
                ));
            }

            startMeasure = getNonNegativeDouble(startMeasurePrompt);
            endMeasure =  getNonNegativeDouble(endMeasurePrompt);
        } while(startMeasure > endMeasure);

        return new double[]{startMeasure, endMeasure};
    }
}
