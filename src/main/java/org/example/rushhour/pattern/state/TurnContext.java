package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * Callback interface that {@link GameTurnState} implementations use to communicate
 * with the owning game session.
 *
 * <p>Keeping this as a separate interface prevents the state package from importing
 * the concrete {@code GameSession} class, maintaining a clean layer boundary.
 * The concrete game session implements all methods here.
 */
public interface TurnContext {

    /**
     * Transitions the game to the given state.
     * Called by state objects after a turn completes.
     *
     * @param nextState the state to transition to (must not be {@code null})
     */
    void setState(GameTurnState nextState);

    /**
     * Called after a move has been successfully applied to the board.
     * Implementations typically re-render the board and log the move.
     *
     * @param move  the move that was applied
     * @param state the game state after the move
     */
    void onMovePlayed(Move move, GameState state);

    /**
     * Called when the game reaches a terminal (win) state.
     * Implementations typically display a winner message and persist the result.
     *
     * @param state the final game state (winner must be set)
     */
    void onGameOver(GameState state);

    /**
     * Displays the current board state to the user.
     *
     * @param state the game state whose board should be rendered
     */
    void showBoard(GameState state);

    /**
     * Displays an informational message to the user.
     *
     * @param message the text to display
     */
    void showMessage(String message);

    /**
     * Displays an error or warning message to the user.
     *
     * @param message the error text to display
     */
    void showError(String message);

    /**
     * Reads a single command line from the user.
     *
     * @param prompt the prompt string to display before reading
     * @return the trimmed input string, or {@code null} on end-of-stream
     */
    String readCommand(String prompt);
}
