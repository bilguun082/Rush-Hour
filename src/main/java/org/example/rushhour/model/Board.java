package org.example.rushhour.model;

import java.util.*;

/**
 * The central domain object: a 6×12 Rush Hour board shared by both players.
 *
 * <h3>Layout</h3>
 * <pre>
 *        col 0          col 11
 * row 0  [ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ]
 * row 1  [ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ]
 * row 2  [B←exit  ][  ...  ][  hero A→ ][ ]exit→
 * row 3  [ ]...
 * row 4  [ ]...
 * row 5  [ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ]
 * </pre>
 * <ul>
 *   <li>Car A (Player 1 hero) is HORIZONTAL on row 2 and exits at col 12 (right).</li>
 *   <li>Car B (AI hero) is HORIZONTAL on row 2 and exits at col -1 (left).</li>
 * </ul>
 *
 * <h3>Collision detection</h3>
 * The board maintains a 2-D {@code char[][]} occupancy grid rebuilt after every move.
 * Ray-cast checking iterates every intermediate cell between current position and
 * target destination, guaranteeing O(N) detection with no gaps.
 */
public class Board {

    // ---------- dimensions ----------
    public static final int ROWS = 6;
    public static final int COLS = 12;

    // ---------- exit columns ----------
    /** Car A exits when its RIGHT edge passes column COLS (i.e. head at COLS-1 already out). */
    public static final int EXIT_COL_RIGHT = COLS;  // phantom column to the right
    /** Car B exits when its LEFT edge passes column -1 (i.e. head would be at -1). */
    public static final int EXIT_COL_LEFT  = -1;
    /** Both hero cars occupy exit row 2 by convention. */
    public static final int EXIT_ROW       = 2;

    // ---------- state ----------
    private final List<Vehicle> vehicles;
    /** Fast O(1) occupancy lookup: grid[row][col] = vehicleId or '\0'. */
    private final char[][] grid;

    // -------------------------------------------------------------------------
    // Construction
    // -------------------------------------------------------------------------

    public Board(List<Vehicle> vehicles) {
        this.vehicles = new ArrayList<>(vehicles);
        this.grid     = new char[ROWS][COLS];
        rebuildGrid();
    }

    /** Deep-copy constructor for AI state cloning. */
    private Board(Board other) {
        this.vehicles = new ArrayList<>();
        for (Vehicle v : other.vehicles) {
            this.vehicles.add(v.copy());
        }
        this.grid = new char[ROWS][COLS];
        rebuildGrid();
    }

    public Board deepCopy() { return new Board(this); }

    // -------------------------------------------------------------------------
    // Grid management
    // -------------------------------------------------------------------------

