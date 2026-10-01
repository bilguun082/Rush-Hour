package org.example.rushhour.model;

/**
 * Represents a participant in the Rush Hour game — either a human or the AI machine.
 *
 * <p>Each player controls exactly one hero car identified by {@link #getVehicleId()}.
 * The human player controls hero car {@code 'A'} (exits right) and the machine
 * player controls hero car {@code 'B'} (exits left).
 */
public class Player {

    /**
     * Distinguishes human players from machine (AI) players.
     */
    public enum Type {
        /** A human participant interacting via the console. */
        HUMAN,
        /** An automated opponent that randomly selects legal moves. */
        AI
    }

    /** Display name shown in the console and stored in the database. */
    private final String name;

    /** Whether this player is controlled by a human or by the AI engine. */
    private final Type type;

    /**
     * The single-character id of the hero car this player controls
     * ({@code 'A'} for human, {@code 'B'} for AI by convention).
     */
    private final char vehicleId;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a player with a name, type, and assigned hero-car id.
     *
     * @param name      display name (must not be {@code null} or blank)
     * @param type      {@link Type#HUMAN} or {@link Type#AI}
     * @param vehicleId the hero car this player controls
     */
    public Player(String name, Type type, char vehicleId) {
        this.name      = name;
        this.type      = type;
        this.vehicleId = vehicleId;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    /**
     * Returns the player's display name.
     *
     * @return display name string
     */
    public String getName()      { return name; }

    /**
     * Returns whether this player is human or AI.
     *
     * @return {@link Type#HUMAN} or {@link Type#AI}
     */
    public Type   getType()      { return type; }

    /**
     * Returns the single-character id of the hero car this player controls.
     *
     * @return vehicle id character
     */
    public char   getVehicleId() { return vehicleId; }

    /**
     * Convenience method: returns {@code true} if this player is human.
     *
     * @return {@code true} for human players
     */
    public boolean isHuman() { return type == Type.HUMAN; }

    /**
     * Convenience method: returns {@code true} if this player is the AI machine.
     *
     * @return {@code true} for AI players
     */
    public boolean isAI()    { return type == Type.AI; }

    /**
     * Returns a descriptive string of the form {@code "Player 1 (HUMAN, car=A)"}.
     *
     * @return human-readable player description
     */
    @Override
    public String toString() {
        return name + " (" + type + ", car=" + vehicleId + ")";
    }
}
