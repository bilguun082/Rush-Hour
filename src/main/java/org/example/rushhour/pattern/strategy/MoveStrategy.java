package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * <strong>Strategy Pattern</strong> — Defines the interface for selecting the
 * next move in the Rush Hour game.
 *
 * <p>By depending only on this interface, the game session is completely decoupled
 * from <em>how</em> a move is selected — whether it is typed by a human on the
 * console or computed algorithmically by the AI engine.
 *
 * <h3>Implementations</h3>
 * <ul>
 *   <li>{@link HumanConsoleStrategy} – prompts the human on {@code System.in}.</li>
 *   <li>{@link RandomAiStrategy}     – uniform random selection over all legal moves.</li>
 * </ul>
 */
public interface MoveStrategy {

    /**
     * Selects and returns the next move for the current player.
     *
     * <p>For human strategies this method typically blocks until the player
     * enters valid input. For AI strategies it returns immediately.
     *
     * @param state the current game state (read-only view; do not mutate)
     * @return the chosen {@link Move}, or {@code null} to signal that the player
     *         wishes to quit / no moves are available
     */
    Move selectMove(GameState state);
}
