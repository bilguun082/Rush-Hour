package org.example.rushhour.ui.gui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.example.rushhour.ai.RandomAiEngine;
import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.*;
import org.example.rushhour.repository.GameResultRepository;

import java.util.List;

/**
 * Controller connecting the visual {@link BoardCanvas} to the underlying domain model,
 * AI opponent engine, and database persistence layer.
 */
public class GuiGameSession extends VBox {

    private final BoardCanvas boardCanvas;
    private final GameResultRepository resultRepository;
    private final RandomAiEngine aiEngine;
    private final GameLogger logger;

    private GameState gameState;
    private final Label statusLabel;
    private final Label movesLabel;
    private final Label timerLabel;
    private final Label lastMoveLabel;

    private Timeline clockTimeline;
    private int elapsedSeconds = 0;
    private java.lang.Runnable onGameFinishedCallback = null;

    /**
     * Constructs a GuiGameSession for the provided board layout.
     *
     * @param initialBoard     board to play
     * @param boardName        descriptive level title
     * @param resultRepository database repository for saving match records
     */
    public GuiGameSession(Board initialBoard, String boardName, GameResultRepository resultRepository) {
        this.resultRepository = resultRepository;
        this.aiEngine = new RandomAiEngine();
        this.logger = GameLogger.getInstance();

        Player human = new Player("Human", Player.Type.HUMAN, 'A');
        Player machine = new Player("Machine (AI)", Player.Type.AI, 'B');
        this.gameState = new GameState(initialBoard, human, machine, boardName);

        this.boardCanvas = new BoardCanvas(initialBoard);

        // Header Labels
        this.statusLabel = new Label("Your Turn (Hero Car A)");
        this.statusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        this.statusLabel.setTextFill(Color.web("#4CAF50")); // Green for human

        this.movesLabel = new Label("Moves: 0");
        this.movesLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        this.movesLabel.setTextFill(Color.web("#E0E0E0"));

        this.timerLabel = new Label("Time: 00:00");
        this.timerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        this.timerLabel.setTextFill(Color.web("#B0B0D0"));

        this.lastMoveLabel = new Label("Make a move by clicking any car and clicking a green dot.");
        this.lastMoveLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        this.lastMoveLabel.setTextFill(Color.web("#A0A0B8"));

        setupLayout();
        setupMoveListener();
        startTimer();

        logger.gameStarted(boardName != null ? boardName : "GUI Match", human.getName(), machine.getName());
    }

    /**
     * Sets a callback executed when the game terminates.
     *
     * @param callback action to execute
     */
    public void setOnGameFinished(java.lang.Runnable callback) {
        this.onGameFinishedCallback = callback;
    }