    /** Rebuilds the occupancy grid from the current vehicle list. */
    private void rebuildGrid() {
        for (char[] row : grid) Arrays.fill(row, '\0');
        for (Vehicle v : vehicles) {
            for (Position p : v.getOccupiedPositions()) {
                if (inBounds(p)) {
                    grid[p.row()][p.col()] = v.getId();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Move validation  (ray-cast collision check)
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if the given vehicle can legally slide by {@code delta}
     * steps in its orientation direction.
     *
     * <p>Algorithm (ray-cast):
     * <ol>
     *   <li>Determine the leading edge cell after the move.</li>
     *   <li>Walk every intermediate cell from the old leading edge toward the new one.</li>
     *   <li>Each cell must be: (a) in bounds <em>or</em> be the vehicle's own exit cell,
     *       and (b) either empty or occupied by the same vehicle.</li>
     * </ol>
     */
    public boolean canMove(Vehicle vehicle, int delta) {
        if (delta == 0) return false;

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return canMoveHorizontal(vehicle, delta);
        } else {
            return canMoveVertical(vehicle, delta);
        }
    }

    private boolean canMoveHorizontal(Vehicle v, int delta) {
        int row = v.getHeadPosition().row();
        if (delta > 0) {
            // Moving RIGHT: probe cells from tailCol+1 to tailCol+delta
            int tailCol = v.getTailPosition().col();
            for (int c = tailCol + 1; c <= tailCol + delta; c++) {
                if (!isCellFree(v, row, c)) return false;
            }
        } else {
            // Moving LEFT: probe cells from headCol-1 to headCol+delta (delta is negative)
            int headCol = v.getHeadPosition().col();
            for (int c = headCol - 1; c >= headCol + delta; c--) {
                if (!isCellFree(v, row, c)) return false;
            }
        }
        return true;
    }

    private boolean canMoveVertical(Vehicle v, int delta) {
        int col = v.getHeadPosition().col();
        if (delta > 0) {
            // Moving DOWN: probe cells from tailRow+1 to tailRow+delta
            int tailRow = v.getTailPosition().row();
            for (int r = tailRow + 1; r <= tailRow + delta; r++) {
                if (!isCellFree(v, r, col)) return false;
            }
        } else {
            // Moving UP: probe cells from headRow-1 to headRow+delta
            int headRow = v.getHeadPosition().row();
            for (int r = headRow - 1; r >= headRow + delta; r--) {
                if (!isCellFree(v, r, col)) return false;
            }
        }
        return true;
    }

    /**
     * A cell (r, c) is "free" for vehicle {@code v} if:
     * <ul>
     *   <li>It is in bounds AND (empty OR occupied by v itself), OR</li>
     *   <li>It is the phantom exit column for a target car (only that car may leave).</li>
     * </ul>
     */
    private boolean isCellFree(Vehicle v, int r, int c) {
        // Phantom exit cells: only the respective target car can enter them
        if (v.isTargetCar() && r == EXIT_ROW) {
            if (v.getId() == 'A' && c == COLS)   return true;  // car A exiting right
            if (v.getId() == 'B' && c == -1)      return true;  // car B exiting left
        }
        if (!inBounds(r, c)) return false;
        char occupant = grid[r][c];
        return occupant == '\0' || occupant == v.getId();
    }

    // -------------------------------------------------------------------------
    // Move execution
    // -------------------------------------------------------------------------

    /**
     * Applies the move (sliding the vehicle) and rebuilds the occupancy grid.
     * Callers MUST validate with {@link #canMove} first.
     *
     * @throws IllegalArgumentException if the move is invalid
     */
    public void applyMove(Move move) {
        Vehicle v = getVehicleById(move.vehicle().getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + move.vehicle().getId()));
        if (!canMove(v, move.delta())) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        v.move(move.delta());
        rebuildGrid();
    }

    // -------------------------------------------------------------------------
    // Win-condition check
    // -------------------------------------------------------------------------

    /**
     * Returns true if car A has reached (or passed) the right exit.
     * Car A is HORIZONTAL; it wins when its head moves to col >= COLS.
     */
    public boolean isPlayerAWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'A')
                .anyMatch(v -> v.getHeadPosition().col() >= COLS
                            || v.getTailPosition().col() >= COLS);
    }

    /**
     * Returns true if car B has reached (or passed) the left exit.
     * Car B is HORIZONTAL; it wins when its head moves to col <= -1.
     */
    public boolean isPlayerBWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'B')
                .anyMatch(v -> v.getHeadPosition().col() <= -1);
    }

    // -------------------------------------------------------------------------
    // Utility / accessors
    // -------------------------------------------------------------------------

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public Optional<Vehicle> getVehicleById(char id) {
        return vehicles.stream().filter(v -> v.getId() == id).findFirst();
    }

    public char[][] getGrid() {
        // Return a defensive copy so callers cannot corrupt internal state
        char[][] copy = new char[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) copy[r] = Arrays.copyOf(grid[r], COLS);
        return copy;
    }

    public char getCell(int row, int col) {
        if (!inBounds(row, col)) return '\0';
        return grid[row][col];
    }

    public static boolean inBounds(Position p) { return inBounds(p.row(), p.col()); }
    public static boolean inBounds(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ");
        for (int c = 0; c < COLS; c++) sb.append(String.format("%2d", c));
        sb.append("\n");
        for (int r = 0; r < ROWS; r++) {
            sb.append(String.format("%2d", r)).append(" ");
            if (r == EXIT_ROW) sb.append("←");
            else               sb.append(" ");
            for (int c = 0; c < COLS; c++) {
                char cell = grid[r][c];
                sb.append(cell == '\0' ? ". " : cell + " ");
            }
            if (r == EXIT_ROW) sb.append("→");
            sb.append("\n");
        }
        return sb.toString();
    }
}
