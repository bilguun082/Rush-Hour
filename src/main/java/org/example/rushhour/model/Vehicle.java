package org.example.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a vehicle (car or truck) on the Rush Hour grid.
 *
 * <h3>Vehicle identity</h3>
 * <ul>
 *   <li>{@code 'A'} – Human player's hero car; exits the <em>right</em> edge.</li>
 *   <li>{@code 'B'} – Machine player's hero car; exits the <em>left</em> edge.</li>
 *   <li>Any other character – neutral obstacle vehicle.</li>
 * </ul>
 *
 * <h3>Position semantics</h3>
 * The <em>head position</em> is the topmost cell for {@link Orientation#VERTICAL} vehicles
 * and the leftmost cell for {@link Orientation#HORIZONTAL} vehicles.
 * The tail is derived from head + (length − 1) along the orientation axis.
 *
 * <h3>Mutability</h3>
 * Vehicles are mutable: their head position changes when {@link #move(int)} is called.
 * The {@link org.example.rushhour.model.Board} is the aggregate root responsible for
 * validating moves before delegating to this method.
 * Use {@link #copy()} to obtain a deep clone for AI state-space exploration.
 */
public class Vehicle {

    /** Single-character identifier (e.g. {@code 'A'}, {@code 'B'}, {@code '1'}). */
    private final char id;

    /** The top-left cell this vehicle occupies; updated by {@link #move(int)}. */
    private Position headPosition;

    /** Number of grid cells this vehicle occupies (typically 2 or 3). */
    private final int length;

    /** Fixed orientation that never changes during a game. */
    private final Orientation orientation;

    /**
     * Whether this vehicle is a target/hero car.
     * Only hero cars may slide out of the grid through their designated exit.
     */
    private final boolean isTargetCar;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Constructs a vehicle with all required attributes.
     *
     * @param id           single-character identifier
     * @param headPosition starting head position (must not be {@code null})
     * @param length       number of cells occupied (must be &ge; 1)
     * @param orientation  fixed axis of movement (must not be {@code null})
     * @param isTargetCar  {@code true} if this is a hero car that can exit the board
     * @throws IllegalArgumentException if {@code length} &lt; 1
     * @throws NullPointerException     if {@code headPosition} or {@code orientation} is {@code null}
     */
    public Vehicle(char id, Position headPosition, int length,
                   Orientation orientation, boolean isTargetCar) {
        if (length < 1) throw new IllegalArgumentException("Vehicle length must be >= 1, got " + length);
        this.id           = id;
        this.headPosition = Objects.requireNonNull(headPosition, "headPosition must not be null");
        this.length       = length;
        this.orientation  = Objects.requireNonNull(orientation, "orientation must not be null");
        this.isTargetCar  = isTargetCar;
    }

    // -------------------------------------------------------------------------
    // Query methods
    // -------------------------------------------------------------------------

    /**
     * Returns an immutable list of all grid cells this vehicle currently occupies,
     * ordered from head outward.
     *
     * <p>For {@link Orientation#HORIZONTAL} vehicles the list goes left→right
     * (column indices increase). For {@link Orientation#VERTICAL} vehicles the
     * list goes top→bottom (row indices increase).
     *
     * @return read-only list of occupied positions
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

    /**
     * Returns the tail position (the last occupied cell, furthest from the head).
     * For a length-1 vehicle the head and tail are the same cell.
     *
     * @return the tail {@link Position}
     */
    public Position getTailPosition() {
        return (orientation == Orientation.HORIZONTAL)
                ? headPosition.translate(0, length - 1)
                : headPosition.translate(length - 1, 0);
    }

    // -------------------------------------------------------------------------
    // Mutation
    // -------------------------------------------------------------------------

    /**
     * Slides the vehicle by {@code delta} steps along its fixed orientation axis.
     *
     * <ul>
     *   <li>For {@link Orientation#HORIZONTAL}: positive = right, negative = left.</li>
     *   <li>For {@link Orientation#VERTICAL}:   positive = down,  negative = up.</li>
     * </ul>
     *
     * <p><strong>Callers must validate the move with
     * {@link org.example.rushhour.model.Board#canMove(Vehicle, int)} before calling
     * this method.</strong> No bounds or collision checking is performed here.
     *
     * @param delta number of cells to slide (non-zero)
     */
    public void move(int delta) {
        if (orientation == Orientation.HORIZONTAL) {
            headPosition = headPosition.translate(0, delta);
        } else {
            headPosition = headPosition.translate(delta, 0);
        }
    }

    /**
     * Returns a deep copy of this vehicle, retaining the same id, position, length,
     * orientation, and target-car flag.
     *
     * <p>Used by {@link org.example.rushhour.model.Board#deepCopy()} to create
     * independent board snapshots for the AI state-space search.
     *
     * @return a new, independent {@code Vehicle} instance
     */
    public Vehicle copy() {
        return new Vehicle(id, headPosition, length, orientation, isTargetCar);
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /**
     * Returns the vehicle's single-character identifier.
     *
     * @return the id character
     */
    public char getId() { return id; }

    /**
     * Returns the current head position (topmost or leftmost occupied cell).
     *
     * @return current head {@link Position}
     */
    public Position getHeadPosition() { return headPosition; }

    /**
     * Returns the number of grid cells this vehicle occupies.
     *
     * @return vehicle length (&ge; 1)
     */
    public int getLength() { return length; }

    /**
     * Returns the fixed orientation of this vehicle.
     *
     * @return {@link Orientation#HORIZONTAL} or {@link Orientation#VERTICAL}
     */
    public Orientation getOrientation() { return orientation; }

    /**
     * Returns {@code true} if this vehicle is a hero/target car that can exit the grid.
     *
     * @return {@code true} for hero cars A and B
     */
    public boolean isTargetCar() { return isTargetCar; }

    // -------------------------------------------------------------------------
    // Object overrides
    // -------------------------------------------------------------------------

    /**
     * Two vehicles are equal if and only if they have the same {@link #getId() id}.
     *
     * @param o the object to compare
     * @return {@code true} if {@code o} is a {@code Vehicle} with the same id
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle v)) return false;
        return id == v.id;
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() { return Character.hashCode(id); }

    /**
     * Returns a human-readable description of this vehicle.
     *
     * @return string in the form {@code Vehicle{id=A, head=(2,9), len=2, orient=HORIZONTAL, TARGET}}
     */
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
