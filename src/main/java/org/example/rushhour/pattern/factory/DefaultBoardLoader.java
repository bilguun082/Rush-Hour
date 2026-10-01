package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Factory — Hardcoded default 6×12 Rush Hour board.
 *
 * <p>Board layout (. = empty, letters = vehicle IDs):
 * <pre>
 *   col: 0  1  2  3  4  5  6  7  8  9  10 11
 * row 0:  C  C  .  .  .  1  .  .  .  .  D  D
 * row 1:  .  .  .  2  .  1  .  .  E  E  .  .
 * row 2:  B  B  .  2  .  .  .  3  3  A  A  .  ← exit row (A exits right, B exits left)
 * row 3:  .  .  .  .  .  .  .  .  .  4  .  .
 * row 4:  .  5  5  .  .  6  6  .  .  4  .  .
 * row 5:  .  .  F  F  .  .  .  7  7  .  .  .
 * </pre>
 */
public class DefaultBoardLoader extends BoardLoader {

    @Override
    public Board load() {
        List<Vehicle> vehicles = new ArrayList<>();

        // === Hero cars ===
        // Car A: horizontal, length 2, row 2, cols 9-10 → exits right
        vehicles.add(new Vehicle('A', new Position(2, 9), 2, Orientation.HORIZONTAL, true));
        // Car B: horizontal, length 2, row 2, cols 0-1 → exits left
        vehicles.add(new Vehicle('B', new Position(2, 0), 2, Orientation.HORIZONTAL, true));

        // === Obstacles ===
        // C: horizontal, length 2, row 0, cols 0-1
        vehicles.add(new Vehicle('C', new Position(0, 0), 2, Orientation.HORIZONTAL, false));
        // D: horizontal, length 2, row 0, cols 10-11
        vehicles.add(new Vehicle('D', new Position(0, 10), 2, Orientation.HORIZONTAL, false));
        // 1: vertical, length 2, rows 0-1, col 5
        vehicles.add(new Vehicle('1', new Position(0, 5), 2, Orientation.VERTICAL, false));
        // 2: vertical, length 2, rows 1-2, col 3
        vehicles.add(new Vehicle('2', new Position(1, 3), 2, Orientation.VERTICAL, false));
        // 3: horizontal, length 2, row 2, cols 7-8
        vehicles.add(new Vehicle('3', new Position(2, 7), 2, Orientation.HORIZONTAL, false));
        // E: horizontal, length 2, row 1, cols 8-9
        vehicles.add(new Vehicle('E', new Position(1, 8), 2, Orientation.HORIZONTAL, false));
        // 4: vertical, length 2, rows 3-4, col 9
        vehicles.add(new Vehicle('4', new Position(3, 9), 2, Orientation.VERTICAL, false));
        // 5: horizontal, length 2, row 4, cols 1-2
        vehicles.add(new Vehicle('5', new Position(4, 1), 2, Orientation.HORIZONTAL, false));
        // 6: horizontal, length 2, row 4, cols 5-6
        vehicles.add(new Vehicle('6', new Position(4, 5), 2, Orientation.HORIZONTAL, false));
        // 7: horizontal, length 2, row 5, cols 7-8
        vehicles.add(new Vehicle('7', new Position(5, 7), 2, Orientation.HORIZONTAL, false));
        // F: horizontal, length 2, row 5, cols 2-3
        vehicles.add(new Vehicle('F', new Position(5, 2), 2, Orientation.HORIZONTAL, false));

        return new Board(vehicles);
    }
}
