package database_client;
import records.*;
import java.sql.*;
import java.util.ArrayList;

/**
 * Connects to the database, executes SELECT statements, and parses the
 * result sets.
 */
public class DBLoader {
    private final Connection db;

    public DBLoader(Connection db) {
        this.db = db;
    }

    /**
     * Returns the road with the given name and qualifier, or null if no
     * such road exists.
     */
    public Road getRoad(String name, String qualifier) throws SQLException {
        final String query = """
            SELECT *
            FROM road
            WHERE
                name = ? AND
                qualifier = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, name);
            statement.setString(2, qualifier);

            ResultSet results = statement.executeQuery();

            Road road = null;
            if (results.next()) {
                road = new Road(
                    results.getString("name"),
                    results.getString("qualifier"),
                    results.getDouble("startMeasure"),
                    results.getDouble("endMeasure")
                );
            }

            return road;
        }
    }

    /**
     * Returns the segment of the given road with the given start measure, or
     * null if no such segment exists.
     */
    public Segment getSegment(
        Road road, double startMeasure
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM segment
            WHERE
                roadName = ? AND
                roadQualifier = ? AND
                startMeasure = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, road.name());
            statement.setString(2, road.qualifier());
            statement.setDouble(3, startMeasure);

            ResultSet results = statement.executeQuery();

            Segment segment = null;
            if (results.next()) {
                segment = new Segment(
                    road,
                    results.getDouble("startMeasure"),
                    results.getDouble("endMeasure"),
                    results.getString("streetClass"),
                    results.getInt("numLanes"),
                    results.getBoolean("oneWay")
                );
            }

            return segment;
        }
    }

    /**
     * Returns the speed limit for the given road with the given start measure,
     * or null if no such speed limit exists.
     */
    public SpeedLimit getSpeedLimit(
        Road road, double startMeasure
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM speedLimit
            WHERE
                roadName = ? AND
                roadQualifier = ? AND
                startMeasure = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, road.name());
            statement.setString(2, road.qualifier());
            statement.setDouble(3, startMeasure);

            ResultSet results = statement.executeQuery();

            SpeedLimit speedLimit = null;
            if (results.next()) {
                speedLimit = new SpeedLimit(
                    road,
                    results.getDouble("startMeasure"),
                    results.getDouble("endMeasure"),
                    results.getInt("maxKmPerHour")
                );
            }

            return speedLimit;
        }
    }

    /**
     * Returns the school zone corresponding to the given speed limit, or
     * null if no such school zone exists.
     */
    public SchoolZone getSchoolZone(
        SpeedLimit speedLimit
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM schoolZone
            WHERE 
                roadName = ? AND
                roadQualifier = ? AND
                startMeasure = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, speedLimit.road().name());
            statement.setString(2, speedLimit.road().qualifier());
            statement.setDouble(3, speedLimit.startMeasure());

            ResultSet results = statement.executeQuery();

            SchoolZone schoolZone = null;
            if (results.next()) {
                schoolZone = new SchoolZone(
                    speedLimit,
                    results.getString("schoolName"),
                    results.getString("effectiveDaysDesc"),
                    results.getString("effectiveTimesDesc")
                );
            }

            return schoolZone;
        }
    }

    /**
     * Returns the school division with the given name, or null if no such
     * school division exists.
     */
    public SchoolDivision getSchoolDivision(
        String name
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM schoolDivision
            WHERE name = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, name);

            ResultSet results = statement.executeQuery();

            SchoolDivision schoolDivision = null;
            if (results.next()) {
                schoolDivision = new SchoolDivision(
                    results.getString("name"),
                    results.getString("websiteUrl")
                );
            }

            return schoolDivision;
        }
    }

    /**
     * Returns the school division ward with the given school division
     * and ward ID, or null if no such school division ward exists.
     */
    public SchoolDivisionWard getSchoolDivisionWard(
        SchoolDivision schoolDivision, int wardID
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM schoolDivisionWard
            WHERE
                schoolDivisionName = ? AND
                wardID = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, schoolDivision.name());
            statement.setInt(2, wardID);

            ResultSet results = statement.executeQuery();

            SchoolDivisionWard schoolDivisionWard = null;
            if (results.next()) {
                schoolDivisionWard = new SchoolDivisionWard(
                    schoolDivision, wardID
                );
            }

            return schoolDivisionWard;
        }
    }

    /**
     * Returns the neighbourhood with the given name, or null if no such
     * neighbourhood exists.
     */
    public Neighbourhood getNeighbourhood(String name) throws SQLException {
        final String query = """
            SELECT *
            FROM neighbourhood
            WHERE
                name = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, name);

            ResultSet results = statement.executeQuery();

