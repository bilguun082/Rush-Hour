package org.example.rushhour.model;

/**
 * Immutable value object representing a grid coordinate in the Rush Hour board.
 * @param row zero-indexed row (0 = top)
 * @param col zero-indexed column (0 = left)
 */
public record Position(int row, int col) {

    /**
 * Returns a new Position offset from this one by (dr, dc).
 * @param dr row delta (positive = down)
 * @param dc column delta (positive = right)
 * @return the translated position
 */
    public Position translate(int dr, int dc) {
        return new Position(row + dr, col + dc);
    }

    /**
 * Returns a compact string representation, e.
 * @return string form (row,col)
 */
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
