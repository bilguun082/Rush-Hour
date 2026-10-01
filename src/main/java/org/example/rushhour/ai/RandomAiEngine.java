package org.example.rushhour.ai;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AI move generator: enumerates all legal 1-turn moves and samples one uniformly.
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Iterate over all vehicles on the board.</li>
 *   <li>For each vehicle, probe in BOTH directions along its fixed axis.</li>
 *   <li>Walk cell-by-cell; as long as each step is free, add a {@link Move}
 *       with that delta.  Stop at the first blocked cell or boundary.</li>
 *   <li>This ensures every distinct legal step distance is a separate entry
 *       in the list, giving uniform sampling over the 1-step reachable space.</li>
 * </ol>
 *
 * <p>The AI considers ALL vehicles (obstacles + own hero + opponent hero).
 * Moving obstacles can unblock or further block paths — this creates emergent strategy.
 */
public class RandomAiEngine {

    /**
     * Generates every legal 1-turn move available on the given board.
     * The {@code activePlayer} parameter is currently unused (all-vehicle policy)
     * but retained for future restricted-player variants.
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
     * Walks from the leading edge of {@code v} in the given {@code direction}
     * (+1 = right/down, -1 = left/up), accumulating one {@link Move} per
     * consecutive empty cell until blocked or out of bounds.
     */
    private List<Move> probeDirection(Board board, Vehicle v, int direction) {
        List<Move> moves = new ArrayList<>();
        int delta = direction;

        while (board.canMove(v, delta)) {
            moves.add(new Move(v, delta));
            delta += direction;
        }

        return moves;
    }

    /**
     * Picks one move uniformly at random from the supplied list.
     * Uses {@link ThreadLocalRandom} for thread-safety without contention.
     *
     * @throws IllegalArgumentException if the list is empty
     */
    public Move pickRandom(List<Move> legalMoves) {
        if (legalMoves.isEmpty()) throw new IllegalArgumentException("No legal moves to pick from");
        int index = ThreadLocalRandom.current().nextInt(legalMoves.size());
        return legalMoves.get(index);
    }
}
