package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * <strong>State Pattern</strong> — Defines the contract for each phase of the
 * game turn cycle.
 *
 * <p>The game has three phases:
 * <ol>
 *   <li>{@link HumanTurnState}   – Human player's turn; prompts the console
 *       and loops until valid input is received.</li>
 *   <li>{@link MachineTurnState} – AI player's turn; delegates to
 *       {@link org.example.rushhour.pattern.strategy.RandomAiStrategy}.</li>
 *   <li>{@link GameOverState}    – Terminal state; silently rejects all further moves.</li>
 * </ol>
 *
 * <p>The game session holds a reference to the current {@code GameTurnState} and
 * delegates all turn logic through it, replacing a cascade of if/else blocks with
 * polymorphic dispatch.
 */
public interface GameTurnState {

    /**
     * Handles one complete turn: selects a move, validates it, applies it to the
     * board, and checks win conditions.
     *
     * <p>After a successful turn the implementation is responsible for:
     * <ul>
     *   <li>Calling {@link TurnContext#onMovePlayed} if a move was applied.</li>
     *   <li>Calling {@link TurnContext#onGameOver} if a win condition is met.</li>
     *   <li>Calling {@link TurnContext#setState} to transition to the next state.</li>
     * </ul>
     *
     * @param state   the mutable game state
     * @param context the owning game session used for state transitions and display
     */
    void handleTurn(GameState state, TurnContext context);

    /**
     * Returns a short, human-readable status label for this state.
     * Displayed in the console header on each turn.
     *
     * @return status label string
     */
    String getStatusLabel();
}