            Neighbourhood neighbourhood = null;
            if (results.next()) {
                neighbourhood = new Neighbourhood(
                    results.getString("name")
                );
            }

            return neighbourhood;
        }
    }

    /**
     * Returns the neighbourhood ward with the given neighbourhood and ward
     * ID, or null if no such neighbourhood ward exists.
     */
    public NeighbourhoodWard getNeighbourhoodWard(
        Neighbourhood neighbourhood, int wardID
    ) throws SQLException {
        final String query = """
            SELECT *
            FROM neighbourhoodWard
            WHERE
                neighbourhoodName = ? AND
                wardID = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, neighbourhood.name());
            statement.setInt(2, wardID);

            ResultSet results = statement.executeQuery();

            NeighbourhoodWard neighbourhoodWard = null;
            if (results.next()) {
                neighbourhoodWard = new NeighbourhoodWard(
                    neighbourhood, wardID
                );
            }

            return neighbourhoodWard;
        }
    }

    /**
     * Returns the plow zone with the given zone ID, or null if no such plow
     * zone exists.
     */
    public PlowZone getPlowZone(String zoneID) throws SQLException {
        final String query = """
            SELECT *
            FROM plowZone
            WHERE zoneID = ?
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, zoneID);

            ResultSet results = statement.executeQuery();

            PlowZone plowZone = null;
            if (results.next()) {
                plowZone = new PlowZone(
                    results.getString("zoneID"),
                    results.getString("name")
                );
            }

            return plowZone;
        }
    }

    /***
     * Returns the percentage of the given road which contains the given number
     * of lanes.
     */
    public double getLaneCountPercentage(
        String roadName, String roadQualifier, int numLanes
    ) throws SQLException {
        final String query = """
            WITH segmentPercentage AS (
            	SELECT
            		road.name,
            		road.qualifier,
            		segment.startMeasure,\s
            		segment.endMeasure,
            		segment.numLanes,
            		100.00 * (segment.endMeasure - segment.startMeasure)\s
            		/ (road.endMeasure - road.startMeasure) AS percentageOfRoad
            	FROM road
            	LEFT JOIN segment ON
            		road.name = segment.roadName AND
            		road.qualifier = segment.roadQualifier
            )
            SELECT SUM(percentageOfRoad) AS totalPercentage
            FROM segmentPercentage
            WHERE\s
            	name = ? AND
            	qualifier = ? AND 
            	numLanes = ?;
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, roadName);
            statement.setString(2, roadQualifier);
            statement.setInt(3, numLanes);

            ResultSet results = statement.executeQuery();

            if (!results.next()) {
                return 0.00;
            }

            return results.getDouble("totalPercentage");
        }
    }

    /**
     * Returns detailed information for the first 30 segments of the road with
     * the given name (including speed limit information).
     */
    public ArrayList<RoadInfo> getRoadInfo(
        String roadName
    ) throws SQLException {
        final String query = """
            SELECT DISTINCT TOP 30
                segment.roadName,
                segment.roadQualifier,
                speedLimit.maxKmPerHour,
                segment.numLanes,
                segment.streetClass,
                segment.oneway,
                IIF(segment.startMeasure > speedLimit.startMeasure OR speedLimit.startMeasure IS NULL,
                    segment.startMeasure, speedLimit.startMeasure) AS startMeasure, -- i.e. GREATEST()
                IIF(segment.endMeasure < speedLimit.endMeasure OR speedLimit.endMeasure IS NULL,
                    segment.endMeasure, speedLimit.endMeasure) AS endMeasure -- i.e. LEAST()
            FROM road LEFT JOIN segment ON
                road.name = segment.roadName AND
                road.qualifier = segment.roadQualifier
            LEFT JOIN speedLimit ON
                segment.roadName = speedLimit.roadName AND
                segment.roadQualifier = speedLimit.roadQualifier AND
                segment.startMeasure < speedLimit.endMeasure AND
                speedLimit.startMeasure < segment.endMeasure
            WHERE segment.roadName = ?
            ORDER BY startMeasure
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, roadName);

            ResultSet results = statement.executeQuery();


            ArrayList<RoadInfo> roadInfos = new ArrayList<>();
            while (results.next()) {
                Integer maxKmPerHour = results.getInt("maxKmPerHour");
                if (results.wasNull()) {
                    maxKmPerHour = null;
                }

                roadInfos.add(new RoadInfo(
                    results.getString("roadName"),
                    results.getString("roadQualifier"),
                    maxKmPerHour,
                    results.getInt("numLanes"),
                    results.getString("streetClass"),
                    results.getBoolean("oneWay"),
                    results.getDouble("startMeasure"),
                    results.getDouble("endMeasure")
                ));
            }

            return roadInfos;
        }
    }
}
