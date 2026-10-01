package org.example.rushhour;

import org.example.rushhour.ai.RandomAiEngine;
import org.example.rushhour.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for the AI move generator.
 *
 * <p>Tests cover:
 * <ul>
 *   <li>Locked board → zero moves generated, no exception</li>
 *   <li>Every generated move passes {@link Board#canMove} (all moves are legal)</li>
 *   <li>Correct move count on a known simple board</li>
 *   <li>{@link RandomAiEngine#pickRandom} throws on an empty list</li>
 * </ul>
 */
class AiGenerationTest {

    private final RandomAiEngine engine = new RandomAiEngine();
    private final Player dummyPlayer = new Player("AI", Player.Type.AI, 'B');

    // =========================================================
    // Locked board — no legal moves
    // =========================================================

    @Test
    void lockedBoardProducesZeroMoves() {
        // Pack the board: 6 horizontal cars each filling an entire row (length = COLS)
        // → no car can move in any direction.
        // Actually length == COLS would put tail exactly at COLS-1 = 11 and head at 0.
        // Trying +1 needs col 12 (out-of-bounds, non-target) → illegal.
        // Trying -1 needs col -1 (out-of-bounds) → illegal.
        // Build 3 two-cell pairs blocking row 0 completely:
        List<Vehicle> locked = List.of(
                new Vehicle('A', new Position(0, 0),  2, Orientation.HORIZONTAL, false),
                new Vehicle('B', new Position(0, 2),  2, Orientation.HORIZONTAL, false),
                new Vehicle('C', new Position(0, 4),  2, Orientation.HORIZONTAL, false),
                new Vehicle('D', new Position(0, 6),  2, Orientation.HORIZONTAL, false),
                new Vehicle('E', new Position(0, 8),  2, Orientation.HORIZONTAL, false),
                new Vehicle('F', new Position(0, 10), 2, Orientation.HORIZONTAL, false)
        );
        Board board = new Board(locked);

        // None of these cars can move (all gaps between cars are zero)
        List<Move> moves = engine.generateAllMoves(board, dummyPlayer);
        assertThat(moves).isEmpty();
    }

    // =========================================================
    // All generated moves are legally playable
    // =========================================================

    @Test
    void allGeneratedMovesAreLegal() {
        // Use the default board (real game board)
        Board board = new org.example.rushhour.pattern.factory.DefaultBoardLoader().load();
        List<Move> moves = engine.generateAllMoves(board, dummyPlayer);

        assertThat(moves).isNotEmpty();

        // Deep copy the board before validation so we don't apply moves to it
        for (Move m : moves) {
            // Resolve the live vehicle from the board (move references vehicle from the list)
            Vehicle live = board.getVehicleById(m.vehicle().getId())
                    .orElseThrow(() -> new AssertionError("Vehicle missing: " + m.vehicle().getId()));
            assertThat(board.canMove(live, m.delta()))
                    .as("Move should be legal: %s", m)
                    .isTrue();
        }
    }

    // =========================================================
    // Move count on a known simple board
    // =========================================================

    @Test
    void singleFreeCarGeneratesExpectedMoveCount() {
        // One HORIZONTAL car of length 2 starting at col 0 on row 3.
        // It can move right by 1, 2, ..., 10 (10 moves).
        // It cannot move left (col < 0).
        // Total expected: 10 moves.
        Vehicle car = new Vehicle('A', new Position(3, 0), 2, Orientation.HORIZONTAL, false);
        Board board = new Board(List.of(car));

        List<Move> moves = engine.generateAllMoves(board, dummyPlayer);
        // Right: deltas +1 … +10 (tail reaches col 11 = COLS-1)
        // Left : no moves (head at 0)
        long rightMoves = moves.stream().filter(m -> m.delta() > 0).count();
        long leftMoves  = moves.stream().filter(m -> m.delta() < 0).count();

        assertThat(rightMoves).isEqualTo(10);
        assertThat(leftMoves).isEqualTo(0);
        assertThat(moves).hasSize(10);
    }

    // =========================================================
    // pickRandom throws on empty list
    // =========================================================

    @Test
    void pickRandomThrowsOnEmptyList() {
        assertThatThrownBy(() -> engine.pickRandom(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No legal moves");
    }

    // =========================================================
    // pickRandom always returns a move from the list
    // =========================================================

    @Test
    void pickRandomReturnsMoveFromList() {
        Vehicle car = new Vehicle('A', new Position(2, 2), 2, Orientation.HORIZONTAL, false);
        Board board = new Board(List.of(car));

        List<Move> moves = engine.generateAllMoves(board, dummyPlayer);
        assertThat(moves).isNotEmpty();

        for (int i = 0; i < 100; i++) {
            Move picked = engine.pickRandom(moves);
            assertThat(moves).contains(picked);
        }
    }
}
