package org.example.rushhour.pattern.strategy;

import org.example.rushhour.ai.RandomAiEngine;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.model.Player;

import java.util.List;

/**
 * Strategy implementation for the AI player.
 *
 * <p>Delegates move generation to {@link RandomAiEngine}, which enumerates
 * all legal 1-turn moves and samples one uniformly at random (1/K probability).
 *
 * <p>A short artificial delay improves UX so the AI doesn't appear instantaneous.
 */
public class RandomAiStrategy implements MoveStrategy {

    private final RandomAiEngine engine = new RandomAiEngine();
    /** Delay in ms so the human can see the AI "thinking". */
    private static final int AI_DELAY_MS = 600;

    @Override
    public Move selectMove(GameState state) {
        try { Thread.sleep(AI_DELAY_MS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        Player ai = state.getCurrentPlayer();
        List<Move> legalMoves = engine.generateAllMoves(state.getBoard(), ai);
        if (legalMoves.isEmpty()) return null;
        return engine.pickRandom(legalMoves);
    }
}
