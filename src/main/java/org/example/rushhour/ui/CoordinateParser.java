package org.example.rushhour.ui;

import org.example.rushhour.model.Position;

// Utility class for translating between external user-facing coordinates (e.
public final class CoordinateParser {

    // Private constructor to prevent instantiation of static utility class.
    private CoordinateParser() {
    }

    // Converts a zero-indexed column integer into its letter representation.
    public static char columnToLetter(int col) {
        if (col < 0 || col > 25) {
            throw new IllegalArgumentException("Column index out of standard letter range [0..25]: " + col);
        }
        return (char) ('a' + col);
    }

    // Converts a column letter into a zero-indexed integer.
    public static int letterToColumn(char letter) {
        char lower = Character.toLowerCase(letter);
        if (lower < 'a' || lower > 'z') {
            throw new IllegalArgumentException("Invalid column letter: " + letter);
        }
        return lower - 'a';
    }

    // Converts a 1-based user row number to an internal 0-indexed row index.
    public static int userRowToInternal(int userRow) {
        if (userRow < 1) {
            throw new IllegalArgumentException("User row number must be >= 1, got: " + userRow);
        }
        return userRow - 1;
    }

    // Converts an internal 0-indexed row index to a 1-based user row number.
    public static int internalRowToUser(int internalRow) {
        if (internalRow < 0) {
            throw new IllegalArgumentException("Internal row must be >= 0, got: " + internalRow);
        }
        return internalRow + 1;
    }

    // Parses a coordinate string in format "<letter><number>" (such as "a1" or "j2") into an internal zero-indexed Position.
    public static Position parseCoordinate(String coord) {
        if (coord == null || coord.trim().isEmpty()) {
            throw new IllegalArgumentException("Coordinate string cannot be null or empty");
        }
        String trimmed = coord.trim();
        char colChar = trimmed.charAt(0);
        int col = letterToColumn(colChar);

        String rowStr = trimmed.substring(1);
        try {
            int userRow = Integer.parseInt(rowStr);
            int row = userRowToInternal(userRow);
            return new Position(row, col);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid row number in coordinate '" + coord + "'", e);
        }
    }

    // Formats an internal 0-indexed Position into a user-friendly coordinate string such as "a1" or "j2".
    public static String formatCoordinate(Position pos) {
        if (pos == null) {
            throw new NullPointerException("Position cannot be null");
        }
        char colLetter = columnToLetter(pos.col());
        int userRow = internalRowToUser(pos.row());
        return "" + colLetter + userRow;
    }
}
