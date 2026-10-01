package org.example.rushhour;

import org.example.rushhour.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for boundary collision detection.
 *
 * <p>Tests cover:
 * <ul>
 *   <li>Car cannot move past the left boundary (col &lt; 0)</li>
 *   <li>Car cannot move past the right boundary (col &ge; COLS) for non-target cars</li>
 *   <li>Target car CAN exit through its designated phantom exit cell</li>
 *   <li>Non-target car CANNOT exit through the exit cell</li>
 * </ul>
 */
class BoundaryCollisionTest {

    private Board singleCarBoard(Vehicle car) {
        return new Board(List.of(car));
    }

    // =========================================================
    // Left boundary
    // =========================================================

    @Test
    void carAtLeftEdgeCannotMoveLeft() {
        Vehicle car = new Vehicle('C', new Position(0, 0), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, -1)).isFalse(); // head already at col 0
    }

    @Test
    void carNearLeftEdgeCannotMovePastIt() {
        // head at col 1, length 2 → tail at col 2; left free = col 0 only
        Vehicle car = new Vehicle('C', new Position(1, 1), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, -1)).isTrue();
        assertThat(board.canMove(car, -2)).isFalse(); // would put head at col -1
    }

    // =========================================================
    // Right boundary
    // =========================================================

    @Test
    void nonTargetCarCannotExitRightBoundary() {
        // head at col 10, length 2 → tail at col 11 (edge); cannot go further right
        Vehicle car = new Vehicle('C', new Position(1, 10), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +1)).isFalse(); // col 12 out of bounds for non-target
    }

    @Test
    void nonTargetCarCannotExitLeftBoundary() {
        Vehicle car = new Vehicle('C', new Position(3, 0), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, -1)).isFalse();
    }

    // =========================================================
    // Vertical boundary
    // =========================================================

    @Test
    void verticalCarAtTopCannotMoveUp() {
        Vehicle car = new Vehicle('V', new Position(0, 5), 2, Orientation.VERTICAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, -1)).isFalse();
    }

    @Test
    void verticalCarAtBottomCannotMoveDown() {
        // head at row 4, length 2 → tail at row 5 (last row)
        Vehicle car = new Vehicle('V', new Position(4, 5), 2, Orientation.VERTICAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +1)).isFalse();
    }

    // =========================================================
    // Target-car exit cells
    // =========================================================

    @Test
    void targetCarACanExitThroughRightPhantomColumn() {
        // Car A is a target car. When tail is at col 11, moving +1 puts tail in phantom col 12.
        Vehicle carA = new Vehicle('A', new Position(Board.EXIT_ROW, 10), 2,
                Orientation.HORIZONTAL, true);
        Board board = singleCarBoard(carA);

        assertThat(board.canMove(carA, +1)).isTrue();
    }

    @Test
    void targetCarBCanExitThroughLeftPhantomColumn() {
        // Car B is a target car. When head is at col 0, moving -1 puts head in phantom col -1.
        Vehicle carB = new Vehicle('B', new Position(Board.EXIT_ROW, 0), 2,
                Orientation.HORIZONTAL, true);
        Board board = singleCarBoard(carB);

        assertThat(board.canMove(carB, -1)).isTrue();
    }

    @Test
    void nonTargetCarCannotUseExitColumn() {
        // An obstacle at exit row, approaching right boundary — must be blocked
        Vehicle obs = new Vehicle('C', new Position(Board.EXIT_ROW, 10), 2,
                Orientation.HORIZONTAL, false);   // NOT a target car
        Board board = singleCarBoard(obs);

        assertThat(board.canMove(obs, +1)).isFalse();
    }

    // =========================================================
    // Win condition detection
    // =========================================================

    @Test
    void boardDetectsPlayerAWinWhenCarExitsRight() {
        // Place car A with head already at col 11 (tail at 12 = exit zone)
        // We simulate by having A at col 10, moving +1 → head at 11, tail beyond bounds
        // But the actual win check is based on position after move.
        // Here we directly construct a board where A is at col 11 (tail = 12 > COLS).
        // Board constructor only places in-bounds cells; we test via isPlayerAWinner after applyMove.

        Vehicle carA = new Vehicle('A', new Position(Board.EXIT_ROW, 10), 2,
                Orientation.HORIZONTAL, true);
        Board board = singleCarBoard(carA);

        board.applyMove(new Move(carA, +1));
        // After move, head=11, tail=12 >= COLS → winner
        assertThat(board.isPlayerAWinner()).isTrue();
    }

    @Test
    void boardDetectsPlayerBWinWhenCarExitsLeft() {
        Vehicle carB = new Vehicle('B', new Position(Board.EXIT_ROW, 0), 2,
                Orientation.HORIZONTAL, true);
        Board board = singleCarBoard(carB);

        board.applyMove(new Move(carB, -1));
        // After move, head=-1 → winner
        assertThat(board.isPlayerBWinner()).isTrue();
    }
}
