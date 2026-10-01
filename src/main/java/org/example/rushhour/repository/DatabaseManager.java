package org.example.rushhour.repository;

import java.sql.*;

/**
 * Manages the lifecycle of the embedded H2 database connection.
 *
 * <p>Uses H2 in <em>file mode</em> so game results and saved board configurations
 * persist between application runs. The database file is stored at
 * {@code ./data/rushhour_db} relative to the working directory.
 *
 * <p>The schema is initialized automatically on the first connection via
 * {@link #initSchema(Connection)}.
 *
 * <h3>Schema</h3>
 * <pre>{@code
 * game_results  – one row per completed game
 * boards        – named board configurations saved from the board editor
 * }</pre>
 *
 * <p>This class uses a single shared {@link Connection} (singleton pattern),
 * which is sufficient for a single-user desktop application.
 */
public class DatabaseManager {

    /** JDBC URL for H2 file-mode database. {@code DB_CLOSE_DELAY=-1} keeps it open. */
    private static final String JDBC_URL  = "jdbc:h2:./data/rushhour_db;DB_CLOSE_DELAY=-1";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASS = "";

    /** Singleton connection instance. */
    private static Connection connection;

    /** Private constructor — utility class. */
    private DatabaseManager() { }

    // -------------------------------------------------------------------------
    // Connection management
    // -------------------------------------------------------------------------

    /**
     * Returns the shared JDBC {@link Connection}, creating and initialising it
     * on the first call.
     *
     * @return the open database connection
     * @throws SQLException if the connection cannot be established
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.h2.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("H2 JDBC driver not found on classpath", e);
            }
            connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
            initSchema(connection);
        }
        return connection;
    }

    /**
     * Creates all required tables if they do not already exist.
     * Called automatically on first connection.
     *
     * @param conn the active database connection
     * @throws SQLException if DDL execution fails
     */
    private static void initSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // Game results table — one row per completed game
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS game_results (
                        id               INT AUTO_INCREMENT PRIMARY KEY,
                        played_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        board_name       VARCHAR(100),
                        board_rows       INT NOT NULL,
                        board_cols       INT NOT NULL,
                        winner           VARCHAR(50) NOT NULL,
                        total_moves      INT NOT NULL,
                        duration_seconds INT
                    )
                    """);

            // Named board configurations saved from the board editor
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS boards (
                        id          INT AUTO_INCREMENT PRIMARY KEY,
                        name        VARCHAR(100) NOT NULL UNIQUE,
                        rows        INT NOT NULL,
                        cols        INT NOT NULL,
                        config_json TEXT NOT NULL,
                        created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
        }
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    /**
     * Closes the shared database connection.
     * Should be called on application shutdown to release file locks.
     */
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
