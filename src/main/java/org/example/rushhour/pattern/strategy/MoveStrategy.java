package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * Strategy Pattern — Move-generation strategy.
 *
 * <p>Encapsulates how a player selects the next {@link Move} to play.
 * Concrete implementations:
 * <ul>
 *   <li>{@link HumanInputStrategy}  – reads from JavaFX UI events</li>
 *   <li>{@link RandomAiStrategy}    – uniform random selection over legal moves</li>
 * </ul>
 *
 * <p>By depending only on this interface the {@code GameController} is completely
 * decoupled from whether the current player is human or AI.
 */
public interface MoveStrategy {

    /**
     * Selects and returns the next move for the current player.
     * May block (for human input) or return immediately (for AI).
     *
     * @param state the current (immutable-view) game state
     * @return the chosen Move, or {@code null} if no move is available
     */
    Move selectMove(GameState state);
}
