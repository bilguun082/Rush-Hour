package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * State Pattern — Defines the contract for each phase of the game turn cycle.
 *
 * <p>Concrete states:
 * <ul>
 *   <li>{@link HumanTurnState}   – Human player's turn; routes to HumanInputStrategy</li>
 *   <li>{@link MachineTurnState} – AI player's turn; routes to RandomAiStrategy</li>
 *   <li>{@link GameOverState}    – Terminal state; blocks all further moves</li>
 * </ul>
 *
 * <p>The controller holds a reference to the current {@code GameTurnState} and
 * delegates all turn-related behaviour through it, eliminating cascading if/else
 * blocks and making new turn types easy to add.
 */
public interface GameTurnState {

    /**
     * Handles one full turn: selects a move (possibly blocking for human input),
     * validates it, applies it to the board, and checks win conditions.
     *
     * @param state    the mutable game state
     * @param context  the controller that owns this state (for state transitions)
     */
    void handleTurn(GameState state, TurnContext context);

    /**
     * Returns a human-readable label for this state (used in the UI status bar).
     */
    String getStatusLabel();
}
