package org.example.rushhour.repository;

import org.example.rushhour.model.Board;
import org.example.rushhour.model.GameState;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for persisting and retrieving game results from the H2 database.
 *
 * <p>Uses standard JDBC {@link PreparedStatement} transactions — no ORM dependency.
 * All DML operations run in a single transaction that is committed or rolled back atomically.
 */
public class GameResultRepository {

    // -------------------------------------------------------------------------
    // Write
    // -------------------------------------------------------------------------

    /**
     * Persists the final game result when the game ends.
     *
     * @param state the completed {@link GameState} (winner must be set)
     */
    public void saveResult(GameState state) {
        String sql = """
                INSERT INTO game_results
                    (board_rows, board_cols, winner, total_moves, duration_seconds)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false); // begin transaction

            ps.setInt(   1, Board.ROWS);
            ps.setInt(   2, Board.COLS);
            ps.setString(3, state.getWinner() != null ? state.getWinner().getName() : "Unknown");
            ps.setInt(   4, state.getTotalMoves());
            ps.setInt(   5, (int) Math.max(0, state.getDurationSeconds()));

            ps.executeUpdate();
            conn.commit(); // commit transaction

        } catch (SQLException e) {
            System.err.println("[GameResultRepository] Error saving result: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Read
    // -------------------------------------------------------------------------

    /**
     * Returns the {@code limit} most recently completed games, newest first.
     */
    public List<GameResult> getRecentGames(int limit) {
        String sql = """
                SELECT id, played_at, board_rows, board_cols, winner, total_moves, duration_seconds
                FROM game_results
                ORDER BY played_at DESC
                LIMIT ?
                """;

        List<GameResult> results = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new GameResult(
                            rs.getInt(   "id"),
                            rs.getTimestamp("played_at").toLocalDateTime(),
                            rs.getInt(   "board_rows"),
                            rs.getInt(   "board_cols"),
                            rs.getString("winner"),
                            rs.getInt(   "total_moves"),
                            rs.getInt(   "duration_seconds")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[GameResultRepository] Error querying results: " + e.getMessage());
        }

        return results;
    }

    // -------------------------------------------------------------------------
    // Inner DTO
    // -------------------------------------------------------------------------

    /**
     * Lightweight data-transfer object representing one row from {@code game_results}.
     */
    public record GameResult(
            int id,
            java.time.LocalDateTime playedAt,
            int boardRows,
            int boardCols,
            String winner,
            int totalMoves,
            int durationSeconds
    ) {
        @Override
        public String toString() {
            return String.format("#%d  %-15s  %3d moves  %3ds  [%s]",
                    id, winner, totalMoves, durationSeconds,
                    playedAt.toLocalDate());
        }
    }
}
