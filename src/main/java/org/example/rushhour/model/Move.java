package org.example.rushhour.model;

import java.util.Objects;

/**
 * Immutable value object representing a single player action: sliding one vehicle by a signed integer number of steps along its fixed orientation axis.
 * @param vehicle the vehicle to move (must not be null)
 * @param delta   signed step count (must not be zero)
 */
public record Move(Vehicle vehicle, int delta) {

    /**
 * Compact constructor that validates inputs.
 * @throws NullPointerException     if vehicle is null
 * @throws IllegalArgumentException if delta is zero
 */
    public Move {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (delta == 0) throw new IllegalArgumentException("Move delta must not be zero");
    }

    /**
 * Returns the absolute number of steps this move slides the vehicle.
 * @return Math.abs(delta)
 */
    public int steps() {
        return Math.abs(delta);
    }

    /**
 * Returns a human-readable direction label for this move.
 * @return "right", "left", "down", or "up"
 */
    public String directionLabel() {
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return delta > 0 ? "right" : "left";
        } else {
            return delta > 0 ? "down" : "up";
        }
    }

    /**
 * Returns a human-readable description such as "Move A right 2".
 * @return descriptive string
 */
    @Override
    public String toString() {
        return "Move " + vehicle.getId() + " " + directionLabel() + " " + steps();
    }
}
