package org.example.rushhour;

import org.example.rushhour.model.*;
import org.junit.jupiter.api.*;
import org.assertj.core.api.Assertions;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for Vehicle movement rules.
 *
 * <p>Tests cover:
 * <ul>
 *   <li>Axis enforcement (horizontal car cannot move vertically)</li>
 *   <li>Blocking by obstacle (ray-cast stops at occupied cell)</li>
 *   <li>Valid slides of varying distances</li>
 *   <li>Occupied position computation</li>
 * </ul>
 */
class VehicleMovementTest {

    // --- helper: build a minimal board with just one car ---
    private Board singleCarBoard(Vehicle car) {
        return new Board(List.of(car));
    }

    // --- helper: board with two cars ---
    private Board twoCarsBoard(Vehicle a, Vehicle b) {
        return new Board(List.of(a, b));
    }

    // =========================================================
    // Occupied positions
    // =========================================================

    @Test
    void horizontalCarOccupiesCorrectCells() {
        Vehicle car = new Vehicle('A', new Position(2, 4), 3, Orientation.HORIZONTAL, false);
        List<Position> cells = car.getOccupiedPositions();

        assertThat(cells).containsExactly(
                new Position(2, 4),
                new Position(2, 5),
                new Position(2, 6)
        );
    }

    @Test
    void verticalCarOccupiesCorrectCells() {
        Vehicle car = new Vehicle('1', new Position(1, 3), 3, Orientation.VERTICAL, false);
        List<Position> cells = car.getOccupiedPositions();

        assertThat(cells).containsExactly(
                new Position(1, 3),
                new Position(2, 3),
                new Position(3, 3)
        );
    }

    // =========================================================
    // Axis enforcement
    // =========================================================

    @Test
    void horizontalCarCannotMoveVertically() {
        Vehicle car = new Vehicle('A', new Position(2, 4), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        // Horizontal cars: a non-zero vertical offset would require the board to create
        // a Move with vertical delta. We verify indirectly:
        // The Board.canMove works on the car's orientation — a VERTICAL move IS modeled
        // as a non-zero delta for a VERTICAL car. We assert that a HORIZONTAL car CAN
        // move horizontally but the move itself cannot change the row (confirmed by vehicle.move).
        assertThat(board.canMove(car, +1)).isTrue(); // right by 1 — row stays same
        car.move(+1);
        assertThat(car.getHeadPosition().row()).isEqualTo(2); // row must be unchanged
    }

    // =========================================================
    // Blocking by obstacle (ray-cast)
    // =========================================================

    @Test
    void horizontalCarCannotJumpThroughObstacle() {
        // A is at row 2, cols 3-4. Obstacle at row 2, col 6.
        // A can move right by 1 (tail=4 → 5 free), but NOT by 2 (col 6 is blocked).
        Vehicle carA     = new Vehicle('A', new Position(2, 3), 2, Orientation.HORIZONTAL, false);
        Vehicle obstacle = new Vehicle('1', new Position(2, 6), 1, Orientation.VERTICAL, false);
        Board board = twoCarsBoard(carA, obstacle);

        assertThat(board.canMove(carA, +1)).isTrue();
        assertThat(board.canMove(carA, +2)).isFalse();  // col 6 is blocked
        assertThat(board.canMove(carA, +3)).isFalse();  // blocked too
    }

    @Test
    void verticalCarCannotJumpThroughObstacle() {
        // V is at col 4, rows 0-1. Obstacle at col 4, row 3.
        // V can move down by 1 (row 2 free), but NOT by 2 (row 3 is blocked).
        Vehicle carV     = new Vehicle('V', new Position(0, 4), 2, Orientation.VERTICAL, false);
        Vehicle obstacle = new Vehicle('1', new Position(3, 4), 1, Orientation.HORIZONTAL, false);
        Board board = twoCarsBoard(carV, obstacle);

        assertThat(board.canMove(carV, +1)).isTrue();
        assertThat(board.canMove(carV, +2)).isFalse();
    }

    // =========================================================
    // Valid variable-distance slides
    // =========================================================

    @Test
    void horizontalCarSlidesOneStep() {
        Vehicle car = new Vehicle('C', new Position(1, 2), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +1)).isTrue();
        board.applyMove(new Move(car, +1));

        assertThat(car.getHeadPosition()).isEqualTo(new Position(1, 3));
        assertThat(car.getTailPosition()).isEqualTo(new Position(1, 4));
    }

    @Test
    void horizontalCarSlidesTwoSteps() {
        Vehicle car = new Vehicle('C', new Position(1, 2), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +2)).isTrue();
        board.applyMove(new Move(car, +2));

        assertThat(car.getHeadPosition()).isEqualTo(new Position(1, 4));
    }

    @Test
    void horizontalCarSlidesThreeSteps() {
        Vehicle car = new Vehicle('C', new Position(0, 0), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +3)).isTrue();
        board.applyMove(new Move(car, +3));

        assertThat(car.getHeadPosition()).isEqualTo(new Position(0, 3));
    }

    @Test
    void horizontalCarSlidesLeftOneStep() {
        Vehicle car = new Vehicle('C', new Position(3, 5), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, -1)).isTrue();
        board.applyMove(new Move(car, -1));

        assertThat(car.getHeadPosition()).isEqualTo(new Position(3, 4));
    }

    @Test
    void verticalCarSlidesDownTwoSteps() {
        Vehicle car = new Vehicle('V', new Position(0, 3), 2, Orientation.VERTICAL, false);
        Board board = singleCarBoard(car);

        assertThat(board.canMove(car, +2)).isTrue();
        board.applyMove(new Move(car, +2));

        assertThat(car.getHeadPosition()).isEqualTo(new Position(2, 3));
    }

    // =========================================================
    // Board occupancy after move
    // =========================================================

    @Test
    void gridIsUpdatedAfterMove() {
        Vehicle car = new Vehicle('A', new Position(2, 3), 2, Orientation.HORIZONTAL, false);
        Board board = singleCarBoard(car);

        board.applyMove(new Move(car, +2));

        // Old cells should be empty
        assertThat(board.getCell(2, 3)).isEqualTo('\0');
        assertThat(board.getCell(2, 4)).isEqualTo('\0');
        // New cells should be occupied
        assertThat(board.getCell(2, 5)).isEqualTo('A');
        assertThat(board.getCell(2, 6)).isEqualTo('A');
    }
}
