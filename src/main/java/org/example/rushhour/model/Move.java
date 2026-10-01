package org.example.rushhour.model;

import java.util.Objects;

/**
 * A Move encapsulates a vehicle and the signed integer delta it slides along its axis.
 *
 * <ul>
 *   <li>Positive delta → right (HORIZONTAL) or down (VERTICAL).</li>
 *   <li>Negative delta → left (HORIZONTAL) or up (VERTICAL).</li>
 * </ul>
 *
 * <p>Moves are value objects and carry no mutable state.
 */
public record Move(Vehicle vehicle, int delta) {

    public Move {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (delta == 0) throw new IllegalArgumentException("delta must not be zero");
    }

    /** Human-readable description (e.g. "Move A right 2"). */
    @Override
    public String toString() {
        String dir;
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            dir = (delta > 0) ? "right" : "left";
        } else {
            dir = (delta > 0) ? "down" : "up";
        }
        return "Move " + vehicle.getId() + " " + dir + " " + Math.abs(delta);
    }
}
