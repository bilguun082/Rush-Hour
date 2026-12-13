package org.example.rushhour.pattern.strategy;

import org.example.rushhour.ai.RandomAiEngine;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

import java.util.List;

/**
 * Strategy Pattern - Move selection strategy for the AI machine player.
 */
public class RandomAiStrategy implements MoveStrategy {

    /**
 * Delay in milliseconds before the AI announces its move.
 */
    private static final int THINK_DELAY_MS = 500;

    /**
 * The underlying move generator/sampler.
 */
    private final RandomAiEngine engine = new RandomAiEngine();
    // MoveStrategy
    /**
 * Generates all legal moves for the current board state and picks one at random.
 * @param state the current game state
 * @return one randomly selected legal Move, or null if the AI has no legal moves available (completely locked board - extremely rare)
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
