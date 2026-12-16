package org.example.rushhour.model;

import java.util.*;

// The central domain object: an N×M Rush Hour board shared by both players.
public class Board {

    public static final int DEFAULT_ROWS = 6;
    public static final int DEFAULT_COLS = 12;
    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final char[][] grid;
    public Board(List<Vehicle> vehicles) {
        this(vehicles, DEFAULT_ROWS, DEFAULT_COLS);
    }

    // Creates an N×M board with the given vehicles.
    public Board(List<Vehicle> vehicles, int rows, int cols) {
        if (rows < 1) throw new IllegalArgumentException("rows must be >= 1");
        if (cols < 1) throw new IllegalArgumentException("cols must be >= 1");
        this.rows     = rows;
        this.cols     = cols;
        this.vehicles = new ArrayList<>(Objects.requireNonNull(vehicles, "vehicles must not be null"));
        this.grid     = new char[rows][cols];
        rebuildGrid();
    }

    // Private deep-copy constructor used by.
    private Board(Board other) {
        this.rows     = other.rows;
        this.cols     = other.cols;
        this.vehicles = new ArrayList<>();
        for (Vehicle v : other.vehicles) this.vehicles.add(v.copy());
        this.grid = new char[rows][cols];
        rebuildGrid();
    }
    // Grid management
    // Rebuilds the occupancy grid from the current list of vehicles.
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

    public boolean canMove(Vehicle vehicle, int delta) {
        if (delta == 0) return false;
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return canMoveHorizontal(vehicle, delta);
        } else {
            return canMoveVertical(vehicle, delta);
        }
    }

    // Validates a horizontal slide of delta columns.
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

    // Validates a vertical slide of delta rows.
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

    // Determines whether cell (r, c) is passable for vehicle v.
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
    // Applies the given move to the board: slides the referenced vehicle by the specified delta and rebuilds the occupancy grid.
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
    public boolean isPlayerAWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'A')
                .anyMatch(v -> v.getHeadPosition().col() >= cols
                            || v.getTailPosition().col() >= cols);
    }

    // Returns true if hero car 'B' has exited through the left edge.
    public boolean isPlayerBWinner() {
        return vehicles.stream()
                .filter(v -> v.getId() == 'B')
                .anyMatch(v -> v.getHeadPosition().col() < 0);
    }

    public Board deepCopy() {
        return new Board(this);
    }

    // Vehicle management
    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        rebuildGrid();
    }

    // Removes the vehicle with the given id from the board and rebuilds the grid.
    public boolean removeVehicle(char id) {
        boolean removed = vehicles.removeIf(v -> v.getId() == id);
        if (removed) rebuildGrid();
        return removed;
    }
    // Accessors
    // Returns an unmodifiable view of all vehicles on this board.
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    // Looks up a vehicle by its single-character id.
    public Optional<Vehicle> getVehicleById(char id) {
        return vehicles.stream().filter(v -> v.getId() == id).findFirst();
    }

    // Returns the occupant id at cell (row, col), or '\0' if empty.
    public char getCell(int row, int col) {
        if (!inBounds(row, col)) return '\0';
        return grid[row][col];
    }

    // Returns a defensive copy of the occupancy grid.
    public char[][] getGrid() {
        char[][] copy = new char[rows][cols];
        for (int r = 0; r < rows; r++) copy[r] = Arrays.copyOf(grid[r], cols);
        return copy;
    }

    // Returns the number of rows on this board (N).
    public int getRows() { return rows; }

    // Returns the number of columns on this board (M).
    public int getCols() { return cols; }


    // Bounds checking
    public boolean inBounds(Position p) { return inBounds(p.row(), p.col()); }

    // Returns true if (row, col) is within the board boundaries.
    public boolean inBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    // Validation
    // Validates that this board configuration is playable.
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
    // Returns an ASCII-art representation of the board for debugging.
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
