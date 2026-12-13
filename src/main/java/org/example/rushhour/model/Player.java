package org.example.rushhour.model;

/**
 * Represents a participant in the Rush Hour game - either a human or the AI machine.
 */
public class Player {

    /**
 * Distinguishes human players from machine (AI) players.
 */
    public enum Type {
        /**
 * A human participant interacting via the console.
 */
        HUMAN,
        /**
 * An automated opponent that randomly selects legal moves.
 */
        AI
    }

    /**
 * Display name shown in the console and stored in the database.
 */
    private final String name;

    /**
 * Whether this player is controlled by a human or by the AI engine.
 */
    private final Type type;

    /**
 * The single-character id of the hero car this player controls ('A' for human, 'B' for AI by convention).
 */
    private final char vehicleId;
    // Constructor
    /**
 * Creates a player with a name, type, and assigned hero-car id.
 * @param name      display name (must not be null or blank)
 * @param type      Type.HUMAN or Type.AI
 * @param vehicleId the hero car this player controls
 */
    public Player(String name, Type type, char vehicleId) {
        this.name      = name;
        this.type      = type;
        this.vehicleId = vehicleId;
    }
    // Accessors
    /**
 * Returns the player's display name.
 * @return display name string
 */
    public String getName()      { return name; }

    /**
 * Returns whether this player is human or AI.
 * @return Type.HUMAN or Type.AI
 */
    public Type   getType()      { return type; }

    /**
 * Returns the single-character id of the hero car this player controls.
 * @return vehicle id character
 */
    public char   getVehicleId() { return vehicleId; }

    /**
 * Convenience method: returns true if this player is human.
 * @return true for human players
 */
    public boolean isHuman() { return type == Type.HUMAN; }

    /**
 * Convenience method: returns true if this player is the AI machine.
 * @return true for AI players
 */
    public boolean isAI()    { return type == Type.AI; }

    /**
 * Returns a descriptive string of the form "Player 1 (HUMAN, car=A)".
 * @return human-readable player description
 */
    @Override
    public String toString() {
        return name + " (" + type + ", car=" + vehicleId + ")";
    }
}
