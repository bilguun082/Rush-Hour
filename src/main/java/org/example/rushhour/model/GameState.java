package org.example.rushhour.model;

import java.time.Instant;

/**
 * Holds all mutable runtime data for a single game session.
 *
 * <p>GameState is a pure domain object — it has no knowledge of the UI,
 * database, or AI strategy. It stores:
 * <ul>
 *   <li>The shared {@link Board}.</li>
 *   <li>Both {@link Player} instances.</li>
 *   <li>Which player's turn it currently is.</li>
 *   <li>Move counter and timing information.</li>
 *   <li>The winner (once the game is over).</li>
 * </ul>
 *
 * <p>The active {@link org.example.rushhour.pattern.state.GameTurnState} is
 * maintained by the game session (UI layer), not here.
 */
public class GameState {

    /** The board shared by both players. */
    private final Board  board;

    /** The human player (always player A — hero car exits right). */
    private final Player playerA;

    /** The AI player (always player B — hero car exits left). */
    private final Player playerB;

    /** The player whose turn it currently is. */
    private Player currentPlayer;

    /**
     * Total number of turns taken so far.
     * Incremented by {@link #switchTurn()}.
     */
    private int totalMoves;

    /** Timestamp of when this game started. */
    private final Instant startTime;

    /** Timestamp of when this game ended; {@code null} while still in progress. */
    private Instant endTime;

    /** The winner, or {@code null} if the game is still in progress. */
    private Player winner;

    /** Optional name of the board configuration used for this game. */
    private final String boardName;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a new game state for the given board and players.
     * The human player ({@code playerA}) always takes the first turn.
     *
     * @param board     the game board (must not be {@code null})
     * @param playerA   the human player controlling hero car A
     * @param playerB   the AI player controlling hero car B
     * @param boardName optional descriptive name for the board (may be {@code null})
     */
    public GameState(Board board, Player playerA, Player playerB, String boardName) {
        this.board         = board;
        this.playerA       = playerA;
        this.playerB       = playerB;
        this.currentPlayer = playerA;  // Human always moves first per spec
        this.totalMoves    = 0;
        this.startTime     = Instant.now();
        this.boardName     = boardName;
    }

    /**
     * Creates a new game state using the given board, players, and a
     * {@code null} board name.
     *
     * @param board   the game board
     * @param playerA the human player
     * @param playerB the AI player
     */
    public GameState(Board board, Player playerA, Player playerB) {
        this(board, playerA, playerB, null);
    }

    // -------------------------------------------------------------------------
    // Turn management
    // -------------------------------------------------------------------------

    /**
     * Increments the move counter and switches the active player to the other player.
     * Called after each successfully executed turn.
     */
    public void switchTurn() {
        totalMoves++;
        currentPlayer = (currentPlayer == playerA) ? playerB : playerA;
    }

    /**
     * Records the end of the game: sets the winner and captures the end timestamp.
     *
     * @param winner the winning player (must not be {@code null})
     */
    public void recordWin(Player winner) {
        this.winner  = winner;
        this.endTime = Instant.now();
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    /**
     * Returns the game board.
     *
     * @return the shared {@link Board}
     */
    public Board  getBoard()         { return board; }

    /**
     * Returns the human player (hero car A).
     *
     * @return player A
     */
    public Player getPlayerA()       { return playerA; }

    /**
     * Returns the AI player (hero car B).
     *
     * @return player B
     */
    public Player getPlayerB()       { return playerB; }

    /**
     * Returns the player whose turn it currently is.
     *
     * @return the current player
     */
    public Player getCurrentPlayer() { return currentPlayer; }

    /**
     * Returns the total number of turns taken in this game so far.
     *
     * @return turn count
     */
    public int    getTotalMoves()    { return totalMoves; }

    /**
     * Returns the timestamp at which this game started.
     *
     * @return game start time
     */
    public Instant getStartTime()    { return startTime; }

    /**
     * Returns the timestamp at which this game ended, or {@code null} if in progress.
     *
     * @return game end time, or {@code null}
     */
    public Instant getEndTime()      { return endTime; }

    /**
     * Returns the winning player, or {@code null} if the game has not yet ended.
     *
     * @return the winner, or {@code null}
     */
    public Player  getWinner()       { return winner; }

    /**
     * Returns {@code true} if the game has a winner (i.e., is over).
     *
     * @return {@code true} if the game is finished
     */
    public boolean isOver()          { return winner != null; }

    /**
     * Returns the optional board configuration name used for this game.
     *
     * @return board name string, or {@code null}
     */
    public String  getBoardName()    { return boardName; }

    /**
     * Returns the game duration in whole seconds.
     * Returns {@code -1} if the game is still in progress.
     *
     * @return elapsed seconds, or {@code -1}
     */
    public long getDurationSeconds() {
        if (endTime == null) return -1;
        return endTime.getEpochSecond() - startTime.getEpochSecond();
    }

    /**
     * Returns the opponent of the given player.
     *
     * @param p one of the two players
     * @return the other player
     */
    public Player getOpponentOf(Player p) {
        return (p == playerA) ? playerB : playerA;
    }
}
