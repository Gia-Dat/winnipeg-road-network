package database_client;
import records.RoadInfo;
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
