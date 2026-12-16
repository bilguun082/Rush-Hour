package org.example.rushhour.model;

// Represents a participant in the Rush Hour game - either a human or the AI machine.
public class Player {

    // Distinguishes human players from machine (AI) players.
    public enum Type {
        HUMAN,
        AI
    }

    private final String name;
    private final Type type;
    private final char vehicleId;
    // Constructor
    // Creates a player with a name, type, and assigned hero-car id.
    public Player(String name, Type type, char vehicleId) {
        this.name      = name;
        this.type      = type;
        this.vehicleId = vehicleId;
    }
    // Accessors
    public String getName()      { return name; }

    public Type   getType()      { return type; }

    public char   getVehicleId() { return vehicleId; }

    public boolean isHuman() { return type == Type.HUMAN; }

    public boolean isAI()    { return type == Type.AI; }

    // Returns a descriptive string of the form "Player 1 (HUMAN, car=A)".
    @Override
    public String toString() {
        return name + " (" + type + ", car=" + vehicleId + ")";
    }
}
