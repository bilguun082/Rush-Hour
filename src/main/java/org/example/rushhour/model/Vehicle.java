package org.example.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a vehicle (car or truck) on the Rush Hour grid.
 *
 * <p>Key design choices:
 * <ul>
 *   <li>Vehicles are mutable within a Board; the Board is the aggregate root.</li>
 *   <li>{@link #getOccupiedPositions()} is derived dynamically from headPosition + length.</li>
 *   <li>The head position is the top-most cell for VERTICAL cars, or the left-most for HORIZONTAL.</li>
 * </ul>
 *
 * <p>IDs:
 * <ul>
 *   <li>'A' – Player 1 hero car (exits right edge)</li>
 *   <li>'B' – Player 2 / AI hero car (exits left edge)</li>
 *   <li>'1'..'9','C'..'Z' – obstacle vehicles</li>
 * </ul>
 */
public class Vehicle {

    private final char id;
    private Position headPosition;   // top-left cell the car occupies
    private final int length;
    private final Orientation orientation;
    private final boolean isTargetCar;

    public Vehicle(char id, Position headPosition, int length, Orientation orientation, boolean isTargetCar) {
        if (length < 1) throw new IllegalArgumentException("Vehicle length must be >= 1");
        Objects.requireNonNull(headPosition, "headPosition must not be null");
        Objects.requireNonNull(orientation,  "orientation must not be null");
        this.id           = id;
        this.headPosition = headPosition;
        this.length       = length;
        this.orientation  = orientation;
        this.isTargetCar  = isTargetCar;
    }

    // -------------------------------------------------------------------------
    // Query methods
    // -------------------------------------------------------------------------

    /**
     * Returns all cells this vehicle occupies, in order from head outward.
     * For HORIZONTAL cars: columns increase. For VERTICAL cars: rows increase.
     */
    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(headPosition.translate(0, i));
            } else {
                positions.add(headPosition.translate(i, 0));
            }
        }
        return Collections.unmodifiableList(positions);
    }

    /** Returns the tail position (last occupied cell). */
    public Position getTailPosition() {
        return (orientation == Orientation.HORIZONTAL)
                ? headPosition.translate(0, length - 1)
                : headPosition.translate(length - 1, 0);
    }

    // -------------------------------------------------------------------------
    // Movement
    // -------------------------------------------------------------------------

    /**
     * Moves the vehicle by {@code delta} steps along its orientation axis.
     * Positive delta = right (HORIZONTAL) or down (VERTICAL).
     * Negative delta = left (HORIZONTAL) or up (VERTICAL).
     *
     * <p>This method does NOT validate bounds or collision — that is the Board's responsibility.
     */
    public void move(int delta) {
        if (orientation == Orientation.HORIZONTAL) {
            headPosition = headPosition.translate(0, delta);
        } else {
            headPosition = headPosition.translate(delta, 0);
        }
    }

    /**
     * Returns a deep copy of this vehicle (used when creating immutable board snapshots for AI).
     */
    public Vehicle copy() {
        return new Vehicle(id, headPosition, length, orientation, isTargetCar);
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public char        getId()           { return id; }
    public Position    getHeadPosition() { return headPosition; }
    public int         getLength()       { return length; }
    public Orientation getOrientation()  { return orientation; }
    public boolean     isTargetCar()     { return isTargetCar; }

    // -------------------------------------------------------------------------
    // Object overrides
    // -------------------------------------------------------------------------
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle v)) return false;
        return id == v.id;
    }

    @Override public int hashCode() { return Character.hashCode(id); }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", head=" + headPosition
                + ", len=" + length + ", orient=" + orientation
                + (isTargetCar ? ", TARGET" : "") + "}";
    }
}
