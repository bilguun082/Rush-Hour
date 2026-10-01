package org.example.rushhour.pattern.factory;

import com.google.gson.*;
import org.example.rushhour.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Factory Method Pattern</strong> — Concrete loader that reads a board
 * configuration from a JSON resource file on the classpath.
 *
 * <h3>Expected JSON format</h3>
 * <pre>{@code
 * {
 *   "rows": 6,
 *   "cols": 12,
 *   "vehicles": [
 *     { "id": "A", "row": 1, "col": 9, "length": 2, "orientation": "HORIZONTAL", "target": true },
 *     { "id": "B", "row": 1, "col": 0, "length": 2, "orientation": "HORIZONTAL", "target": true },
 *     { "id": "C", "row": 0, "col": 0, "length": 2, "orientation": "HORIZONTAL", "target": false }
 *   ]
 * }
 * }</pre>
 *
 * <p>If the {@code "rows"} or {@code "cols"} fields are absent, the defaults
 * {@code 6} and {@code 12} are used. If the resource file cannot be found or
 * parsed, this loader transparently falls back to the {@link DefaultBoardLoader}.
 */
public class JsonBoardLoader extends BoardLoader {

    /** Classpath-relative path to the JSON resource, e.g. {@code "default_board.json"}. */
    private final String resourcePath;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a JSON loader for the given classpath resource.
     *
     * @param resourcePath path to the JSON file relative to the classpath root
     */
    public JsonBoardLoader(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    // -------------------------------------------------------------------------
    // BoardLoader
    // -------------------------------------------------------------------------

    /**
     * Loads the board from the JSON resource, or falls back to the default board
     * if the resource is missing or malformed.
     *
     * @return a valid {@link Board}; never {@code null}
     */
    @Override
    public Board load() {
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            System.err.println("[JsonBoardLoader] Resource not found: " + resourcePath + " — using default board.");
            return new DefaultBoardLoader().load();
        }

        try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            int rows = root.has("rows") ? root.get("rows").getAsInt() : Board.DEFAULT_ROWS;
            int cols = root.has("cols") ? root.get("cols").getAsInt() : Board.DEFAULT_COLS;

            JsonArray arr = root.getAsJsonArray("vehicles");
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

        } catch (Exception e) {
            System.err.println("[JsonBoardLoader] Parse error: " + e.getMessage() + " — using default board.");
            return new DefaultBoardLoader().load();
        }
    }
}
