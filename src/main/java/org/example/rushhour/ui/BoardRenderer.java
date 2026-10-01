package org.example.rushhour.ui;

import org.example.rushhour.model.Board;
import org.example.rushhour.model.Orientation;
import org.example.rushhour.model.Vehicle;

import java.io.PrintStream;
import java.util.Optional;

/**
 * Renders an N&times;M {@link Board} to character streams or returns it as a formatted String.
 *
 * <p><strong>Display Features:</strong></p>
 * <ul>
 *   <li>Column headers with letters (<code>a, b, c, ...</code>)</li>
 *   <li>Row headers with 1-based numbers (<code>1, 2, 3, ...</code>)</li>
 *   <li>Exit indicators:
 *     <ul>
 *       <li><code>[EXIT B] ←</code> on the left margin of Hero Car B's row</li>
 *       <li><code>→ [EXIT A]</code> on the right margin of Hero Car A's row</li>
 *     </ul>
 *   </li>
 *   <li>Vehicle legend displaying each vehicle's ID, type, orientation, length, and coordinate</li>
 * </ul>
 */
public class BoardRenderer {

    /**
     * Constructs a new {@code BoardRenderer}.
     */
    public BoardRenderer() {
    }

    /**
     * Renders the given board to the specified {@link PrintStream}.
     *
     * @param board the {@link Board} to render
     * @param out   the destination {@link PrintStream} (e.g. System.out)
     * @throws NullPointerException if board or out is null
     */
    public void render(Board board, PrintStream out) {
        if (board == null || out == null) {
            throw new NullPointerException("Board and PrintStream must not be null");
        }
        out.println(renderToString(board));
    }

    /**
     * Converts the current state of the board into a formatted multi-line string.
     *
     * @param board the board to render
     * @return multi-line string representation including borders, headers, and exit labels
     */
    public String renderToString(Board board) {
        StringBuilder sb = new StringBuilder();

        int rows = board.getRows();
        int cols = board.getCols();

        // Identify rows for Hero Car A and Hero Car B
        int exitRowA = -1;
        int exitRowB = -1;
        Optional<Vehicle> carAOpt = board.getVehicleById('A');
        if (carAOpt.isPresent() && carAOpt.get().isTargetCar()) {
            exitRowA = carAOpt.get().getHeadPosition().row();
        }
        Optional<Vehicle> carBOpt = board.getVehicleById('B');
        if (carBOpt.isPresent() && carBOpt.get().isTargetCar()) {
            exitRowB = carBOpt.get().getHeadPosition().row();
        }

        // Header: column letters
        sb.append("             "); // offset for left margin / exit B label
        for (int c = 0; c < cols; c++) {
            sb.append(" ").append(CoordinateParser.columnToLetter(c)).append(" ");
        }
        sb.append("\n");

        // Top border
        sb.append("            +");
        for (int c = 0; c < cols; c++) {
            sb.append("---");
        }
        sb.append("+\n");

        // Grid rows
        for (int r = 0; r < rows; r++) {
            // Left margin with optional Exit B marker
            if (r == exitRowB) {
                sb.append("[EXIT B] ← ");
            } else {
                sb.append("           ");
            }

            // Row number (1-based)
            int userRow = CoordinateParser.internalRowToUser(r);
            sb.append(String.format("%2d |", userRow));

            // Cells
            for (int c = 0; c < cols; c++) {
                char occupant = board.getCell(r, c);
                if (occupant == '\0') {
                    sb.append(" . ");
                } else {
                    sb.append(" ").append(occupant).append(" ");
                }
            }
            sb.append("|");

            // Right margin with optional Exit A marker
            if (r == exitRowA) {
                sb.append(" → [EXIT A]");
            }
            sb.append("\n");
        }

        // Bottom border
        sb.append("            +");
        for (int c = 0; c < cols; c++) {
            sb.append("---");
        }
        sb.append("+\n");

        // Legend of vehicles
        sb.append(renderLegend(board));

        return sb.toString();
    }

    /**
     * Renders a vehicle legend listing each vehicle on the board, its orientation, length,
     * head position in user notation, and whether it is a hero car.
     *
     * @param board the board whose vehicles will be listed
     * @return formatted legend string
     */
    public String renderLegend(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("Vehicles on board:\n");

        for (Vehicle v : board.getVehicles()) {
            String role;
            if (v.getId() == 'A') {
                role = "Hero Car (Human - Exits Right)";
            } else if (v.getId() == 'B') {
                role = "Hero Car (Machine - Exits Left)";
            } else {
                role = "Neutral Obstacle";
            }

            String posStr = CoordinateParser.formatCoordinate(v.getHeadPosition());
            String orientStr = v.getOrientation() == Orientation.HORIZONTAL ? "Horiz" : "Vert ";

            sb.append(String.format("  [%c] %-16s | %s | Len %d | Head: %-3s\n",
                    v.getId(), role, orientStr, v.getLength(), posStr));
        }
        return sb.toString();
    }
}
