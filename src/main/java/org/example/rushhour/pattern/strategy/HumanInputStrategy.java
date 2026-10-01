package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Strategy implementation for a human player interacting via the JavaFX UI.
 *
 * <p>The UI controller calls {@link #submitMove(Move)} when the player confirms
 * a move. This class bridges the JavaFX event thread and the game-loop thread
 * using a {@link BlockingQueue} with capacity 1.
 */
public class HumanInputStrategy implements MoveStrategy {

    private final BlockingQueue<Move> moveQueue = new ArrayBlockingQueue<>(1);

    /**
     * Called by the JavaFX UI when the human player has selected and confirmed a move.
     * Thread-safe; can be called from the FX application thread.
     */
    public void submitMove(Move move) {
        moveQueue.clear();          // discard any stale queued move
        moveQueue.offer(move);
    }

    /**
     * Blocks the calling thread until the human submits a move via the UI.
     */
    @Override
    public Move selectMove(GameState state) {
        try {
            return moveQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
