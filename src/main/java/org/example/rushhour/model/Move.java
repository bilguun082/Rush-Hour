package org.example.rushhour.model;

import java.util.Objects;

// Immutable value object representing a single player action: sliding one vehicle by a signed integer number of steps along its fixed orientation axis.
public record Move(Vehicle vehicle, int delta) {

    // Compact constructor that validates inputs.
    public Move {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (delta == 0) throw new IllegalArgumentException("Move delta must not be zero");
    }

    // Returns the absolute number of steps this move slides the vehicle.
    public int steps() {
        return Math.abs(delta);
    }

    // Returns a human-readable direction label for this move.
    public String directionLabel() {
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return delta > 0 ? "right" : "left";
        } else {
            return delta > 0 ? "down" : "up";
        }
    }

    // Returns a human-readable description such as "Move A right 2".
    @Override
    public String toString() {
        return "Move " + vehicle.getId() + " " + directionLabel() + " " + steps();
    }
}
