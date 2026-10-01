package org.example.rushhour;

import org.example.rushhour.model.*;
import org.example.rushhour.repository.BoardRepository;
import org.example.rushhour.repository.DatabaseManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Exhaustive unit tests for Board business logic and the Board Editor validation rules.
 */
class BoardEditorAndValidationTest {

    private BoardRepository boardRepository;

    @BeforeEach
    void setUp() {
        boardRepository = new BoardRepository();
    }

    @AfterAll
    static void tearDown() {
        DatabaseManager.close();
    }

    // =========================================================================
    // Custom Dimensions & Initialization
    // =========================================================================

    @Test
    void customNxMBoardDimensionsAreRespected() {
        Board board = new Board(new ArrayList<>(), 8, 16);
        assertThat(board.getRows()).isEqualTo(8);
        assertThat(board.getCols()).isEqualTo(16);
        assertThat(board.getVehicles()).isEmpty();

        // Check bounds
        assertThat(board.inBounds(0, 0)).isTrue();
        assertThat(board.inBounds(7, 15)).isTrue();
        assertThat(board.inBounds(8, 15)).isFalse();
        assertThat(board.inBounds(7, 16)).isFalse();
    }

    @Test
    void invalidDimensionsThrowException() {
        assertThatThrownBy(() -> new Board(new ArrayList<>(), 0, 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Board(new ArrayList<>(), 6, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // =========================================================================
    // Vehicle Addition & Removal
    // =========================================================================

    @Test
    void addAndRemoveVehiclesUpdatesGrid() {
        Board board = new Board(new ArrayList<>(), 6, 12);
        Vehicle v1 = new Vehicle('1', new Position(0, 0), 2, Orientation.HORIZONTAL, false);

        board.addVehicle(v1);
        assertThat(board.getVehicles()).containsExactly(v1);
        assertThat(board.getCell(0, 0)).isEqualTo('1');
        assertThat(board.getCell(0, 1)).isEqualTo('1');
        assertThat(board.getCell(0, 2)).isEqualTo('\0');

        boolean removed = board.removeVehicle('1');
        assertThat(removed).isTrue();
        assertThat(board.getVehicles()).isEmpty();
        assertThat(board.getCell(0, 0)).isEqualTo('\0');
        assertThat(board.getCell(0, 1)).isEqualTo('\0');

        boolean removedAgain = board.removeVehicle('1');
        assertThat(removedAgain).isFalse();
    }

    // =========================================================================
    // Board Validation Logic
    // =========================================================================

    @Test
    void emptyBoardFailsValidationMissingHeroes() {
        Board board = new Board(new ArrayList<>(), 6, 12);
        List<String> errors = board.validate();

        assertThat(errors).isNotEmpty();
        assertThat(errors).anyMatch(e -> e.toLowerCase().contains("hero car 'a'"));
        assertThat(errors).anyMatch(e -> e.toLowerCase().contains("hero car 'b'"));
    }

    @Test
    void boardWithVerticalHeroCarFailsValidation() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(0, 0), 2, Orientation.VERTICAL, true),
                new Vehicle('B', new Position(1, 0), 2, Orientation.HORIZONTAL, true)
        );
        Board board = new Board(vehicles, 6, 12);
        List<String> errors = board.validate();

        assertThat(errors).anyMatch(e -> e.contains("Hero car A must be HORIZONTAL"));
    }

    @Test
    void boardWithOverlappingVehiclesFailsValidation() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(1, 4), 2, Orientation.HORIZONTAL, true),
                new Vehicle('B', new Position(2, 0), 2, Orientation.HORIZONTAL, true),
                new Vehicle('1', new Position(0, 5), 2, Orientation.VERTICAL, false) // occupies (0,5) and (1,5) -> overlaps A at (1,5)!
        );
        Board board = new Board(vehicles, 6, 12);
        List<String> errors = board.validate();

        assertThat(errors).anyMatch(e -> e.contains("Overlap detected"));
    }

    @Test
    void validBoardPassesValidation() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(1, 4), 2, Orientation.HORIZONTAL, true),
                new Vehicle('B', new Position(2, 0), 2, Orientation.HORIZONTAL, true),
                new Vehicle('1', new Position(3, 0), 2, Orientation.VERTICAL, false)
        );
        Board board = new Board(vehicles, 6, 12);
        List<String> errors = board.validate();

        assertThat(errors).isEmpty();
    }

    // =========================================================================
    // Database Persistence for Board Editor
    // =========================================================================

    @Test
    void boardCanBeSavedToDatabaseAndReloaded() {
        String testBoardName = "test_custom_layout_" + System.currentTimeMillis();
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(1, 8), 2, Orientation.HORIZONTAL, true),
                new Vehicle('B', new Position(3, 1), 2, Orientation.HORIZONTAL, true),
                new Vehicle('C', new Position(0, 0), 3, Orientation.VERTICAL, false)
        );
        Board original = new Board(vehicles, 6, 12);

        boolean saved = boardRepository.saveBoard(testBoardName, original);
        assertThat(saved).isTrue();

        // Verify list contains the name
        List<String> names = boardRepository.listBoardNames();
        assertThat(names).contains(testBoardName);

        // Load back
        Board loaded = boardRepository.loadBoard(testBoardName);
        assertThat(loaded).isNotNull();
        assertThat(loaded.getRows()).isEqualTo(6);
        assertThat(loaded.getCols()).isEqualTo(12);
        assertThat(loaded.getVehicles()).hasSize(3);

        Vehicle loadedA = loaded.getVehicleById('A').orElseThrow();
        assertThat(loadedA.getHeadPosition()).isEqualTo(new Position(1, 8));
        assertThat(loadedA.isTargetCar()).isTrue();
        assertThat(loadedA.getOrientation()).isEqualTo(Orientation.HORIZONTAL);

        Vehicle loadedC = loaded.getVehicleById('C').orElseThrow();
        assertThat(loadedC.getLength()).isEqualTo(3);
        assertThat(loadedC.getOrientation()).isEqualTo(Orientation.VERTICAL);

        // Delete cleanup
        boolean deleted = boardRepository.deleteBoard(testBoardName);
        assertThat(deleted).isTrue();
        assertThat(boardRepository.loadBoard(testBoardName)).isNull();
    }
}
