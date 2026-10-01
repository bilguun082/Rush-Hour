package org.example.rushhour.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX application entry point for the Rush Hour game.
 *
 * <p>Wiring order:
 * <ol>
 *   <li>Create the UI components ({@link BoardView}, {@link StatusBar}).</li>
 *   <li>Create the {@link GameController} — injects the UI references.</li>
 *   <li>Build the full scene via {@link GameSceneBuilder}.</li>
 *   <li>Start the first game automatically.</li>
 * </ol>
 */
public class RushHourApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // --- UI components ---
        BoardView  boardView  = new BoardView();
        StatusBar  statusBar  = new StatusBar();

        // --- Controller (wires model + patterns + UI) ---
        GameController controller = new GameController(boardView, statusBar);

        // --- Scene graph ---
        GameSceneBuilder builder = new GameSceneBuilder(boardView, statusBar, controller);
        VBox root = builder.buildRoot();

        Scene scene = new Scene(root);
        scene.setFill(javafx.scene.paint.Color.web("#1a1a2e"));

        primaryStage.setTitle("Rush Hour — Two Player Edition");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(e -> controller.shutdown());
        primaryStage.show();

        // --- Auto-start the first game ---
        controller.startNewGame();
    }

    /** Main method — needed for non-module JavaFX launch via fat JAR. */
    public static void main(String[] args) {
        launch(args);
    }
}
