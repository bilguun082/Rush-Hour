package org.example.rushhour.model;

import java.util.*;

/**
 * The central domain object: an N×M Rush Hour board shared by both players.
 */
public class Board {
    // Constants & defaults
    /**
 * Default number of rows for a standard two-player game.
 */
    public static final int DEFAULT_ROWS = 6;

    /**
 * Default number of columns for a standard two-player game.
 */
    public static final int DEFAULT_COLS = 12;
    // Fields
    /**
 * Number of rows on this board.
 */
    private final int rows;

    /**
 * Number of columns on this board.
 */
    private final int cols;

    /**
 * Mutable list of all vehicles currently on the board.
 */
    private final List<Vehicle> vehicles;

    /**
 * Fast occupancy lookup: grid[row][col] holds the vehicle id, or '\0' if the cell is empty.
 */
    private final char[][] grid;
    // Constructors
    /**
 * Creates a default 6×12 board with the given vehicles.
 * @param vehicles initial list of vehicles (must not be null)
 */
    public Board(List<Vehicle> vehicles) {
        this(vehicles, DEFAULT_ROWS, DEFAULT_COLS);
    }

    /**
 * Creates an N×M board with the given vehicles.
 * @param vehicles list of vehicles to place on the board (must not be null)
 * @param rows     number of rows (N, must be &ge; 1)
 * @param cols     number of columns (M, must be &ge; 1)
 * @throws IllegalArgumentException if rows or cols < 1
 */
    public Board(List<Vehicle> vehicles, int rows, int cols) {
        if (rows < 1) throw new IllegalArgumentException("rows must be >= 1");
        if (cols < 1) throw new IllegalArgumentException("cols must be >= 1");
        this.rows     = rows;
        this.cols     = cols;
        this.vehicles = new ArrayList<>(Objects.requireNonNull(vehicles, "vehicles must not be null"));
        this.grid     = new char[rows][cols];
        rebuildGrid();
    }

