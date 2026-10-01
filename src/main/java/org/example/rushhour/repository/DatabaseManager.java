package org.example.rushhour.repository;

import java.sql.*;

/**
 * Manages the lifecycle of the embedded H2 database connection.
 *
 * <p>Uses H2 in FILE mode so data persists between application runs:
 * {@code jdbc:h2:./data/rushhour_db}
 *
 * <p>The schema is created (if not exists) on first connection via {@code schema.sql}.
 */
public class DatabaseManager {

    /** H2 file-based database stored next to the working directory. */
    private static final String JDBC_URL      = "jdbc:h2:./data/rushhour_db;DB_CLOSE_DELAY=-1";
    private static final String JDBC_USER     = "sa";
    private static final String JDBC_PASSWORD = "";

    /** Singleton connection — sufficient for a single-user desktop app. */
    private static Connection connection;

    private DatabaseManager() {}

    /**
     * Returns the shared connection, initialising it (and the schema) on first call.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.h2.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("H2 driver not found on classpath", e);
            }
            connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            initSchema(connection);
        }
        return connection;
    }

    /** Creates the game_results table if it doesn't already exist. */
    private static void initSchema(Connection conn) throws SQLException {
        String ddl = """
                CREATE TABLE IF NOT EXISTS game_results (
                    id             INT AUTO_INCREMENT PRIMARY KEY,
                    played_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    board_rows     INT NOT NULL,
                    board_cols     INT NOT NULL,
                    winner         VARCHAR(20) NOT NULL,
                    total_moves    INT NOT NULL,
                    duration_seconds INT
                );
                """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        }
    }

    /** Closes the connection (call on application exit). */
    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println("[DatabaseManager] Error closing connection: " + e.getMessage());
            }
        }
    }
}
