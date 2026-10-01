package org.example.rushhour.model;

import java.time.Instant;

/**
 * Snapshot / container for all runtime game data.
 *
 * <p>GameState holds:
 * <ul>
 *   <li>The shared {@link Board}</li>
 *   <li>Both players</li>
 *   <li>Which player's turn it currently is</li>
 *   <li>Move counter and timing info</li>
 * </ul>
 *
 * <p>The active {@link org.example.rushhour.pattern.state.GameTurnState} is stored
 * separately in the controller and NOT here, keeping this class pure domain.
 */
public class GameState {

    private final Board  board;
    private final Player playerA;   // human
    private final Player playerB;   // AI or second human
    private Player       currentPlayer;
    private int          totalMoves;
    private final Instant startTime;
    private Instant      endTime;
    private Player       winner;

    public GameState(Board board, Player playerA, Player playerB) {
        this.board         = board;
        this.playerA       = playerA;
        this.playerB       = playerB;
        this.currentPlayer = playerA; // Human always goes first
        this.totalMoves    = 0;
        this.startTime     = Instant.now();
    }

    // -------------------------------------------------------------------------
    // Turn management
    // -------------------------------------------------------------------------

    /** Switches to the other player and increments the move counter. */
    public void switchTurn() {
        totalMoves++;
        currentPlayer = (currentPlayer == playerA) ? playerB : playerA;
    }

    public void recordWin(Player winner) {
        this.winner  = winner;
        this.endTime = Instant.now();
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public Board   getBoard()         { return board; }
    public Player  getPlayerA()       { return playerA; }
    public Player  getPlayerB()       { return playerB; }
    public Player  getCurrentPlayer() { return currentPlayer; }
    public int     getTotalMoves()    { return totalMoves; }
    public Instant getStartTime()     { return startTime; }
    public Instant getEndTime()       { return endTime; }
    public Player  getWinner()        { return winner; }
    public boolean isOver()           { return winner != null; }

    /** Returns the duration in seconds, or -1 if the game is still running. */
    public long getDurationSeconds() {
        if (endTime == null) return -1;
        return endTime.getEpochSecond() - startTime.getEpochSecond();
    }

    public Player getOpponentOf(Player p) {
        return (p == playerA) ? playerB : playerA;
    }
}
