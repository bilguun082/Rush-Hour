package org.example.rushhour.pattern.factory;

import com.google.gson.*;
import org.example.rushhour.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Factory — Loads a board from a JSON resource file.
 *
 * <p>Expected JSON format:
 * <pre>{@code
 * {
 *   "vehicles": [
 *     { "id": "A", "row": 2, "col": 9, "length": 2, "orientation": "HORIZONTAL", "target": true },
 *     { "id": "B", "row": 2, "col": 0, "length": 2, "orientation": "HORIZONTAL", "target": true },
 *     ...
 *   ]
 * }
 * }</pre>
 *
 * <p>Falls back to {@link DefaultBoardLoader} if the resource cannot be found or parsed.
 */
public class JsonBoardLoader extends BoardLoader {

    private final String resourcePath;

    public JsonBoardLoader(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    @Override
    public Board load() {
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            System.err.println("[JsonBoardLoader] Resource not found: " + resourcePath + ". Falling back to default.");
            return new DefaultBoardLoader().load();
        }

        try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root    = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray  arr     = root.getAsJsonArray("vehicles");
            List<Vehicle> vehicles = new ArrayList<>();

            for (JsonElement el : arr) {
                JsonObject obj     = el.getAsJsonObject();
                char       id      = obj.get("id").getAsString().charAt(0);
                int        row     = obj.get("row").getAsInt();
                int        col     = obj.get("col").getAsInt();
                int        length  = obj.get("length").getAsInt();
                Orientation orient = Orientation.valueOf(obj.get("orientation").getAsString());
                boolean    target  = obj.has("target") && obj.get("target").getAsBoolean();
                vehicles.add(new Vehicle(id, new Position(row, col), length, orient, target));
            }

            return new Board(vehicles);

        } catch (Exception e) {
            System.err.println("[JsonBoardLoader] Parse error: " + e.getMessage() + ". Falling back to default.");
            return new DefaultBoardLoader().load();
        }
    }
}
