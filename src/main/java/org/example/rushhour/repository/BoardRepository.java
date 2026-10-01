package org.example.rushhour.repository;

import com.google.gson.*;
import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.DefaultBoardLoader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for saving and loading named board configurations in the H2 database.
 *
 * <p>Board configurations are serialized to JSON using Gson and stored in the
 * {@code boards} table's {@code config_json} column.
 *
 * <h3>Table: {@code boards}</h3>
 * <pre>
 * id | name | rows | cols | config_json | created_at
 * </pre>
 *
 * <h3>JSON config format</h3>
 * <pre>{@code
 * {
 *   "vehicles": [
 *     { "id": "A", "row": 1, "col": 9, "length": 2, "orientation": "HORIZONTAL", "target": true },
 *     ...
 *   ]
 * }
 * }</pre>
 */
public class BoardRepository {

    private final GameLogger log = GameLogger.getInstance();
    private final Gson gson = new Gson();

    // -------------------------------------------------------------------------
    // Write
    // -------------------------------------------------------------------------

    /**
     * Saves a board configuration under the given name.
     *
     * <p>If a board with the same name already exists it is replaced (upsert).
     * The operation runs inside a transaction committed atomically.
     *
     * @param name  unique display name for the board (must not be {@code null})
     * @param board the board to persist (must not be {@code null})
     * @return {@code true} if the save succeeded
     */
    public boolean saveBoard(String name, Board board) {
        String sql = """
                MERGE INTO boards (name, rows, cols, config_json)
                KEY(name)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            ps.setString(1, name);
            ps.setInt(   2, board.getRows());
            ps.setInt(   3, board.getCols());
            ps.setString(4, toJson(board));
            ps.executeUpdate();
            conn.commit();
            log.boardSaved(name);
            return true;

        } catch (SQLException e) {
            log.dbError("saveBoard", e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Read
    // -------------------------------------------------------------------------

    /**
     * Loads a board configuration by its saved name.
     *
     * @param name the name used when the board was saved
     * @return the reconstructed {@link Board}, or {@code null} if not found
     */
    public Board loadBoard(String name) {
        String sql = "SELECT rows, cols, config_json FROM boards WHERE name = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                int    rows = rs.getInt(   "rows");
                int    cols = rs.getInt(   "cols");
                String json = rs.getString("config_json");
                log.boardLoaded(name);
                return fromJson(json, rows, cols);
            }

        } catch (SQLException e) {
            log.dbError("loadBoard", e.getMessage());
            return null;
        }
    }

    /**
     * Returns the names of all saved board configurations, ordered alphabetically.
     *
     * @return list of board names; empty if none have been saved
     */
    public List<String> listBoardNames() {
        String sql = "SELECT name FROM boards ORDER BY name";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) names.add(rs.getString("name"));

        } catch (SQLException e) {
            log.dbError("listBoardNames", e.getMessage());
        }
        return names;
    }

    /**
     * Deletes the board configuration with the given name.
     *
     * @param name the name of the board to delete
     * @return {@code true} if a board was found and deleted
     */
    public boolean deleteBoard(String name) {
        String sql = "DELETE FROM boards WHERE name = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            ps.setString(1, name);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;

        } catch (SQLException e) {
            log.dbError("deleteBoard", e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // JSON serialization helpers
    // -------------------------------------------------------------------------

    /**
     * Serializes a board's vehicle list to a JSON string.
     *
     * @param board the board to serialize
     * @return JSON string representation
     */
    private String toJson(Board board) {
        JsonObject root = new JsonObject();
        JsonArray arr   = new JsonArray();
        for (Vehicle v : board.getVehicles()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id",          String.valueOf(v.getId()));
            obj.addProperty("row",         v.getHeadPosition().row());
            obj.addProperty("col",         v.getHeadPosition().col());
            obj.addProperty("length",      v.getLength());
            obj.addProperty("orientation", v.getOrientation().name());
            obj.addProperty("target",      v.isTargetCar());
            arr.add(obj);
        }
        root.add("vehicles", arr);
        return gson.toJson(root);
    }

    /**
     * Deserializes a board from a JSON string and given dimensions.
     *
     * @param json the JSON string produced by {@link #toJson(Board)}
     * @param rows number of rows (N)
     * @param cols number of columns (M)
     * @return the reconstructed {@link Board}
     */
    private Board fromJson(String json, int rows, int cols) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray  arr  = root.getAsJsonArray("vehicles");
        List<Vehicle> vehicles = new ArrayList<>();

        for (JsonElement el : arr) {
            JsonObject obj    = el.getAsJsonObject();
            char        id    = obj.get("id").getAsString().charAt(0);
            int         row   = obj.get("row").getAsInt();
            int         col   = obj.get("col").getAsInt();
            int         len   = obj.get("length").getAsInt();
            Orientation orient = Orientation.valueOf(obj.get("orientation").getAsString());
            boolean     target = obj.has("target") && obj.get("target").getAsBoolean();
            vehicles.add(new Vehicle(id, new Position(row, col), len, orient, target));
        }
        return new Board(vehicles, rows, cols);
    }
}
