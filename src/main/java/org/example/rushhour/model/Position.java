package org.example.rushhour.model;

/**
 * Immutable value object representing a grid coordinate (zero-indexed).
 * Row 0 is the top row; Col 0 is the leftmost column.
 */
public record Position(int row, int col) {

    /** Returns a new Position offset by (dr, dc). */
    public Position translate(int dr, int dc) {
        return new Position(row + dr, col + dc);
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
