package org.example.rushhour.repository;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.Board;
import org.example.rushhour.model.GameState;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Repository for persisting and retrieving game results from the H2 database.
public class GameResultRepository {

    private final GameLogger log = GameLogger.getInstance();
    // Write operations
    // Persists the result of a completed game to the database.
    // @param state the completed GameState; winner must be set
    public void saveResult(GameState state) {
        String sql = """
                INSERT INTO game_results
                    (board_name, board_rows, board_cols, winner, total_moves, duration_seconds)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            ps.setString(1, state.getBoardName());
            ps.setInt(   2, state.getBoard().getRows());
            ps.setInt(   3, state.getBoard().getCols());
            ps.setString(4, state.getWinner() != null ? state.getWinner().getName() : "Unknown");
            ps.setInt(   5, state.getTotalMoves());
            ps.setLong(  6, Math.max(0, state.getDurationSeconds()));

            ps.executeUpdate();
            conn.commit();

        } catch (SQLException e) {
            log.dbError("saveResult", e.getMessage());
        }
    }
    // Read operations
    // Returns the limit most recently completed games, newest first.
    // @param limit maximum number of records to return
    // @return list of game result DTOs; empty if no games have been played
    public List<GameResult> getRecentGames(int limit) {
        String sql = """
                SELECT id, played_at, board_name, board_rows, board_cols,
                       winner, total_moves, duration_seconds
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
                            rs.getInt(       "id"),
                            rs.getTimestamp( "played_at").toLocalDateTime(),
                            rs.getString(    "board_name"),
                            rs.getInt(       "board_rows"),
                            rs.getInt(       "board_cols"),
                            rs.getString(    "winner"),
                            rs.getInt(       "total_moves"),
                            rs.getInt(       "duration_seconds")
                    ));
                }
            }
        } catch (SQLException e) {
            log.dbError("getRecentGames", e.getMessage());
        }
        return results;
    }
    // Inner DTO
    // Immutable data-transfer object representing one row from game_results.
    // @param id              auto-generated row id
    // @param playedAt        timestamp of when the game was played
    // @param boardName       name of the board configuration, or null
    // @param boardRows       number of rows on the board (N)
    // @param boardCols       number of columns on the board (M)
    // @param winner          display name of the winning player
    // @param totalMoves      number of turns played
    // @param durationSeconds wall-clock game duration in seconds
    public record GameResult(
            int id,
            LocalDateTime playedAt,
            String boardName,
            int boardRows,
            int boardCols,
            String winner,
            int totalMoves,
            int durationSeconds
    ) {
        // Returns a formatted summary line suitable for the console history display.
        // @return formatted string, e.g. "#1  Player 1      14 moves  37s  [2026-10-01]"
        @Override
        public String toString() {
            String name = boardName != null ? boardName : "default";
            return String.format("#%-3d  %-14s  %-12s  %3d moves  %3ds  [%s]",
                    id, winner, name, totalMoves, durationSeconds,
                    playedAt.toLocalDate());
        }
    }
}
