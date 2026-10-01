package org.example.rushhour.ui;

import javafx.application.Platform;
import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.BoardLoaderFactory;
import org.example.rushhour.pattern.state.*;
import org.example.rushhour.pattern.strategy.HumanInputStrategy;
import org.example.rushhour.repository.GameResultRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Game Controller — the nerve centre that wires model, patterns, and UI together.
 *
 * <h3>Design Patterns used here</h3>
 * <ul>
 *   <li><b>Factory</b>: uses {@link BoardLoaderFactory} to obtain a {@link Board}.</li>
 *   <li><b>State</b>: holds the active {@link GameTurnState} and delegates all
 *       turn logic through it.</li>
 *   <li><b>Strategy</b>: the {@link HumanInputStrategy} queue is created here and
 *       passed into {@link HumanTurnState}.</li>
 * </ul>
 *
 * <p>Implements {@link TurnContext} so that state objects can request transitions
 * and fire UI callbacks without depending on the concrete controller class.
 */
public class GameController implements TurnContext {

    // -------------------------------------------------------------------------
    // Dependencies
    // -------------------------------------------------------------------------
    private final BoardView            boardView;
    private final StatusBar            statusBar;
    private final GameResultRepository repository = new GameResultRepository();

    // -------------------------------------------------------------------------
    // Game state
    // -------------------------------------------------------------------------
    private GameState     gameState;
    private GameTurnState currentTurnState;
    private HumanTurnState humanTurnState;

    // -------------------------------------------------------------------------
    // Threading
    // -------------------------------------------------------------------------
    /** A single-thread executor runs the game loop off the FX thread. */
    private final ExecutorService gameLoopExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "game-loop");
        t.setDaemon(true);
        return t;
    });

    // -------------------------------------------------------------------------
    // Construction
    // -------------------------------------------------------------------------
    public GameController(BoardView boardView, StatusBar statusBar) {
        this.boardView = boardView;
        this.statusBar = statusBar;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Starts a fresh game. */
    public void startNewGame() {
        // Interrupt any running game loop
        gameLoopExecutor.submit(() -> {}); // no-op flushes pending tasks

        // Factory Pattern — load board
        Board board = BoardLoaderFactory.create().load();

        Player human = new Player("Player 1", Player.Type.HUMAN, 'A');
        Player ai    = new Player("AI",       Player.Type.AI,    'B');
        gameState = new GameState(board, human, ai);

        // Strategy Pattern — create the human input channel
        HumanInputStrategy strategy = new HumanInputStrategy();

        // State Pattern — create state objects and cross-link them
        humanTurnState = new HumanTurnState(strategy);
        MachineTurnState machineTurnState = new MachineTurnState(humanTurnState);
        humanTurnState.setMachineTurnState(machineTurnState);   // setter injection

        currentTurnState = humanTurnState;

        // Render initial board on FX thread
        Platform.runLater(() -> {
            boardView.render(board);
            statusBar.setStatus(currentTurnState.getStatusLabel());
            statusBar.setTurnLabel("Turn: Player 1");
        });

        // Start game loop on background thread
        gameLoopExecutor.submit(this::runGameLoop);
    }

    /** Called by the UI when the human player confirms a move. */
    public void submitHumanMove(Move move) {
        if (humanTurnState != null) {
            humanTurnState.getInputStrategy().submitMove(move);
        }
    }

    // -------------------------------------------------------------------------
    // Game loop
    // -------------------------------------------------------------------------

    /**
     * Runs in a background thread.
     * Delegates each turn to the current state object (State pattern).
     */
    private void runGameLoop() {
        while (!gameState.isOver()) {
            currentTurnState.handleTurn(gameState, this);
        }
    }

    // -------------------------------------------------------------------------
    // TurnContext callbacks (called from game-loop thread)
    // -------------------------------------------------------------------------

    @Override
    public void setState(GameTurnState nextState) {
        currentTurnState = nextState;
        Platform.runLater(() -> statusBar.setStatus(currentTurnState.getStatusLabel()));
    }

    @Override
    public void onMovePlayed(Move move, GameState state) {
        Platform.runLater(() -> {
            boardView.render(state.getBoard());
            boardView.animateLastMove(move);
            statusBar.setMoveLog("Last: " + move);
            if (!state.isOver()) {
                statusBar.setTurnLabel("Turn: " + state.getCurrentPlayer().getName());
            }
        });
    }

    @Override
    public void onGameOver(GameState state) {
        // Persist result in H2 (runs on game-loop thread — that's fine for JDBC)
        repository.saveResult(state);

        String winner = state.getWinner() != null ? state.getWinner().getName() : "Nobody";
        Platform.runLater(() -> {
            boardView.highlightWinner(state.getBoard(), state.getWinner());
            statusBar.setStatus("🏆 " + winner + " wins! (" + state.getTotalMoves() + " moves)");
            statusBar.setTurnLabel("");
        });
    }

    // -------------------------------------------------------------------------
    // Shutdown
    // -------------------------------------------------------------------------
    public void shutdown() {
        gameLoopExecutor.shutdownNow();
        org.example.rushhour.repository.DatabaseManager.close();
    }

    public GameState getGameState() { return gameState; }
}
