package org.example.rushhour.ai;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// AI move generator for the machine opponent.
public class RandomAiEngine {

    // Generates the complete set of all legally playable moves on the given board.
    // @param board        the current board state (must not be null)
    // @param activePlayer the player whose turn it is (currently unused; retained for future restricted-vehicle variants)
    // @return a mutable list of all legal moves; empty if no moves are available
    public List<Move> generateAllMoves(Board board, Player activePlayer) {
        List<Move> legalMoves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            legalMoves.addAll(probeDirection(board, v, +1));
            legalMoves.addAll(probeDirection(board, v, -1));
        }
        return legalMoves;
    }

    // Probes a single direction from a vehicle's leading edge, accumulating one Move per consecutive passable cell.
    // @param board     the board to query
    // @param v         the vehicle being probed
    // @param direction +1 for right/down, -1 for left/up
    // @return list of legal moves in the given direction (may be empty)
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

    // Selects one move uniformly at random from the given list.
    // @param legalMoves the pool of legal moves to choose from (must not be empty)
    // @return one randomly selected move
    // @throws IllegalArgumentException if legalMoves is empty
    public Move pickRandom(List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("No legal moves to pick from");
        }
        int index = ThreadLocalRandom.current().nextInt(legalMoves.size());
        return legalMoves.get(index);
    }
}
