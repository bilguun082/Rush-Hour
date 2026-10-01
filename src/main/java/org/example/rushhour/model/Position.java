package org.example.rushhour.model;

/**
 * Immutable value object representing a grid coordinate in the Rush Hour board.
 *
 * <p>Coordinates are <strong>zero-indexed</strong> internally:
 * <ul>
 *   <li>Row 0 is the topmost row.</li>
 *   <li>Column 0 is the leftmost column.</li>
 * </ul>
 *
 * <p>The user-facing notation (e.g., {@code a3}) is converted to/from
 * {@code Position} by {@link org.example.rushhour.ui.CoordinateParser}.
 *
 * @param row zero-indexed row (0 = top)
 * @param col zero-indexed column (0 = left)
 */
public record Position(int row, int col) {

    /**
     * Returns a new {@code Position} offset from this one by {@code (dr, dc)}.
     *
     * @param dr row delta (positive = down)
     * @param dc column delta (positive = right)
     * @return the translated position
     */
    public Position translate(int dr, int dc) {
        return new Position(row + dr, col + dc);
    }

    /**
     * Returns a compact string representation, e.g. {@code (2,5)}.
     *
     * @return string form {@code (row,col)}
     */
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
