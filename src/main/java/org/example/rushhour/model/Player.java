package org.example.rushhour.model;

/**
 * Represents a player (human or AI) in the Rush Hour game.
 * Each player controls a single target/hero car that must reach the exit.
 */
public class Player {

    public enum Type { HUMAN, AI }

    private final String name;
    private final Type type;
    /** The vehicle ID this player controls (e.g. 'A' or 'B'). */
    private final char vehicleId;

    public Player(String name, Type type, char vehicleId) {
        this.name = name;
        this.type = type;
        this.vehicleId = vehicleId;
    }

    public String getName()     { return name; }
    public Type   getType()     { return type; }
    public char   getVehicleId(){ return vehicleId; }

    public boolean isHuman() { return type == Type.HUMAN; }
    public boolean isAI()    { return type == Type.AI; }

    @Override
    public String toString() { return name + " (" + type + ", car=" + vehicleId + ")"; }
}
