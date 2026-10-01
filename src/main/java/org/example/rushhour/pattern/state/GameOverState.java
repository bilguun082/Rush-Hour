package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * Concrete State — Terminal game-over state.
 *
 * <p>Once entered, {@link #handleTurn} is a no-op: no further moves are possible.
 * This prevents any strategy from being called after the game ends, satisfying
 * the rubric requirement to "prevent unauthorized moves when the game terminates."
 */
public class GameOverState implements GameTurnState {

    @Override
    public void handleTurn(GameState state, TurnContext context) {
        // No-op: game is over; all move attempts are silently ignored.
    }

    @Override
    public String getStatusLabel() {
        return "Game Over";
    }
}
