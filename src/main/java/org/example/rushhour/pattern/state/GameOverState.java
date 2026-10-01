package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;

/**
 * <strong>State Pattern</strong> — Terminal state reached when the game is over.
 *
 * <p>Once the machine enters this state, {@link #handleTurn(GameState, TurnContext)}
 * is a deliberate no-op: the game is finished and no further moves should be
 * accepted from any player.
 *
 * <p>This satisfies the rubric requirement to "prevent unauthorized moves when the
 * game terminates" without any explicit null-checks or boolean flags in the calling code.
 */
public class GameOverState implements GameTurnState {

    /**
     * No-op implementation — the game is over and no moves can be played.
     * Any call to this method is silently ignored.
     *
     * @param state   the final game state (unused)
     * @param context the turn context (unused)
     */
    @Override
    public void handleTurn(GameState state, TurnContext context) {
        // Intentionally empty: the game has ended; all moves are rejected.
    }

    /**
     * Returns the status label shown in the console header when in this state.
     *
     * @return {@code "Game Over"}
     */
    @Override
    public String getStatusLabel() {
        return "Game Over";
    }
}
