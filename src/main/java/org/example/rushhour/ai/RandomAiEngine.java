package org.example.rushhour.ai;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AI move generator for the machine opponent.
 *
 * <h3>Algorithm</h3>
 * The machine opponent is designed to be extremely simple: it generates the
 * complete set of all board states reachable in exactly one turn, then selects
 * one at random with uniform probability (1/K where K is the number of legal moves).
 *
 * <h3>Move enumeration</h3>
 * <ol>
 *   <li>Iterate over every vehicle on the board (obstacles, hero cars).</li>
 *   <li>For each vehicle, probe <em>both</em> directions along its fixed axis.</li>
 *   <li>Walk cell-by-cell: as long as each successive step is legal
 *       (see {@link Board#canMove}), add a {@link Move} with that delta to the list.</li>
 *   <li>Stop probing in a direction as soon as the first blocked cell is encountered.</li>
 * </ol>
 *
 * <p>This produces one list entry per legal step distance (not just per vehicle),
 * so a vehicle that can slide 1, 2, or 3 cells contributes 3 moves to the pool.
 *
 * <h3>Thread safety</h3>
 * {@link ThreadLocalRandom} is used for random selection, making this class
 * safe to call concurrently from multiple threads.
 */
public class RandomAiEngine {

    /**
     * Generates the complete set of all legally playable moves on the given board.
     *
     * <p>Every vehicle is considered as a candidate, including the human's hero car
     * and all neutral obstacles — the AI may move any vehicle, not just its own.
     *
     * @param board        the current board state (must not be {@code null})
     * @param activePlayer the player whose turn it is (currently unused; retained
     *                     for future restricted-vehicle variants)
     * @return a mutable list of all legal moves; empty if no moves are available
     */
    public List<Move> generateAllMoves(Board board, Player activePlayer) {
        List<Move> legalMoves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            legalMoves.addAll(probeDirection(board, v, +1));
            legalMoves.addAll(probeDirection(board, v, -1));
        }
        return legalMoves;
    }

    /**
     * Probes a single direction from a vehicle's leading edge, accumulating one
     * {@link Move} per consecutive passable cell.
     *
     * <p>Probing stops immediately when {@link Board#canMove} returns {@code false}
     * for the next step distance.
     *
     * @param board     the board to query
     * @param v         the vehicle being probed
     * @param direction {@code +1} for right/down, {@code -1} for left/up
     * @return list of legal moves in the given direction (may be empty)
     */
    private List<Move> probeDirection(Board board, Vehicle v, int direction) {
        List<Move> moves = new ArrayList<>();
        int delta = direction;
        int maxSteps = Math.max(board.getRows(), board.getCols()) + 2;
        int count = 0;
        while (board.canMove(v, delta) && count < maxSteps) {
            moves.add(new Move(v, delta));
            delta += direction;
            count++;
        }
        return moves;
    }

    /**
     * Selects one move uniformly at random from the given list.
     *
     * <p>Uses {@link ThreadLocalRandom} for lock-free, thread-safe random selection.
     * Each move in the list has exactly a 1/K probability of being chosen,
     * where K is the list size.
     *
     * @param legalMoves the pool of legal moves to choose from (must not be empty)
     * @return one randomly selected move
     * @throws IllegalArgumentException if {@code legalMoves} is empty
     */
    public Move pickRandom(List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("No legal moves to pick from");
        }
        int index = ThreadLocalRandom.current().nextInt(legalMoves.size());
        return legalMoves.get(index);
    }
}
