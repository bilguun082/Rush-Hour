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

// Orchestrates a complete two-player Rush Hour game session between a Human and Machine player.
public class GameSession implements TurnContext {

    // The runtime state of the current match.
    private final GameState gameState;
    private GameTurnState currentState;
    private final BoardRenderer renderer;
    private final GameResultRepository resultRepository;
    private final GameLogger logger;
    private final Scanner scanner;
    private final PrintStream out;

    // Constructs a new GameSession with board, board title, input scanner, and output stream.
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

    // Executes the main game loop until a winner is determined or the user quits.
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

    // Transitions to the new game turn state.
    @Override
    public void setState(GameTurnState nextState) {
        this.currentState = nextState;
    }

    // Callback triggered when a move is successfully applied to the board.
    @Override
    public void onMovePlayed(Move move, GameState state) {
        // Output confirmation and refresh board
        out.println("\n✓ " + move);
        showBoard(state);
    }

    // Callback triggered when the terminal win condition is met.
    @Override
    public void onGameOver(GameState state) {
        out.println("\n*******************************************************");
        out.println("🎉 GAME OVER! Winner: " + state.getWinner().getName() + " 🎉");
        out.println("Total moves: " + state.getTotalMoves() + " | Duration: " + state.getDurationSeconds() + "s");
        out.println("*******************************************************\n");

        resultRepository.saveResult(state);
        logger.gameEnded(state.getWinner().getName(), state.getTotalMoves(), state.getDurationSeconds());
    }

    // Displays the current board state and header status.
    @Override
    public void showBoard(GameState state) {
        out.println("\n--- [" + currentState.getStatusLabel() + "] Turn " + (state.getTotalMoves() + 1) + " ---");
        renderer.render(state.getBoard(), out);
    }

    // Displays an informational message to the console.
    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    // Displays an error message to the console.
    @Override
    public void showError(String message) {
        out.println("⚠ " + message);
    }

    // Reads a command line from the console input stream.
    @Override
    public String readCommand(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    // Returns the underlying GameState for testing purposes.
    public GameState getGameState() {
        return gameState;
    }
}
