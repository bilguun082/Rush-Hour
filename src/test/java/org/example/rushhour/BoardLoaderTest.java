package org.example.rushhour;

import org.example.rushhour.model.Board;
import org.example.rushhour.model.Orientation;
import org.example.rushhour.model.Vehicle;
import org.example.rushhour.pattern.factory.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for the Factory Method pattern implementations:
 * {@link DefaultBoardLoader}, {@link JsonBoardLoader}, {@link TxtBoardLoader}, and {@link BoardLoaderFactory}.
 */
class BoardLoaderTest {

    @Test
    void defaultBoardLoaderProducesValid6x12Board() {
        BoardLoader loader = new DefaultBoardLoader();
        Board board = loader.load();

        assertThat(board.getRows()).isEqualTo(6);
        assertThat(board.getCols()).isEqualTo(12);
        assertThat(board.validate()).isEmpty();

        // Check hero cars
        Optional<Vehicle> carA = board.getVehicleById('A');
        assertThat(carA).isPresent();
        assertThat(carA.get().isTargetCar()).isTrue();
        assertThat(carA.get().getOrientation()).isEqualTo(Orientation.HORIZONTAL);

        Optional<Vehicle> carB = board.getVehicleById('B');
        assertThat(carB).isPresent();
        assertThat(carB.get().isTargetCar()).isTrue();
        assertThat(carB.get().getOrientation()).isEqualTo(Orientation.HORIZONTAL);
    }

    @Test
    void jsonBoardLoaderParsesClasspathJson() {
        BoardLoader loader = new JsonBoardLoader("default_board.json");
        Board board = loader.load();

        assertThat(board.getRows()).isEqualTo(6);
        assertThat(board.getCols()).isEqualTo(12);
        assertThat(board.validate()).isEmpty();
        assertThat(board.getVehicles()).isNotEmpty();
    }

    @Test
    void jsonBoardLoaderFallsBackToDefaultOnMissingFile() {
        BoardLoader loader = new JsonBoardLoader("non_existent_file.json");
        Board board = loader.load();

        // Graceful fallback produces a valid default board
        assertThat(board).isNotNull();
        assertThat(board.validate()).isEmpty();
    }

    @Test
    void txtBoardLoaderParsesClasspathTxt() {
        BoardLoader loader = new TxtBoardLoader("default_board.txt");
        Board board = loader.load();

        assertThat(board.getRows()).isEqualTo(6);
        assertThat(board.getCols()).isEqualTo(12);
        assertThat(board.validate()).isEmpty();
        assertThat(board.getVehicleById('A')).isPresent();
        assertThat(board.getVehicleById('B')).isPresent();
    }

    @Test
    void txtBoardLoaderFallsBackToDefaultOnMissingFile() {
        BoardLoader loader = new TxtBoardLoader("missing.txt");
        Board board = loader.load();

        assertThat(board).isNotNull();
        assertThat(board.validate()).isEmpty();
    }

    @Test
    void boardLoaderFactoryReturnsNonNullLoader() {
        BoardLoader loader = BoardLoaderFactory.create();
        assertThat(loader).isNotNull();
        Board board = loader.load();
        assertThat(board).isNotNull();
        assertThat(board.validate()).isEmpty();
    }
}
