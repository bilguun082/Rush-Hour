package org.example.rushhour.ai;

import org.example.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// AI move generator for the machine opponent.
public class RandomAiEngine {

    // Generates the complete set of all legally playable moves on the given board.
    public List<Move> generateAllMoves(Board board, Player activePlayer) {
        List<Move> legalMoves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            legalMoves.addAll(probeDirection(board, v, +1));
            legalMoves.addAll(probeDirection(board, v, -1));
        }
        return legalMoves;
    }

    // Probes a single direction from a vehicle's leading edge, accumulating one Move per consecutive passable cell.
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
    public Move pickRandom(List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("No legal moves to pick from");
        }
        int index = ThreadLocalRandom.current().nextInt(legalMoves.size());
        return legalMoves.get(index);
    }
}
