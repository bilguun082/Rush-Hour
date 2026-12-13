package org.example.rushhour.model;

/**
 * Orientation of a vehicle on the Rush Hour grid.
 */
public enum Orientation {

    /**
 * Vehicle spans one row; moves by changing its column position.
 */
    HORIZONTAL,

    /**
 * Vehicle spans one column; moves by changing its row position.
 */
    VERTICAL
}
