package cli.helpers;
import database_client.DBLoader;
import records.*;

import java.sql.SQLException;
import java.util.Scanner;
import static cli.helpers.ConsoleFeedbackHelper.error;

/**
 * Repeatedly prompts the user for an input of a specific type, parses it,
 * and returns it once it is valid.
 */
public class ParsingHelper {
    private final Scanner in;
    private final DBLoader dbl;

    public ParsingHelper(Scanner in, DBLoader dbl) {
        this.in = in;
        this.dbl = dbl;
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
                    "'%s' is not a valid boolean value (enter %s or %s).",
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

    /**
     * Prompts the user for the name and qualifier of a road using the given
     * messages until they enter values corresponding to an existing road.
     * Returns a Road object.
     */
    public Road getRoadAsForeignKey(
        String roadNamePrompt, String roadQualifierPrompt
    ) throws SQLException {
        String roadName = null;
        String roadQualifier = null;
        Road road;

        do {
            if (roadName != null) {
                error(String.format(
                    "No road exists with name '%s' and qualifier '%s'.",
                    roadName, roadQualifier
                ));
            }

            roadName = getString(roadNamePrompt);
            roadQualifier = getString(roadQualifierPrompt);

            road = this.dbl.getRoad(roadName, roadQualifier);
        } while (road == null);

        return road;
    }

    /**
     * Prompts the user for the name and qualifier of a road, then for the start
     * measure of a speed limit using the given messages until they enter values
     * corresponding to an existing speed limit. Returns a SpeedLimit object.
     */
    public SpeedLimit getSpeedLimitAsForeignKey(
        String roadNamePrompt, String roadQualifierPrompt,
        String startMeasurePrompt
    ) throws SQLException {
        Road road = getRoadAsForeignKey(roadNamePrompt, roadQualifierPrompt);

        Double startMeasure = null;
        SpeedLimit speedLimit;

        do {
            if (startMeasure != null) {
                error(String.format(
                    "No speed limit exists with start measure '%f' for that road.",
                    startMeasure
                ));
            }

            startMeasure = getNonNegativeDouble(startMeasurePrompt);

            speedLimit = this.dbl.getSpeedLimit(road, startMeasure);
        } while (speedLimit == null);

        return speedLimit;
    }

    /**
     * Prompts the user for the name of a school division until they enter
     * a value corresponding to an existing school division. Returns a
     * SchoolDivision object.
     */
    public SchoolDivision getSchoolDivisionAsForeignKey(
        String divisionNamePrompt
    ) throws SQLException {
        String divisionName = null;
        SchoolDivision schoolDivision;

        do {
            if (divisionName != null) {
                error(String.format(
                    "No school division exists with the name '%s'.",
                    divisionName
                ));
            }

            divisionName = getString(divisionNamePrompt);

            schoolDivision = this.dbl.getSchoolDivision(divisionName);
        } while (schoolDivision == null);

        return schoolDivision;
    }

    /**
     * Prompts the user for the name of a school division and the ID of a
     * school division ward until they enter values corresponding to an existing
     * school division ward. Returns a SchoolDivisionWard object.
     */
    public SchoolDivisionWard getSchoolDivisionWardAsForeignKey(
        String divisionNamePrompt, String wardIDPrompt
    ) throws SQLException {
        Integer wardID = null;
        SchoolDivisionWard ward;

        do {
            if (wardID != null) {
                error(String.format(
                    "No ward exists with ID '%d' for that school division.",
                    wardID
                ));
            }

            SchoolDivision schoolDivision = getSchoolDivisionAsForeignKey(
                divisionNamePrompt
            );
            wardID = getPositiveInt(wardIDPrompt);

            ward = this.dbl.getSchoolDivisionWard(schoolDivision, wardID);
        } while (ward == null);

        return ward;
    }

    /**
     * Prompts the user for the name of a neighbourhood until they enter a
     * value corresponding to an existing neighbourhood. Returns a
     * Neighbourhood object.
     */
    public Neighbourhood getNeighbourhoodAsForeignKey(
        String neighbourhoodNamePrompt
    ) throws SQLException {
        String neighbourhoodName = null;
        Neighbourhood  neighbourhood;

        do {
            if (neighbourhoodName != null) {
                error(String.format(
                    "No neighbourhood exists with the name '%s'.",
                    neighbourhoodName
                ));
            }

            neighbourhoodName = getString(neighbourhoodNamePrompt);

            neighbourhood = this.dbl.getNeighbourhood(neighbourhoodName);
        } while (neighbourhood == null);

        return neighbourhood;
    }

    /**
     * Prompts the user for the name of a neighbourhood and the ID of a
     * neighbourhood ward until they enter values corresponding to an existing
     * neighbourhood ward. Returns a NeighbourhoodWard object.
     */
    public NeighbourhoodWard getNeighbourhoodWardAsForeignKey(
        String neighbourhoodNamePrompt, String wardIDPrompt
    ) throws SQLException {
        Integer wardID = null;
        NeighbourhoodWard ward;

        do {
            if (wardID != null) {
                error(String.format(
                    "No ward exists with ID '%d' for that neighbourhood.",
                    wardID
                ));
            }

            Neighbourhood neighbourhood = getNeighbourhoodAsForeignKey(
                neighbourhoodNamePrompt
            );
            wardID = getPositiveInt(wardIDPrompt);

            ward = this.dbl.getNeighbourhoodWard(neighbourhood, wardID);
        } while (ward == null);

        return ward;
    }

    /**
     * Prompts the user for a zone ID until they enter a value that is either
     * empty (in which case null is returned) or corresponds to an existing
     * plow zone (in which case a PlowZone object is returned).
     */
    public PlowZone getPlowZoneAsOptForeignKey(
        String zoneIDPrompt
    ) throws SQLException {
        String zoneID = null;
        PlowZone plowZone;

        do {
            if (zoneID != null) {
                error(String.format(
                    "No plow zone exists with zone ID '%s'.",
                    zoneID
                ));
            }

            zoneID = getOptionalString(zoneIDPrompt);
            if (zoneID == null) {
                return null;
            }

            plowZone = this.dbl.getPlowZone(zoneID);
        } while (plowZone == null);

        return plowZone;
    }
}

