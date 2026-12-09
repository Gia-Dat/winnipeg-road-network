package database_client;
import java.sql.*;

public class DBEraser {
    private final Connection db;

    public DBEraser(Connection db) {
        this.db = db;
    }

    /**
     * Deletes all data from all tables.
     */
    public void deleteAll() throws SQLException {
        final String query = """
            DELETE FROM address;
            DELETE FROM schoolZone;
            DELETE FROM speedLimit;
            DELETE FROM segment;
            DELETE FROM road;
            DELETE FROM plowZone;
            DELETE FROM schoolDivisionWard;
            DELETE FROM schoolDivision;
            DELETE FROM neighbourhoodWard;
            DELETE FROM neighbourhood;
        """;

        try (Statement statement = this.db.createStatement()) {
            statement.execute(query);
        }
    }
}
