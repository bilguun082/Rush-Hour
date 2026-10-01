package org.example.rushhour;

import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.DefaultBoardLoader;
import org.example.rushhour.pattern.state.*;
import org.example.rushhour.pattern.strategy.HumanInputStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for the State pattern turn sequencing and GameState transitions.
 *
 * <p>Because HumanTurnState blocks on the real strategy queue, we feed moves
 * directly via {@link HumanInputStrategy#submitMove} from a helper thread,
 * and record callbacks through a test-double {@link TurnContext}.
 */
class TurnAndStateTest {

    private GameState          gameState;
    private HumanInputStrategy humanStrategy;
    private HumanTurnState     humanTurnState;
    private MachineTurnState   machineTurnState;

    // Test-double TurnContext that records state transitions
    private final AtomicReference<GameTurnState> lastState   = new AtomicReference<>();
    private final AtomicReference<Move>          lastMove    = new AtomicReference<>();
    private final AtomicReference<GameState>     gameOverRef = new AtomicReference<>();

    private TurnContext testContext;

    @BeforeEach
    void setUp() {
        Board board = new DefaultBoardLoader().load();
        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player ai    = new Player("AI",    Player.Type.AI,    'B');
        gameState    = new GameState(board, human, ai);

        humanStrategy    = new HumanInputStrategy();
        humanTurnState   = new HumanTurnState(humanStrategy);
        machineTurnState = new MachineTurnState(humanTurnState);
        humanTurnState.setMachineTurnState(machineTurnState);

        testContext = new TurnContext() {
            @Override public void setState(GameTurnState next) { lastState.set(next); }
            @Override public void onMovePlayed(Move m, GameState s) { lastMove.set(m); }
            @Override public void onGameOver(GameState s) { gameOverRef.set(s); }
        };
    }

    // =========================================================
    // Human player starts first
    // =========================================================

    @Test
    void humanPlayerIsCurrentAtGameStart() {
        assertThat(gameState.getCurrentPlayer().isHuman()).isTrue();
        assertThat(gameState.getCurrentPlayer().getName()).isEqualTo("Human");
    }

    // =========================================================
    // Turn switches after valid human move
    // =========================================================

    @Test
    void turnSwitchesToMachineStateAfterValidHumanMove() throws InterruptedException {
        // Car 'C' is at row 0, cols 0-1. Moving right by 1 is valid.
        Vehicle carC = gameState.getBoard().getVehicleById('C').orElseThrow();

        Thread t = new Thread(() -> humanTurnState.handleTurn(gameState, testContext));
        t.setDaemon(true);
        t.start();

        Thread.sleep(50);
        humanStrategy.submitMove(new Move(carC, +1));
        t.join(2000);

        assertThat(lastState.get()).isInstanceOf(MachineTurnState.class);
        assertThat(lastMove.get()).isNotNull();
        assertThat(lastMove.get().vehicle().getId()).isEqualTo('C');
    }

    // =========================================================
    // Invalid move is silently dropped — no turn switch
    // =========================================================

    @Test
    void invalidMoveIsRejectedWithoutTurnSwitch() throws InterruptedException {
        // Car 'C' at col 0 — cannot move left (head would be at col -1).
        // We submit the invalid move first; handleTurn should discard it and return
        // (it does NOT block waiting for a second move — it returns immediately).
        Vehicle carC = gameState.getBoard().getVehicleById('C').orElseThrow();

        // Pre-load an invalid move into the queue
        humanStrategy.submitMove(new Move(carC, -1));

        humanTurnState.handleTurn(gameState, testContext); // synchronous; returns quickly

        // No state transition should have happened
        assertThat(lastState.get()).isNull();
        assertThat(lastMove.get()).isNull();
    }

    // =========================================================
    // GameOverState blocks all moves
    // =========================================================

    @Test
    void gameOverStateIsANoOp() {
        GameOverState gameOver = new GameOverState();

        assertThatCode(() -> gameOver.handleTurn(gameState, testContext))
                .doesNotThrowAnyException();

        assertThat(lastState.get()).isNull();
        assertThat(gameOverRef.get()).isNull();
    }

    // =========================================================
    // Win detection → GameOverState
    // =========================================================

    @Test
    void humanWinTransitionsToGameOverState() throws InterruptedException {
        // Place car A so one right step causes it to exit
        Vehicle carA = new Vehicle('A', new Position(Board.EXIT_ROW, 10), 2,
                Orientation.HORIZONTAL, true);
        Board winBoard = new Board(java.util.List.of(carA));

        Player human  = new Player("Human", Player.Type.HUMAN, 'A');
        Player ai     = new Player("AI",    Player.Type.AI,    'B');
        GameState win = new GameState(winBoard, human, ai);

        HumanInputStrategy strat = new HumanInputStrategy();
        HumanTurnState     hts   = new HumanTurnState(strat);
        MachineTurnState   mts   = new MachineTurnState(hts);
        hts.setMachineTurnState(mts);

        Thread t = new Thread(() -> hts.handleTurn(win, testContext));
        t.setDaemon(true);
        t.start();

        Thread.sleep(50);
        strat.submitMove(new Move(carA, +1));
        t.join(2000);

        assertThat(lastState.get()).isInstanceOf(GameOverState.class);
        assertThat(gameOverRef.get()).isNotNull();
        assertThat(gameOverRef.get().getWinner().getName()).isEqualTo("Human");
    }

    // =========================================================
    // Move counter increments
    // =========================================================

    @Test
    void moveCounterIncrementsOnSwitchTurn() {
        assertThat(gameState.getTotalMoves()).isEqualTo(0);
        gameState.switchTurn();
        assertThat(gameState.getTotalMoves()).isEqualTo(1);
        gameState.switchTurn();
        assertThat(gameState.getTotalMoves()).isEqualTo(2);
    }
}
