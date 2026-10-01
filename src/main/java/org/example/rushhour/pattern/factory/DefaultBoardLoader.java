package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Factory Method Pattern</strong> — Concrete loader for the hardcoded
 * default 6×12 Rush Hour board.
 *
 * <p>This loader is used as a fallback when no external configuration file is
 * available. It produces a fully playable, solvable board suitable for testing.
 *
 * <h3>Default layout</h3>
 * <pre>
 *   col:  a  b  c  d  e  f  g  h  i  j  k  l
 * row 1:  C  C  .  .  .  1  .  .  .  .  D  D
 * row 2: ←B  B  .  2  .  .  .  3  3  A  A  .→
 * row 3:  .  .  .  2  .  .  .  .  .  4  .  .
 * row 4:  .  5  5  .  .  6  6  .  .  4  .  .
 * row 5:  .  .  F  F  .  .  .  7  7  .  .  .
 * row 6:  .  .  .  .  .  E  E  .  .  .  .  .
 * </pre>
 *
 * <ul>
 *   <li>Car {@code A} (human, exits right) starts at row 2, columns j–k.</li>
 *   <li>Car {@code B} (AI, exits left) starts at row 2, columns a–b.</li>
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
        // Car A: human hero, horizontal, row 1 (0-indexed), cols 9–10, exits right
        vehicles.add(new Vehicle('A', new Position(1, 9),  2, Orientation.HORIZONTAL, true));
        // Car B: AI hero, horizontal, row 1 (0-indexed), cols 0–1, exits left
        vehicles.add(new Vehicle('B', new Position(1, 0),  2, Orientation.HORIZONTAL, true));

        // ── Obstacle vehicles ──────────────────────────────────────────────────
        // Row 0 (top)
        vehicles.add(new Vehicle('C', new Position(0, 0),  2, Orientation.HORIZONTAL, false));
        vehicles.add(new Vehicle('D', new Position(0, 10), 2, Orientation.HORIZONTAL, false));
        // Column 5, rows 0–1
        vehicles.add(new Vehicle('1', new Position(0, 5),  2, Orientation.VERTICAL,   false));
        // Column 3, rows 1–2
        vehicles.add(new Vehicle('2', new Position(1, 3),  2, Orientation.VERTICAL,   false));
        // Row 1, cols 7–8
        vehicles.add(new Vehicle('3', new Position(1, 7),  2, Orientation.HORIZONTAL, false));
        // Column 9, rows 2–3
        vehicles.add(new Vehicle('4', new Position(2, 9),  2, Orientation.VERTICAL,   false));
        // Row 3, cols 1–2
        vehicles.add(new Vehicle('5', new Position(3, 1),  2, Orientation.HORIZONTAL, false));
        // Row 3, cols 5–6
        vehicles.add(new Vehicle('6', new Position(3, 5),  2, Orientation.HORIZONTAL, false));
        // Row 4, cols 2–3
        vehicles.add(new Vehicle('F', new Position(4, 2),  2, Orientation.HORIZONTAL, false));
        // Row 4, cols 7–8
        vehicles.add(new Vehicle('7', new Position(4, 7),  2, Orientation.HORIZONTAL, false));
        // Row 5, cols 5–6
        vehicles.add(new Vehicle('E', new Position(5, 5),  2, Orientation.HORIZONTAL, false));

        return new Board(vehicles, 6, 12);
    }
}
