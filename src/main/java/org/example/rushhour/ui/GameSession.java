package org.example.rushhour.ui;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.Board;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.model.Player;
import org.example.rushhour.pattern.state.GameOverState;
import org.example.rushhour.pattern.state.GameTurnState;
import org.example.rushhour.pattern.state.HumanTurnState;
import org.example.rushhour.pattern.state.MachineTurnState;
import org.example.rushhour.pattern.state.TurnContext;
import org.example.rushhour.pattern.strategy.HumanConsoleStrategy;
import org.example.rushhour.repository.GameResultRepository;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Orchestrates a complete two-player Rush Hour game session between a Human and Machine player.
 */
public class GameSession implements TurnContext {

    /**
 * The runtime state of the current match.
 */
    private final GameState gameState;

    /**
 * Currently active turn state in the State pattern.
 */
    private GameTurnState currentState;

    /**
 * Renderer for displaying board states in the terminal.
 */
    private final BoardRenderer renderer;

    /**
 * Database repository for match history persistence.
 */
    private final GameResultRepository resultRepository;

    /**
 * Logger instance for match events.
 */
    private final GameLogger logger;

    /**
 * Input scanner for receiving user move commands.
 */
    private final Scanner scanner;

    /**
 * Output stream for displaying board and feedback.
 */
    private final PrintStream out;

    /**
 * Constructs a new GameSession with board, board title, input scanner, and output stream.
 * @param board            the initial Board configuration
 * @param boardName        display name of the board layout
 * @param resultRepository repository for database persistence
 * @param scanner          input scanner
 * @param out              output stream
 */
    public GameSession(Board board, String boardName, GameResultRepository resultRepository,
                       Scanner scanner, PrintStream out) {
        this.resultRepository = resultRepository;
        this.scanner = scanner;
        this.out = out;
        this.renderer = new BoardRenderer();
        this.logger = GameLogger.getInstance();

        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player machine = new Player("Machine (AI)", Player.Type.AI, 'B');
        this.gameState = new GameState(board, human, machine, boardName);

        // State Pattern Setup:
        HumanConsoleStrategy humanStrategy = new HumanConsoleStrategy(scanner);
        HumanTurnState humanState = new HumanTurnState(humanStrategy);
        MachineTurnState machineState = new MachineTurnState();

        // Connect reciprocal states
        humanState.setMachineTurnState(machineState);
        machineState.setHumanTurnState(humanState);

        // Human moves first
        this.currentState = humanState;
    }

    /**
 * Executes the main game loop until a winner is determined or the user quits.
 */
    public void play() {
        out.println("\n=======================================================");
        out.println("              RUSH HOUR: 2-PLAYER MATCH                ");
        out.println("=======================================================");
        out.println("  Player 1: Human (Hero Car A) -> Exit RIGHT margin");
        out.println("  Player 2: Machine (Hero Car B) -> Exit LEFT margin");
        out.println("=======================================================\n");

        logger.gameStarted(
                gameState.getBoardName() != null ? gameState.getBoardName() : "default",
                gameState.getPlayerA().getName(),
                gameState.getPlayerB().getName()
        );

        while (!gameState.isOver()) {
            GameTurnState previousState = currentState;
            currentState.handleTurn(gameState, this);

            // If state didn't change and game didn't terminate, user chose to quit
            if (currentState == previousState && !gameState.isOver()) {
                out.println("\nGame terminated by user.");
                logger.info("Game aborted early by user.");
                break;
            }
        }
    }

    /**
 * Transitions to the new game turn state.
 * @param nextState the next GameTurnState
 */
    @Override
    public void setState(GameTurnState nextState) {
        this.currentState = nextState;
    }

    /**
 * Callback triggered when a move is successfully applied to the board.
 * @param move  the applied Move
 * @param state updated game state
 */
    @Override
    public void onMovePlayed(Move move, GameState state) {
        // Output confirmation and refresh board
        out.println("\n✓ " + move);
        showBoard(state);
    }

    /**
 * Callback triggered when the terminal win condition is met.
 * @param state final game state with winner recorded
 */
    @Override
    public void onGameOver(GameState state) {
        out.println("\n*******************************************************");
        out.println("🎉 GAME OVER! Winner: " + state.getWinner().getName() + " 🎉");
        out.println("Total moves: " + state.getTotalMoves() + " | Duration: " + state.getDurationSeconds() + "s");
        out.println("*******************************************************\n");

        resultRepository.saveResult(state);
        logger.gameEnded(state.getWinner().getName(), state.getTotalMoves(), state.getDurationSeconds());
    }

    /**
 * Displays the current board state and header status.
 * @param state the game state
 */
    @Override
    public void showBoard(GameState state) {
        out.println("\n--- [" + currentState.getStatusLabel() + "] Turn " + (state.getTotalMoves() + 1) + " ---");
        renderer.render(state.getBoard(), out);
    }

    /**
 * Displays an informational message to the console.
 * @param message the text to display
 */
    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    /**
 * Displays an error message to the console.
 * @param message error text
 */
    @Override
    public void showError(String message) {
        out.println("⚠ " + message);
    }

    /**
 * Reads a command line from the console input stream.
 * @param prompt prompt message to display
 * @return trimmed input line, or null on end of stream
 */
    @Override
    public String readCommand(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    /**
 * Returns the underlying GameState for testing purposes.
 * @return active game state
 */
    public GameState getGameState() {
        return gameState;
    }
}
