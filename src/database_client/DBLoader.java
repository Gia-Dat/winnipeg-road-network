package database_client;

import records.*;

import javax.lang.model.type.ArrayType;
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
                        results.getDouble("endMeasure"));
            }

            return road;
        }
    }

    /**
     * Returns the segment of the given road with the given start measure, or
     * null if no such segment exists.
     */
    public Segment getSegment(
            Road road, double startMeasure) throws SQLException {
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
                        results.getBoolean("oneWay"));
            }

            return segment;
        }
    }

    /**
     * Returns the speed limit for the given road with the given start measure,
     * or null if no such speed limit exists.
     */
    public SpeedLimit getSpeedLimit(
            Road road, double startMeasure) throws SQLException {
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
                        results.getInt("maxKmPerHour"));
            }

            return speedLimit;
        }
    }

    /**
     * Returns the school zone corresponding to the given speed limit, or
     * null if no such school zone exists.
     */
    public SchoolZone getSchoolZone(
            SpeedLimit speedLimit) throws SQLException {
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
                        results.getString("effectiveTimesDesc"));
            }

            return schoolZone;
        }
    }

    /**
     * Returns the school division with the given name, or null if no such
     * school division exists.
     */
    public SchoolDivision getSchoolDivision(
            String name) throws SQLException {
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
                        results.getString("websiteUrl"));
            }

            return schoolDivision;
        }
    }

    /**
     * Returns the school division ward with the given school division
     * and ward ID, or null if no such school division ward exists.
     */
    public SchoolDivisionWard getSchoolDivisionWard(
            SchoolDivision schoolDivision, int wardID) throws SQLException {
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
                        schoolDivision, wardID);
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
                        results.getString("name"));
            }

            return neighbourhood;
        }
    }

    /**
     * Returns the neighbourhood ward with the given neighbourhood and ward
     * ID, or null if no such neighbourhood ward exists.
     */
    public NeighbourhoodWard getNeighbourhoodWard(
            Neighbourhood neighbourhood, int wardID) throws SQLException {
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
                        neighbourhood, wardID);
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
                        results.getString("name"));
            }

            return plowZone;
        }
    }

    /***
     * Returns the percentage of the given road which contains the given number
     * of lanes.
     */
    public double getLaneCountPercentage(
            String roadName, String roadQualifier, int numLanes) throws SQLException {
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
     * Returns the names of all roads whose name contains the given keyword.
     */
    public ArrayList<String> getRoadsByPartialMatch(String partialRoadName)
            throws SQLException {
        final String query = """
                    SELECT DISTINCT TOP 50 name
                    FROM road
                    WHERE name LIKE ?
                """;

        ArrayList<String> similarNames = new ArrayList<>();

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, "%" + partialRoadName + "%");

            ResultSet results = statement.executeQuery();
            while (results.next()) {
                similarNames.add(results.getString("name"));
            }
        }

        return similarNames;
    }

    /**
     * Returns all addresses whose full description (street number, road name,
     * and road qualifier) contains the given keyword(s).
     */
    public ArrayList<Address> getAddressesByPartialMatch(String address)
        throws SQLException {
        final String query = """
            SELECT TOP 20 *
            FROM address
            WHERE CONCAT(streetNumber, ' ', roadName, ' ', roadQualifier) LIKE ?
            ORDER BY roadName, streetNumber;
        """;

        ArrayList<Address> matchingAddresses = new ArrayList<>();

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, "%" + address + "%");

            ResultSet results = statement.executeQuery();
            while (results.next()) {
                matchingAddresses.add(new Address(
                    results.getInt("streetNumber"),
                    results.getString("roadName"),
                    results.getString("roadQualifier"),
                    results.getString("neighbourhood"),
                    results.getInt("neighbourhoodWard"),
                    results.getString("schoolDivision"),
                    results.getInt("schoolDivisionWard"),
                    results.getString("plowZone"),
                    results.getDouble("latitude"),
                    results.getDouble("longitude")
                ));
            }
        }

        return matchingAddresses;
    }

    /**
     * Returns all neighbourhoods whose name contains the given keyword(s).
     */
    public ArrayList<String> getNeighbourhoodsByPartialMatch(
        String partialNeighbourhoodName
    ) throws SQLException {
        final String query = """
            SELECT DISTINCT name
            FROM neighbourhood
            WHERE name LIKE ?
            ORDER BY name
        """;

        ArrayList<String> neighbourhoodNames = new ArrayList<>();

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, "%" + partialNeighbourhoodName + "%");

            ResultSet results = statement.executeQuery();
            while (results.next()) {
                neighbourhoodNames.add(results.getString("name"));
            }
        }

        return neighbourhoodNames;
    }

    /**
     * Returns all school divisions whose name contains the given keyword(s).
     */
    public ArrayList<SchoolDivision> getSchoolDivisionsByPartialMatch(
        String partialSchoolDivisionName
    ) throws SQLException {
        final String query = """
            SELECT DISTINCT *
            FROM schoolDivision
            WHERE name LIKE ?
            ORDER BY name
        """;

        ArrayList<SchoolDivision> matchingDivisions = new ArrayList<>();

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, "%" + partialSchoolDivisionName + "%");

            ResultSet results = statement.executeQuery();
            while (results.next()) {
                matchingDivisions.add(new SchoolDivision(
                    results.getString("name"),
                    results.getString("websiteUrl")
                ));
            }
        }

        return matchingDivisions;
    }

    /**
     * Returns detailed information for the first 30 segments of the road with
     * the given name (including speed limit information).
     */
    public ArrayList<RoadInfo> getRoadInfo(
            String roadName) throws SQLException {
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
                        results.getDouble("endMeasure")));
            }

            return roadInfos;
        }
    }

    /** Returns the first 15 neighbourhoods split across school divisions. */
    public ArrayList<SplitNeighbourhoodInfo> getSplitNeighbourhoods() throws SQLException {
        final String query = """
                    WITH counts AS (
                        SELECT neighbourhood, schoolDivision, COUNT(*) AS n
                        FROM address
                        GROUP BY neighbourhood, schoolDivision
                    ),
                    ranked AS (
                        SELECT *,
                            SUM(n) OVER (PARTITION BY neighbourhood) AS total,
                            COUNT(*) OVER (PARTITION BY neighbourhood) AS divisions,
                            ROW_NUMBER() OVER (
                                PARTITION BY neighbourhood ORDER BY n DESC, schoolDivision
                            ) AS rk
                        FROM counts
                    )
                    SELECT TOP 15 neighbourhood, divisions,
                        schoolDivision AS dominantDivision,
                        ROUND(100.0 * n / total, 1) AS pctInDominant
                    FROM ranked
                    WHERE rk = 1 AND divisions > 1
                    ORDER BY divisions DESC, pctInDominant ASC, neighbourhood;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query);
                ResultSet results = statement.executeQuery()) {
            ArrayList<SplitNeighbourhoodInfo> neighbourhoods = new ArrayList<>();
            while (results.next()) {
                neighbourhoods.add(new SplitNeighbourhoodInfo(
                        results.getString("neighbourhood"),
                        results.getInt("divisions"),
                        results.getString("dominantDivision"),
                        results.getDouble("pctInDominant")));
            }
            return neighbourhoods;
        }
    }

    /** Returns the first 20 wards above their own division's average. */
    public ArrayList<WardAddressInfo> getAboveAverageWards() throws SQLException {
        final String query = """
                    WITH wardCounts AS (
                        SELECT sdw.schoolDivisionName, sdw.wardID, sd.websiteUrl,
                            COUNT(a.addressID) AS addresses
                        FROM schoolDivisionWard sdw
                        JOIN schoolDivision sd ON sd.name = sdw.schoolDivisionName
                        LEFT JOIN address a ON a.schoolDivisionWard = sdw.wardID
                            AND a.schoolDivision = sdw.schoolDivisionName
                        GROUP BY sdw.schoolDivisionName, sdw.wardID, sd.websiteUrl
                    ),
                    wardAverage AS (
                        SELECT *, AVG(addresses * 1.0) OVER (
                            PARTITION BY schoolDivisionName
                        ) AS avgAddresses
                        FROM wardCounts
                    )
                    SELECT TOP 20 schoolDivisionName, wardID, websiteUrl, addresses
                    FROM wardAverage
                    WHERE addresses > avgAddresses
                    ORDER BY addresses DESC, schoolDivisionName, wardID;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query);
                ResultSet results = statement.executeQuery()) {
            ArrayList<WardAddressInfo> wards = new ArrayList<>();
            while (results.next()) {
                wards.add(new WardAddressInfo(
                        results.getString("schoolDivisionName"),
                        results.getInt("wardID"),
                        results.getString("websiteUrl"),
                        results.getInt("addresses")));
            }
            return wards;
        }
    }

    /** Returns neighbourhoods containing addresses in both chosen divisions. */
    public ArrayList<String> getSharedNeighbourhoods(
            String divisionA, String divisionB) throws SQLException {
        final String query = """
                    SELECT neighbourhood FROM address WHERE schoolDivision = ?
                    INTERSECT
                    SELECT neighbourhood FROM address WHERE schoolDivision = ?
                    ORDER BY neighbourhood;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setString(1, divisionA);
            statement.setString(2, divisionB);
            try (ResultSet results = statement.executeQuery()) {
                ArrayList<String> neighbourhoods = new ArrayList<>();
                while (results.next()) {
                    neighbourhoods.add(results.getString("neighbourhood"));
                }
                return neighbourhoods;
            }
        }
    }

    public ArrayList<MultiPZNeighbourhoodInfo> getMultiPZNeighbourhoods()
            throws SQLException {

        final String query = """
                    SELECT
                        neighbourhood,
                        COUNT(DISTINCT plowZone) AS zoneCount
                    FROM address
                    GROUP BY neighbourhood
                    HAVING COUNT(DISTINCT plowZone) > 1
                    ORDER BY zoneCount DESC, neighbourhood;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query);
                ResultSet results = statement.executeQuery()) {

            ArrayList<MultiPZNeighbourhoodInfo> neighbourhoods = new ArrayList<>();

            while (results.next()) {
                neighbourhoods.add(
                        new MultiPZNeighbourhoodInfo(
                                results.getString("neighbourhood"),
                                results.getInt("zoneCount")));
            }

            return neighbourhoods;
        }
    }

    public PlowZoneImpactInfo getPlowZoneImpact(String plowZone) throws SQLException {
        
        // each plow zones address and neighbourhood and wards reach 
        final String query = """
            SELECT
                plowZone,
                COUNT(*) AS addressCount,
                COUNT(DISTINCT neighbourhood) AS neighbourhoodCount,
                COUNT(DISTINCT neighbourhoodWard) AS wardCount
            FROM address
            WHERE plowZone = ?
            GROUP BY plowZone;
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {

            statement.setString(1, plowZone);

            try (ResultSet results = statement.executeQuery()) {

                if (results.next()) {
                    return new PlowZoneImpactInfo(
                        results.getString("plowZone"),
                        results.getInt("addressCount"),
                        results.getInt("neighbourhoodCount"),
                        results.getInt("wardCount")
                    );
                }

                throw new SQLException("No plow zone found with that ID.");
            }
        }
    }

    public ArrayList<String> getAddressPlowZones(int streetNumber, String roadName) throws SQLException {

        // simple query prints out plow zones assigned to a single address (service calls)
        final String query = """
            SELECT DISTINCT plowZone
            FROM address
            WHERE streetNumber = ?
            AND roadName = ?
            AND plowZone IS NOT NULL
            ORDER BY plowZone;
        """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {

            statement.setInt(1, streetNumber);
            statement.setString(2, roadName);

            try (ResultSet results = statement.executeQuery()) {

                ArrayList<String> zones = new ArrayList<>();

                while (results.next()) {
                    zones.add(results.getString("plowZone"));
                }

                return zones;
            }
        }
    }
    /**
     * Returns each school division along with the total number of addresses
     * within it and the number and percentage of those addresses in school
     * zones.
     */
    public ArrayList<AddressesBySchoolDivision> getAddressesBySchoolDivision()
            throws SQLException {
        final String query = """
                    WITH szStreets AS (
                        	SELECT DISTINCT roadName, roadQualifier FROM SchoolZone
                        )
                        SELECT a.schoolDivision,
                        	COUNT(*) AS totalAddresses,
                        	SUM(CASE WHEN s.roadName IS NOT NULL THEN 1 ELSE 0 END) AS onSchoolZoneStreet,
                        	ROUND(100.0 * SUM(CASE WHEN s.roadName IS NOT NULL THEN 1 ELSE 0 END)/COUNT(*), 2) AS pct
                        FROM Address a
                        LEFT JOIN szStreets s
                        ON a.roadName = s.roadName AND a.roadQualifier = s.roadQualifier
                        GROUP BY a.schoolDivision
                        ORDER BY pct DESC;
                """;

        ArrayList<AddressesBySchoolDivision> addressesBySchoolDivision = new ArrayList<>();

        try (Statement statement = this.db.createStatement()) {
            statement.execute(query);

            ResultSet results = statement.getResultSet();

            while (results.next()) {
                addressesBySchoolDivision.add(new AddressesBySchoolDivision(
                        results.getString("schoolDivision"),
                        results.getInt("totalAddresses"),
                        results.getInt("onSchoolZoneStreet"),
                        results.getDouble("pct")));
            }
        }

        return addressesBySchoolDivision;
    }

    /**
     * Returns the names of all neighbourhoods that are only partially covered
     * by some plow zone.
     */
    public ArrayList<String> getNeighbourhoodsWithPartialPlowzoneCoverage()
            throws SQLException {
        final String query = """
                    SELECT neighbourhood\s
                        FROM address\s
                        WHERE plowZone IS NOT NULL

                        INTERSECT

                        SELECT neighbourhood\s
                        FROM address\s
                        WHERE plowZone IS NULL
                        ORDER BY neighbourhood;
                """;

        ArrayList<String> neighbourhoods = new ArrayList<>();

        try (Statement statement = this.db.createStatement()) {
            statement.execute(query);

            ResultSet results = statement.getResultSet();

            while (results.next()) {
                neighbourhoods.add(results.getString("neighbourhood"));
            }
        }

        return neighbourhoods;
    }

    /**
     * Returns the top 10 neighbourhoods with the highest share of addresses
     * outside any plow zone, compared against the city average.
     */
    public ArrayList<UncoveredNeighbourhoodInfo> getUncoveredNeighbourhoods(
            int minAddresses) throws SQLException {
        final String query = """
                    WITH hood AS (
                        SELECT neighbourhood,
                               COUNT(*) AS total,
                               SUM(CASE WHEN plowZone IS NULL THEN 1 ELSE 0 END) AS uncovered
                        FROM address
                        GROUP BY neighbourhood
                        HAVING COUNT(*) >= ?
                    ),
                    city AS (
                        SELECT 100.0 * SUM(CASE WHEN plowZone IS NULL THEN 1 ELSE 0 END) / COUNT(*) AS pct
                        FROM address
                    )
                    SELECT TOP 10
                           h.neighbourhood,
                           h.total,
                           h.uncovered,
                           ROUND(100.0 * h.uncovered / h.total, 2) AS pctUncovered,
                           ROUND(100.0 * h.uncovered / h.total - c.pct, 2) AS pointsAboveCity
                    FROM hood h
                    CROSS JOIN city c
                    ORDER BY pctUncovered DESC, h.neighbourhood;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setInt(1, minAddresses);

            try (ResultSet results = statement.executeQuery()) {
                ArrayList<UncoveredNeighbourhoodInfo> neighbourhoods = new ArrayList<>();
                while (results.next()) {
                    neighbourhoods.add(new UncoveredNeighbourhoodInfo(
                            results.getString("neighbourhood"),
                            results.getInt("total"),
                            results.getInt("uncovered"),
                            results.getDouble("pctUncovered"),
                            results.getDouble("pointsAboveCity")));
                }
                return neighbourhoods;
            }
        }
    }

    /** Returns roads that have both a high speed limit somewhere on the road and a school zone somewhere else. */
    public ArrayList<RiskySchoolZone> getRiskySchoolZones(int minSpeed) throws SQLException {
        final String query = """
                    WITH risky AS (
                       SELECT roadName, roadQualifier FROM SpeedLimit WHERE maxKmPerHour >= ?
                       INTERSECT
                       SELECT roadName, roadQualifier FROM SchoolZone
                   )
                   SELECT r.name, r.qualifier,
                          COUNT(sl.startMeasure) AS limitSegments,
                          MAX(sl.maxKmPerHour) AS maxLimit
                   FROM risky k
                   JOIN Road r ON r.name = k.roadName AND r.qualifier = k.roadQualifier
                   JOIN SpeedLimit sl ON sl.roadName = r.name AND sl.roadQualifier = r.qualifier
                   GROUP BY r.name, r.qualifier
                   ORDER BY maxLimit DESC, limitSegments DESC;
                """;

        try (PreparedStatement statement = this.db.prepareStatement(query)) {
            statement.setInt(1, minSpeed);
            ResultSet results = statement.executeQuery();

            ArrayList<RiskySchoolZone> riskySchoolZones = new ArrayList<>();
            while (results.next()) {
                riskySchoolZones.add(new RiskySchoolZone(
                        results.getString("name"),
                        results.getString("qualifier"),
                        results.getInt("limitSegments"),
                        results.getInt("maxLimit")
                ));
            }
            return riskySchoolZones;
        }
    }

    public ArrayList<RoadSpeedLimitChanges> getRoadsWithMostSpeedLimitChanges() throws SQLException {
        final String query = """
                    WITH sl AS (
                        SELECT roadName, roadQualifier, COUNT(*) AS changes
                        FROM SpeedLimit GROUP BY roadName, roadQualifier
                    ),
                    sz AS (
                        SELECT roadName, roadQualifier, COUNT(*) AS zones
                        FROM SchoolZone GROUP BY roadName, roadQualifier
                    )
                    
                    SELECT TOP 50 r.name, r.qualifier,
                           COALESCE(sl.changes, 0) AS speedLimitChanges,
                           COALESCE(sz.zones, 0)   AS schoolZoneCount
                    FROM Road r
                    LEFT JOIN sl ON sl.roadName = r.name AND sl.roadQualifier = r.qualifier
                    LEFT JOIN sz ON sz.roadName = r.name AND sz.roadQualifier = r.qualifier
                    ORDER BY speedLimitChanges DESC;
                """;

        try (Statement statement = this.db.createStatement()) {
            ResultSet results = statement.executeQuery(query);

            ArrayList<RoadSpeedLimitChanges> speedLimitChanges = new ArrayList<>();
            while (results.next()) {
                speedLimitChanges.add(new RoadSpeedLimitChanges(
                        results.getString("name"),
                        results.getString("qualifier"),
                        results.getInt("speedLimitChanges"),
                        results.getInt("schoolZoneCount")
                ));
            }
            return speedLimitChanges;
        }
    }
}