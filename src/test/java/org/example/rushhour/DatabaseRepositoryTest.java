package org.example.rushhour;

import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.DefaultBoardLoader;
import org.example.rushhour.repository.DatabaseManager;
import org.example.rushhour.repository.GameResultRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Exhaustive integration tests for relational database persistence (H2)
 * using {@link GameResultRepository} and {@link DatabaseManager}.
 */
class DatabaseRepositoryTest {

    private GameResultRepository repository;

    @BeforeEach
    void setUp() {
        repository = new GameResultRepository();
    }

    @AfterAll
    static void tearDown() {
        DatabaseManager.close();
    }

    @Test
    void databaseConnectionIsEstablishedAndTablesExist() throws Exception {
        Connection conn = DatabaseManager.getConnection();
        assertThat(conn).isNotNull();
        assertThat(conn.isClosed()).isFalse();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT count(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME IN ('GAME_RESULTS', 'BOARDS')")) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt(1)).isEqualTo(2);
        }
    }

    @Test
    void saveResultAndRetrieveRecentGames() {
        Board board = new DefaultBoardLoader().load();
        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player machine = new Player("Machine (AI)", Player.Type.AI, 'B');

        GameState state = new GameState(board, human, machine, "test_level");
        // Simulate 4 moves and a human win
        state.switchTurn();
        state.switchTurn();
        state.switchTurn();
        state.switchTurn();
        state.recordWin(human);

        repository.saveResult(state);

        List<GameResultRepository.GameResult> recent = repository.getRecentGames(5);
        assertThat(recent).isNotEmpty();

        GameResultRepository.GameResult latest = recent.get(0);
        assertThat(latest.winner()).isEqualTo("Human");
        assertThat(latest.totalMoves()).isEqualTo(4);
        assertThat(latest.boardRows()).isEqualTo(6);
        assertThat(latest.boardCols()).isEqualTo(12);
        assertThat(latest.boardName()).isEqualTo("test_level");
        assertThat(latest.playedAt()).isNotNull();
    }
}