    /**
 * Private deep-copy constructor used by.
 */
    private Board(Board other) {
        this.rows     = other.rows;
        this.cols     = other.cols;
        this.vehicles = new ArrayList<>();
        for (Vehicle v : other.vehicles) this.vehicles.add(v.copy());
        this.grid = new char[rows][cols];
        rebuildGrid();
    }
    // Grid management
    /**
 * Rebuilds the occupancy grid from the current list of vehicles.
 */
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
    // Move validation — ray-cast collision check
    /**
 * Returns true if the given vehicle can legally slide by delta steps along its orientation axis.
 * @param vehicle the vehicle to move (must belong to this board)
 * @param delta   signed step count (positive = right/down, negative = left/up); passing 0 always returns false
 * @return true if the move is legal
 */
    public boolean canMove(Vehicle vehicle, int delta) {
        if (delta == 0) return false;
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return canMoveHorizontal(vehicle, delta);
        } else {
            return canMoveVertical(vehicle, delta);
        }
    }

    /**
 * Validates a horizontal slide of delta columns.
 * @param v     horizontal vehicle
 * @param delta signed column displacement
 * @return true if the path is clear
 */
    private boolean canMoveHorizontal(Vehicle v, int delta) {
        int row = v.getHeadPosition().row();
        if (delta > 0) {
            // Moving RIGHT: probe from tail+1 to tail+delta
            int tailCol = v.getTailPosition().col();
            for (int c = tailCol + 1; c <= tailCol + delta; c++) {
                if (!isCellFree(v, row, c)) return false;
            }
        } else {
            // Moving LEFT: probe from head-1 down to head+delta (delta is negative)
            int headCol = v.getHeadPosition().col();
            for (int c = headCol - 1; c >= headCol + delta; c--) {
                if (!isCellFree(v, row, c)) return false;
            }
        }
        return true;
    }

    /**
 * Validates a vertical slide of delta rows.
 * @param v     vertical vehicle
 * @param delta signed row displacement
 * @return true if the path is clear
 */
    private boolean canMoveVertical(Vehicle v, int delta) {
        int col = v.getHeadPosition().col();
        if (delta > 0) {
            // Moving DOWN: probe from tail+1 to tail+delta
            int tailRow = v.getTailPosition().row();
            for (int r = tailRow + 1; r <= tailRow + delta; r++) {
                if (!isCellFree(v, r, col)) return false;
            }
        } else {
            // Moving UP: probe from head-1 down to head+delta
            int headRow = v.getHeadPosition().row();
            for (int r = headRow - 1; r >= headRow + delta; r--) {
                if (!isCellFree(v, r, col)) return false;
            }
        }
        return true;
    }

    /**
 * Determines whether cell (r, c) is passable for vehicle v.
 * @param v the vehicle attempting to enter cell (r, c)
 * @param r row index (may be out of bounds for a phantom exit)
 * @param c column index (may be out of bounds for a phantom exit)
 * @return true if the cell is passable for v
 */
    private boolean isCellFree(Vehicle v, int r, int c) {
        // Phantom exit cells — only target cars may enter
        if (v.isTargetCar()) {
            if (v.getId() == 'A' && c == cols) return true;   // hero A exits right at phantom col
            if (v.getId() == 'B' && c == -1)   return true;   // hero B exits left at phantom col
        }
        // Normal bounds check
        if (!inBounds(r, c)) return false;
        char occupant = grid[r][c];
        return occupant == '\0' || occupant == v.getId();
    }
    // Move execution
    /**
 * Applies the given move to the board: slides the referenced vehicle by the specified delta and rebuilds the occupancy grid.
 * @param move the move to apply (vehicle and delta)
 * @throws IllegalArgumentException if the move is illegal
 * @throws NoSuchElementException   if the move's vehicle is not on this board
 */
    public void applyMove(Move move) {
        Vehicle v = getVehicleById(move.vehicle().getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Vehicle not found on board: " + move.vehicle().getId()));
        if (!canMove(v, move.delta())) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        v.move(move.delta());
        rebuildGrid();
    }
    // Win-condition checks
    /**
 * Returns true if hero car 'A' has exited through the right edge.
 * @return true if player A has won
 */
    public boolean isPlayerAWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'A')
                .anyMatch(v -> v.getHeadPosition().col() >= cols
                            || v.getTailPosition().col() >= cols);
    }

    /**
 * Returns true if hero car 'B' has exited through the left edge.
 * @return true if player B (AI) has won
 */
    public boolean isPlayerBWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'B')
                .anyMatch(v -> v.getHeadPosition().col() < 0);
    }
    // Deep copy (for AI state exploration)
    /**
 * Returns a completely independent deep copy of this board.
 * @return a new Board with identical but independent state
 */
    public Board deepCopy() {
        return new Board(this);
    }
    // Vehicle management
    /**
 * Adds a vehicle to the board and rebuilds the occupancy grid.
 * @param vehicle the vehicle to add (must not overlap with existing vehicles)
 */
    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        rebuildGrid();
    }

    /**
 * Removes the vehicle with the given id from the board and rebuilds the grid.
 * @param id the single-character id of the vehicle to remove
 * @return true if a vehicle was found and removed
 */
    public boolean removeVehicle(char id) {
        boolean removed = vehicles.removeIf(v -> v.getId() == id);
        if (removed) rebuildGrid();
        return removed;
    }
    // Accessors
    /**
 * Returns an unmodifiable view of all vehicles on this board.
 * @return read-only list of vehicles
 */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    /**
 * Looks up a vehicle by its single-character id.
 * @param id the vehicle id to search for
 * @return an Optional containing the vehicle, or empty if not found
 */
    public Optional<Vehicle> getVehicleById(char id) {
        return vehicles.stream().filter(v -> v.getId() == id).findFirst();
    }

    /**
 * Returns the occupant id at cell (row, col), or '\0' if empty.
 * @param row zero-indexed row
 * @param col zero-indexed column
 * @return vehicle id character, or '\0'
 */
    public char getCell(int row, int col) {
        if (!inBounds(row, col)) return '\0';
        return grid[row][col];
    }

    /**
 * Returns a defensive copy of the occupancy grid.
 * @return 2-D char array where each entry is a vehicle id or '\0'
 */
    public char[][] getGrid() {
        char[][] copy = new char[rows][cols];
        for (int r = 0; r < rows; r++) copy[r] = Arrays.copyOf(grid[r], cols);
        return copy;
    }

    /**
 * Returns the number of rows on this board (N).
 * @return row count
 */
    public int getRows() { return rows; }

    /**
 * Returns the number of columns on this board (M).
 * @return column count
 */
    public int getCols() { return cols; }
    // Bounds checking
    /**
 * Returns true if the given position is within the board boundaries.
 * @param p the position to test
 * @return true if 0 <= row < rows and 0 <= col < cols
 */
    public boolean inBounds(Position p) { return inBounds(p.row(), p.col()); }

    /**
 * Returns true if (row, col) is within the board boundaries.
 * @param row zero-indexed row
 * @param col zero-indexed column
 * @return true if within bounds
 */
    public boolean inBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }
    // Validation
    /**
 * Validates that this board configuration is playable.
 * @return a list of validation error messages; empty if the board is valid
 */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();

        long countA = vehicles.stream().filter(v -> v.getId() == 'A').count();
        long countB = vehicles.stream().filter(v -> v.getId() == 'B').count();

        if (countA != 1) errors.add("Board must have exactly one hero car 'A', found " + countA);
        if (countB != 1) errors.add("Board must have exactly one hero car 'B', found " + countB);

        vehicles.stream().filter(v -> v.getId() == 'A' && v.getOrientation() != Orientation.HORIZONTAL)
                .findFirst().ifPresent(v -> errors.add("Hero car A must be HORIZONTAL"));
        vehicles.stream().filter(v -> v.getId() == 'B' && v.getOrientation() != Orientation.HORIZONTAL)
                .findFirst().ifPresent(v -> errors.add("Hero car B must be HORIZONTAL"));

        // Check for overlaps by counting grid occupancy before and after rebuild
        Set<String> seen = new HashSet<>();
        for (Vehicle v : vehicles) {
            for (Position p : v.getOccupiedPositions()) {
                String key = p.row() + "," + p.col();
                if (!seen.add(key) && inBounds(p)) {
                    errors.add("Overlap detected at position " + p);
                }
            }
        }
        return errors;
    }
    // String representation
    /**
 * Returns an ASCII-art representation of the board for debugging.
 * @return multi-line string board representation
 */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char cell = grid[r][c];
                sb.append(cell == '\0' ? '.' : cell);
                if (c < cols - 1) sb.append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
