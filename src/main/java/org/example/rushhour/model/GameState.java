package org.example.rushhour.model;

import java.time.Instant;

// Holds all mutable runtime data for a single game session.
public class GameState {

    private final Board  board;
    private final Player playerA;
    private final Player playerB;
    private Player currentPlayer;
    private int totalMoves;
    private final Instant startTime;
    private Instant endTime;
    private Player winner;
    private final String boardName;

    // Constructor
    // Creates a new game state for the given board and players.
    public GameState(Board board, Player playerA, Player playerB, String boardName) {
        this.board         = board;
        this.playerA       = playerA;
        this.playerB       = playerB;
        this.currentPlayer = playerA;  // Human always moves first per spec
        this.totalMoves    = 0;
        this.startTime     = Instant.now();
        this.boardName     = boardName;
    }

    // Creates a new game state using the given board, players, and a null board name.
    public GameState(Board board, Player playerA, Player playerB) {
        this(board, playerA, playerB, null);
    }

    // Turn management
    public void switchTurn() {
        totalMoves++;
        currentPlayer = (currentPlayer == playerA) ? playerB : playerA;
    }

    // Records the end of the game: sets the winner and captures the end timestamp.
    public void recordWin(Player winner) {
        this.winner  = winner;
        this.endTime = Instant.now();
    }

    public Board  getBoard()         { return board; }

    public Player getPlayerA()       { return playerA; }

    public Player getPlayerB()       { return playerB; }

    public Player getCurrentPlayer() { return currentPlayer; }

    public int    getTotalMoves()    { return totalMoves; }

    public Instant getStartTime()    { return startTime; }

    public Instant getEndTime()      { return endTime; }

    public Player  getWinner()       { return winner; }

    public boolean isOver()          { return winner != null; }

    public String  getBoardName()    { return boardName; }

    public long getDurationSeconds() {
        if (endTime == null) return -1;
        return endTime.getEpochSecond() - startTime.getEpochSecond();
    }

    public Player getOpponentOf(Player p) {
        return (p == playerA) ? playerB : playerA;
    }
}
