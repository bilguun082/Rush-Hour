package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Factory Method Pattern</strong> — Concrete loader for the hardcoded
 * default 6×12 Rush Hour board.
 *
 * <p>This loader is used as a fallback when no external configuration file is
 * available. It produces a balanced, contested 2-player board where both hero
 * cars must clear obstacles before reaching their exits.
 *
 * <h3>Default layout</h3>
 * <pre>
 *   col:  a  b  c  d  e  f  g  h  i  j  k  l
 * row 1:  C  C  .  .  1  .  .  .  2  .  D  D
 * row 2:  .  .  A  A  1  .  3  .  2  .  4  . → [EXIT A]
 * row 3:  .  5  .  .  1  .  3  .  .  .  4  .
 * row 4: ←.  5  .  6  6  .  3  .  B  B  4  .
 * row 5:  .  .  .  7  .  .  .  E  E  .  .  .
 * row 6:  .  F  F  7  .  .  8  8  .  .  .  .
 * </pre>
 *
 * <ul>
 *   <li>Car {@code A} (human, exits right) starts at row 2, columns c–d, blocked by obstacles 1, 3, 2, 4.</li>
 *   <li>Car {@code B} (AI, exits left) starts at row 4, columns i–j, blocked by obstacles 3, 6, 5.</li>
 *   <li>All other vehicles are neutral obstacles.</li>
 * </ul>
 */
public class DefaultBoardLoader extends BoardLoader {

    /**
     * Builds and returns the default 6×12 Rush Hour board.
     *
     * @return the hardcoded default {@link Board}
     */
    @Override
    public Board load() {
        List<Vehicle> vehicles = new ArrayList<>();

        // ── Hero cars ─────────────────────────────────────────────────────────
        // Car A: human hero, horizontal, row 1 (0-indexed), cols 2–3, exits right
        vehicles.add(new Vehicle('A', new Position(1, 2),  2, Orientation.HORIZONTAL, true));
        // Car B: AI hero, horizontal, row 3 (0-indexed), cols 8–9, exits left
        vehicles.add(new Vehicle('B', new Position(3, 8),  2, Orientation.HORIZONTAL, true));

        // ── Obstacle vehicles ──────────────────────────────────────────────────
        // Row 0 (top)
        vehicles.add(new Vehicle('C', new Position(0, 0),  2, Orientation.HORIZONTAL, false));
        vehicles.add(new Vehicle('D', new Position(0, 10), 2, Orientation.HORIZONTAL, false));
        // Column 4, rows 0–2 (blocks A's right path)
        vehicles.add(new Vehicle('1', new Position(0, 4),  3, Orientation.VERTICAL,   false));
        // Column 8, rows 0–1
        vehicles.add(new Vehicle('2', new Position(0, 8),  2, Orientation.VERTICAL,   false));
        // Column 6, rows 1–3 (blocks both A and B)
        vehicles.add(new Vehicle('3', new Position(1, 6),  3, Orientation.VERTICAL,   false));
        // Column 10, rows 1–3 (blocks A near exit)
        vehicles.add(new Vehicle('4', new Position(1, 10), 3, Orientation.VERTICAL,   false));
        // Column 1, rows 2–3 (blocks B near exit)
        vehicles.add(new Vehicle('5', new Position(2, 1),  2, Orientation.VERTICAL,   false));
        // Row 3, cols 3–4 (blocks B's left path)
        vehicles.add(new Vehicle('6', new Position(3, 3),  2, Orientation.HORIZONTAL, false));
        // Column 3, rows 4–5
        vehicles.add(new Vehicle('7', new Position(4, 3),  2, Orientation.VERTICAL,   false));
        // Row 4, cols 7–8
        vehicles.add(new Vehicle('E', new Position(4, 7),  2, Orientation.HORIZONTAL, false));
        // Row 5, cols 1–2
        vehicles.add(new Vehicle('F', new Position(5, 1),  2, Orientation.HORIZONTAL, false));
        // Row 5, cols 6–7
        vehicles.add(new Vehicle('8', new Position(5, 6),  2, Orientation.HORIZONTAL, false));

        return new Board(vehicles, 6, 12);
    }
}
