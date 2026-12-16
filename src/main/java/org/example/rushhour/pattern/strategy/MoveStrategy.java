package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

// Strategy Pattern - Defines the interface for selecting the next move in the Rush Hour game.
public interface MoveStrategy {

    // Selects and returns the next move for the current player.
    Move selectMove(GameState state);
}
