package org.example.rushhour;

import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.DefaultBoardLoader;
import org.example.rushhour.pattern.state.*;
import org.example.rushhour.pattern.strategy.HumanConsoleStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for the State pattern turn sequencing and GameState transitions.
 */
class TurnAndStateTest {

    private GameState        gameState;
    private HumanTurnState   humanTurnState;
    private MachineTurnState machineTurnState;

    private final AtomicReference<GameTurnState> lastState   = new AtomicReference<>();
    private final AtomicReference<Move>          lastMove    = new AtomicReference<>();
    private final AtomicReference<GameState>     gameOverRef = new AtomicReference<>();
    private final Queue<String>                  inputQueue  = new ArrayDeque<>();

    private TurnContext testContext;

    @BeforeEach
    void setUp() {
        Board board = new DefaultBoardLoader().load();
        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player ai    = new Player("AI",    Player.Type.AI,    'B');
        gameState    = new GameState(board, human, ai);

        HumanConsoleStrategy consoleStrategy = new HumanConsoleStrategy(new Scanner(""));
        humanTurnState   = new HumanTurnState(consoleStrategy);
        machineTurnState = new MachineTurnState();

        humanTurnState.setMachineTurnState(machineTurnState);
        machineTurnState.setHumanTurnState(humanTurnState);

        inputQueue.clear();
        lastState.set(null);
        lastMove.set(null);
        gameOverRef.set(null);

        testContext = new TurnContext() {
            @Override public void setState(GameTurnState next) { lastState.set(next); }
            @Override public void onMovePlayed(Move m, GameState s) { lastMove.set(m); }
            @Override public void onGameOver(GameState s) { gameOverRef.set(s); }
            @Override public void showBoard(GameState s) { }
            @Override public void showMessage(String m) { }
            @Override public void showError(String m) { }
            @Override public String readCommand(String prompt) {
                return inputQueue.poll();
            }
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
    void turnSwitchesToMachineStateAfterValidHumanMove() {
        // Car C is at row 0, cols 0-1, length 2, horizontal. Moving right by 1 is valid.
        inputQueue.add("C right 1");

        humanTurnState.handleTurn(gameState, testContext);

        assertThat(lastState.get()).isInstanceOf(MachineTurnState.class);
        assertThat(lastMove.get()).isNotNull();
        assertThat(lastMove.get().vehicle().getId()).isEqualTo('C');
        assertThat(lastMove.get().delta()).isEqualTo(1);
        assertThat(gameState.getTotalMoves()).isEqualTo(1);
    }

    // =========================================================
    // Invalid move rejected without turn switch
    // =========================================================

    @Test
    void invalidMoveIsRejectedWithoutTurnSwitch() {
        // First command is invalid: moving Car C left by 1 (blocked by left boundary)
        // Followed by "quit" to exit turn loop
        inputQueue.add("C left 1");
        inputQueue.add("quit");

        humanTurnState.handleTurn(gameState, testContext);

        // Turn should not have switched to Machine
        assertThat(lastState.get()).isNull();
        assertThat(lastMove.get()).isNull();
        assertThat(gameState.getTotalMoves()).isEqualTo(0);
    }

    // =========================================================
    // Machine turn executes valid move and switches back to Human
    // =========================================================

    @Test
    void machineTurnExecutesAndSwitchesBackToHuman() {
        // Set state to Machine's turn
        gameState.switchTurn();
        assertThat(gameState.getCurrentPlayer().isAI()).isTrue();

        machineTurnState.handleTurn(gameState, testContext);

        assertThat(lastState.get()).isInstanceOf(HumanTurnState.class);
        assertThat(lastMove.get()).isNotNull();
        assertThat(gameState.getCurrentPlayer().isHuman()).isTrue();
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
    // Win detection transitions to GameOverState
    // =========================================================

    @Test
    void humanWinTransitionsToGameOverState() {
        // Place car A on row 1, head at col 10 (tail at col 11). Exit is at col 12.
        Vehicle carA = new Vehicle('A', new Position(1, 10), 2, Orientation.HORIZONTAL, true);
        Board winBoard = new Board(List.of(carA), 6, 12);

        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player ai    = new Player("AI",    Player.Type.AI,    'B');
        GameState winState = new GameState(winBoard, human, ai);

        inputQueue.add("A right 1");

        humanTurnState.handleTurn(winState, testContext);

        assertThat(lastState.get()).isInstanceOf(GameOverState.class);
        assertThat(gameOverRef.get()).isNotNull();
        assertThat(gameOverRef.get().getWinner().getName()).isEqualTo("Human");
        assertThat(winBoard.isPlayerAWinner()).isTrue();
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
