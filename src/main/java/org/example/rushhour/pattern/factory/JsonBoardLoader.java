package org.example.rushhour.pattern.factory;

import com.google.gson.*;
import org.example.rushhour.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory Method Pattern - Concrete loader that reads a board configuration from a JSON resource file on the classpath.
 */
public class JsonBoardLoader extends BoardLoader {

    /**
 * Classpath-relative path to the JSON resource, e.
 */
    private final String resourcePath;
    // Constructor
    /**
 * Creates a JSON loader for the given classpath resource.
 * @param resourcePath path to the JSON file relative to the classpath root
 */
    public JsonBoardLoader(String resourcePath) {
        this.resourcePath = resourcePath;
    }
    // BoardLoader
    /**
 * Loads the board from the JSON resource, or falls back to the default board if the resource is missing or malformed.
 * @return a valid Board; never null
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
