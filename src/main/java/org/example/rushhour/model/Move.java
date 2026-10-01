package org.example.rushhour.model;

import java.util.Objects;

/**
 * Immutable value object representing a single player action: sliding one vehicle
 * by a signed integer number of steps along its fixed orientation axis.
 *
 * <h3>Delta sign convention</h3>
 * <ul>
 *   <li>Positive delta on a {@link Orientation#HORIZONTAL} vehicle → slide <em>right</em>.</li>
 *   <li>Negative delta on a {@link Orientation#HORIZONTAL} vehicle → slide <em>left</em>.</li>
 *   <li>Positive delta on a {@link Orientation#VERTICAL} vehicle   → slide <em>down</em>.</li>
 *   <li>Negative delta on a {@link Orientation#VERTICAL} vehicle   → slide <em>up</em>.</li>
 * </ul>
 *
 * <p>A {@code Move} carries no mutable state and can safely be stored in collections
 * or passed across threads.
 *
 * @param vehicle the vehicle to move (must not be {@code null})
 * @param delta   signed step count (must not be zero)
 */
public record Move(Vehicle vehicle, int delta) {

    /**
     * Compact constructor that validates inputs.
     *
     * @throws NullPointerException     if {@code vehicle} is {@code null}
     * @throws IllegalArgumentException if {@code delta} is zero
     */
    public Move {
        Objects.requireNonNull(vehicle, "vehicle must not be null");
        if (delta == 0) throw new IllegalArgumentException("Move delta must not be zero");
    }

    /**
     * Returns the absolute number of steps this move slides the vehicle.
     *
     * @return {@code Math.abs(delta)}
     */
    public int steps() {
        return Math.abs(delta);
    }

    /**
     * Returns a human-readable direction label for this move.
     *
     * @return {@code "right"}, {@code "left"}, {@code "down"}, or {@code "up"}
     */
    public String directionLabel() {
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return delta > 0 ? "right" : "left";
        } else {
            return delta > 0 ? "down" : "up";
        }
    }

    /**
     * Returns a human-readable description such as {@code "Move A right 2"}.
     *
     * @return descriptive string
     */
    @Override
    public String toString() {
        return "Move " + vehicle.getId() + " " + directionLabel() + " " + steps();
    }
}
