package org.example.rushhour.model;

// Immutable value object representing a grid coordinate in the Rush Hour board.
public record Position(int row, int col) {

    // Returns a new Position offset from this one by (dr, dc).
    public Position translate(int dr, int dc) {
        return new Position(row + dr, col + dc);
    }

    // Returns a compact string representation, e.
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
