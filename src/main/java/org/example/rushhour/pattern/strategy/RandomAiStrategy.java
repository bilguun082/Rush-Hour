package org.example.rushhour.pattern.strategy;

import org.example.rushhour.ai.RandomAiEngine;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

import java.util.List;

/**
 * <strong>Strategy Pattern</strong> — Move selection strategy for the AI machine player.
 *
 * <p>Implements the specification's requirement: "the machine opponent generates the
 * state space of all possible valid board states reachable in one turn, and selects
 * one state randomly with uniform probability."
 *
 * <p>Delegation:
 * <ol>
 *   <li>{@link RandomAiEngine#generateAllMoves} enumerates all legal 1-turn moves.</li>
 *   <li>{@link RandomAiEngine#pickRandom} samples one with probability 1/K.</li>
 * </ol>
 *
 * <p>A brief configurable pause is inserted so the AI does not appear instantaneous
 * on the console (improves user experience).
 */
public class RandomAiStrategy implements MoveStrategy {

    /** Delay in milliseconds before the AI announces its move. */
    private static final int THINK_DELAY_MS = 500;

    /** The underlying move generator/sampler. */
    private final RandomAiEngine engine = new RandomAiEngine();

    // -------------------------------------------------------------------------
    // MoveStrategy
    // -------------------------------------------------------------------------

    /**
     * Generates all legal moves for the current board state and picks one at random.
     *
     * <p>The method sleeps for {@value #THINK_DELAY_MS} ms before returning to
     * simulate the AI "thinking." This delay does not affect correctness.
     *
     * @param state the current game state
     * @return one randomly selected legal {@link Move}, or {@code null} if the AI
     *         has no legal moves available (completely locked board — extremely rare)
     */
    @Override
    public Move selectMove(GameState state) {
        try {
            Thread.sleep(THINK_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        List<Move> legalMoves = engine.generateAllMoves(state.getBoard(), state.getCurrentPlayer());
        if (legalMoves.isEmpty()) return null;
        return engine.pickRandom(legalMoves);
    }
}
