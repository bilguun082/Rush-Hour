package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.*;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Factory Method Pattern</strong> — Concrete loader that reads a board
 * configuration from a plain-text ({@code .txt}) file.
 *
 * <h3>File format</h3>
 * The text file consists of header lines followed by one vehicle per line:
 * <pre>
 * rows=6
 * cols=12
 * # id  row  col  orientation  length  target
 * A     1    9    H            2       true
 * B     1    0    H            2       true
 * C     0    0    H            2       false
 * </pre>
 *
 * <ul>
 *   <li>Lines starting with {@code #} are comments and are ignored.</li>
 *   <li>{@code rows=} and {@code cols=} header lines set board dimensions
 *       (default 6×12 if absent).</li>
 *   <li>{@code H} = HORIZONTAL, {@code V} = VERTICAL.</li>
 *   <li>All coordinates are zero-indexed internally.</li>
 * </ul>
 *
 * <p>Falls back to {@link DefaultBoardLoader} if the file cannot be found or parsed.
 */
public class TxtBoardLoader extends BoardLoader {

    /** Classpath-relative or absolute path to the text file. */
    private final String resourcePath;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a text loader for the given classpath resource path.
     *
     * @param resourcePath path to the {@code .txt} file (classpath-relative)
     */
    public TxtBoardLoader(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    // -------------------------------------------------------------------------
    // BoardLoader
    // -------------------------------------------------------------------------

    /**
     * Loads the board from the text file, or falls back to the default board
     * if the resource is missing or contains a parse error.
     *
     * @return a valid {@link Board}; never {@code null}
     */
    @Override
    public Board load() {
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            System.err.println("[TxtBoardLoader] Resource not found: " + resourcePath + " — using default.");
            return new DefaultBoardLoader().load();
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            int rows = Board.DEFAULT_ROWS;
            int cols = Board.DEFAULT_COLS;
            List<Vehicle> vehicles = new ArrayList<>();

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                if (line.startsWith("rows=")) {
                    rows = Integer.parseInt(line.substring(5).trim());
                    continue;
                }
                if (line.startsWith("cols=")) {
                    cols = Integer.parseInt(line.substring(5).trim());
                    continue;
                }

                // Vehicle line: id  row  col  orientation  length  target
                String[] parts = line.split("\\s+");
                if (parts.length < 5) continue;

                char        id     = parts[0].charAt(0);
                int         row    = Integer.parseInt(parts[1]);
                int         col    = Integer.parseInt(parts[2]);
                Orientation orient = parts[3].equalsIgnoreCase("H")
                        ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                int         len    = Integer.parseInt(parts[4]);
                boolean     target = parts.length > 5 && Boolean.parseBoolean(parts[5]);

                vehicles.add(new Vehicle(id, new Position(row, col), len, orient, target));
            }
            return new Board(vehicles, rows, cols);

        } catch (Exception e) {
            System.err.println("[TxtBoardLoader] Parse error: " + e.getMessage() + " — using default.");
            return new DefaultBoardLoader().load();
        }
    }
}
