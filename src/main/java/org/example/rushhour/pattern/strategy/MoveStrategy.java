package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * Strategy Pattern - Defines the interface for selecting the next move in the Rush Hour game.
 */
public interface MoveStrategy {

    /**
 * Selects and returns the next move for the current player.
 * @param state the current game state (read-only view; do not mutate)
 * @return the chosen Move, or null to signal that the player wishes to quit / no moves are available
 */
    Move selectMove(GameState state);
}
