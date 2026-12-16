package org.example.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// Represents a vehicle (car or truck) on the Rush Hour grid.
public class Vehicle {

    private final char id;
    private Position headPosition;
    private final int length;
    private final Orientation orientation;

    // Whether this vehicle is a target/hero car.
    private final boolean isTargetCar;
    // Constructor
    // Constructs a vehicle with all required attributes.
    public Vehicle(char id, Position headPosition, int length,
                   Orientation orientation, boolean isTargetCar) {
        if (length < 1) throw new IllegalArgumentException("Vehicle length must be >= 1, got " + length);
        this.id           = id;
        this.headPosition = Objects.requireNonNull(headPosition, "headPosition must not be null");
        this.length       = length;
        this.orientation  = Objects.requireNonNull(orientation, "orientation must not be null");
        this.isTargetCar  = isTargetCar;
    }

    // Query methods
    // Returns an immutable list of all grid cells this vehicle currently occupies, ordered from head outward.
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

    // Returns the tail position (the last occupied cell, furthest from the head).
    public Position getTailPosition() {
        return (orientation == Orientation.HORIZONTAL)
                ? headPosition.translate(0, length - 1)
                : headPosition.translate(length - 1, 0);
    }
    // Mutation
    // Slides the vehicle by delta steps along its fixed orientation axis.
    public void move(int delta) {
        if (orientation == Orientation.HORIZONTAL) {
            headPosition = headPosition.translate(0, delta);
        } else {
            headPosition = headPosition.translate(delta, 0);
        }
    }

    // Returns a deep copy of this vehicle, retaining the same id, position, length, orientation, and target-car flag.
    public Vehicle copy() {
        return new Vehicle(id, headPosition, length, orientation, isTargetCar);
    }
    // Getters
    // Returns the vehicle's single-character identifier.
    public char getId() { return id; }

    // Returns the current head position (topmost or leftmost occupied cell).
    public Position getHeadPosition() { return headPosition; }

    // Returns the number of grid cells this vehicle occupies.
    public int getLength() { return length; }

    // Returns the fixed orientation of this vehicle.
    public Orientation getOrientation() { return orientation; }

    // Returns true if this vehicle is a hero/target car that can exit the grid.
    public boolean isTargetCar() { return isTargetCar; }

    // Object overrides
    // Two vehicles are equal if and only if they have the same.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle v)) return false;
        return id == v.id;
    }

    // Returns the status label.
    @Override
    public int hashCode() { return Character.hashCode(id); }

    // Returns a human-readable description of this vehicle.
    @Override
    public String toString() {
        return "Vehicle{id=" + id
                + ", head=" + headPosition
                + ", len=" + length
                + ", orient=" + orientation
                + (isTargetCar ? ", TARGET" : "")
                + "}";
    }
}
