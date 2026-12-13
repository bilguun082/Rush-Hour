package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * State Pattern - Defines the contract for each phase of the game turn cycle.
 */
public interface GameTurnState {

    /**
 * Handles one complete turn: selects a move, validates it, applies it to the board, and checks win conditions.
 * @param state   the mutable game state
 * @param context the owning game session used for state transitions and display
 */
    void handleTurn(GameState state, TurnContext context);

    /**
 * Returns a short, human-readable status label for this state.
 * @return status label string
 */
    String getStatusLabel();
}
