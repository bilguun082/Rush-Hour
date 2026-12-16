package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;

// State Pattern - Terminal state reached when the game is over.
public class GameOverState implements GameTurnState {

    // No-op implementation - the game is over and no moves can be played.
    @Override
    public void handleTurn(GameState state, TurnContext context) {
        // Intentionally empty: the game has ended; all moves are rejected.
    }

    @Override
    public String getStatusLabel() {
        return "Game Over";
    }
}