    private void setupLayout() {
        setSpacing(14);
        setPadding(new Insets(16));
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #12121B;");

        // Top Status Bar
        HBox topBar = new HBox(30);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setStyle("-fx-background-color: #1E1E2E; -fx-background-radius: 12;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox statsBox = new HBox(20, movesLabel, timerLabel);
        statsBox.setAlignment(Pos.CENTER_RIGHT);

        topBar.getChildren().addAll(statusLabel, spacer, statsBox);

        // Controls bar at bottom
        HBox bottomBar = new HBox(15);
        bottomBar.setAlignment(Pos.CENTER);

        Button resetBtn = new Button("Restart Match");
        resetBtn.setStyle("-fx-background-color: #313244; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        resetBtn.setOnAction(e -> restartMatch());

        bottomBar.getChildren().addAll(lastMoveLabel, resetBtn);

        getChildren().addAll(topBar, boardCanvas, bottomBar);
    }

    private void setupMoveListener() {
        boardCanvas.setMoveListener(move -> {
            // Move was performed by Human
            gameState.switchTurn();
            movesLabel.setText("Moves: " + gameState.getTotalMoves());
            lastMoveLabel.setText("You moved " + move.vehicle().getId() + " by " + move.delta() + " step(s).");
            logger.movePlayed("Human", move.toString(), gameState.getTotalMoves());

            // Check if human won
            if (gameState.getBoard().isPlayerAWinner()) {
                handleGameOver(gameState.getPlayerA());
                return;
            }

            // Trigger AI Turn
            runMachineTurn();
        });
    }

    private void runMachineTurn() {
        // Update UI to show machine is thinking
        boardCanvas.setInteractive(false);
        statusLabel.setText("AI Thinking…");
        statusLabel.setTextFill(Color.web("#29B6F6")); // Blue for AI

        // Brief 600ms delay for natural visual feel
        PauseTransition pause = new PauseTransition(Duration.millis(600));
        pause.setOnFinished(e -> {
            List<Move> legalMoves = aiEngine.generateAllMoves(gameState.getBoard(), gameState.getPlayerB());
            if (legalMoves.isEmpty()) {
                lastMoveLabel.setText("AI has no legal moves (skipping turn).");
                gameState.switchTurn();
                statusLabel.setText("Your Turn (Hero Car A)");
                statusLabel.setTextFill(Color.web("#4CAF50"));
                boardCanvas.setInteractive(true);
                return;
            }

            Move aiMove = aiEngine.pickRandom(legalMoves);
            gameState.getBoard().applyMove(aiMove);
            gameState.switchTurn();

            movesLabel.setText("Moves: " + gameState.getTotalMoves());
            lastMoveLabel.setText("AI moved " + aiMove.vehicle().getId() + " by " + aiMove.delta() + " step(s).");
            logger.movePlayed("Machine (AI)", aiMove.toString(), gameState.getTotalMoves());

            boardCanvas.redraw();

            // Check if machine won
            if (gameState.getBoard().isPlayerBWinner()) {
                handleGameOver(gameState.getPlayerB());
                return;
            }

            // Return turn to Human
            statusLabel.setText("Your Turn (Hero Car A)");
            statusLabel.setTextFill(Color.web("#4CAF50"));
            boardCanvas.setInteractive(true);
        });
        pause.play();
    }

    private void handleGameOver(Player winner) {
        stopTimer();
        gameState.recordWin(winner);
        boardCanvas.setInteractive(false);

        resultRepository.saveResult(gameState);
        logger.gameEnded(winner.getName(), gameState.getTotalMoves(), gameState.getDurationSeconds());

        boolean isHumanWinner = winner.isHuman();
        statusLabel.setText(isHumanWinner ? "🎉 VICTORY! YOU WON! 🎉" : "GAME OVER - AI WON");
        statusLabel.setTextFill(isHumanWinner ? Color.web("#FFD700") : Color.web("#EF5350"));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Finished");
        alert.setHeaderText(isHumanWinner ? "🏆 Congratulations! You Won!" : "🤖 Machine Opponent Won!");
        alert.setContentText(String.format("Winner: %s\nTotal Moves: %d\nGame Duration: %ds\nSaved to Database: Yes",
                winner.getName(), gameState.getTotalMoves(), gameState.getDurationSeconds()));
        alert.show();

        if (onGameFinishedCallback != null) {
            onGameFinishedCallback.run();
        }
    }

    private void startTimer() {
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            elapsedSeconds++;
            int mins = elapsedSeconds / 60;
            int secs = elapsedSeconds % 60;
            timerLabel.setText(String.format("Time: %02d:%02d", mins, secs));
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    private void stopTimer() {
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
    }

    private void restartMatch() {
        stopTimer();
        elapsedSeconds = 0;
        // Reload fresh default or current board
        Board boardCopy = new Board(gameState.getBoard().getVehicles(), gameState.getBoard().getRows(), gameState.getBoard().getCols());
        boardCanvas.setBoard(boardCopy);
        boardCanvas.setInteractive(true);

        this.gameState = new GameState(boardCopy, gameState.getPlayerA(), gameState.getPlayerB(), gameState.getBoardName());
        movesLabel.setText("Moves: 0");
        timerLabel.setText("Time: 00:00");
        statusLabel.setText("Your Turn (Hero Car A)");
        statusLabel.setTextFill(Color.web("#4CAF50"));
        lastMoveLabel.setText("Match restarted.");
        startTimer();
    }

    /**
     * Cleans up running timelines when view is closed.
     */
    public void dispose() {
        stopTimer();
    }
}
