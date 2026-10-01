package org.example.rushhour.model;

/**
 * Orientation of a vehicle on the Rush Hour grid.
 *
 * <p>A vehicle's orientation is fixed for the entire game:
 * <ul>
 *   <li>{@link #HORIZONTAL} – the vehicle occupies cells in a single row;
 *       it may only slide left or right (column changes, row is fixed).</li>
 *   <li>{@link #VERTICAL} – the vehicle occupies cells in a single column;
 *       it may only slide up or down (row changes, column is fixed).</li>
 * </ul>
 */
public enum Orientation {

    /**
     * Vehicle spans one row; moves by changing its column position.
     * Positive delta = right; negative delta = left.
     */
    HORIZONTAL,

    /**
     * Vehicle spans one column; moves by changing its row position.
     * Positive delta = down; negative delta = up.
     */
    VERTICAL
}
