package org.example.rushhour.ui.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.rushhour.model.Board;
import org.example.rushhour.pattern.factory.BoardLoaderFactory;
import org.example.rushhour.repository.BoardRepository;
import org.example.rushhour.repository.DatabaseManager;
import org.example.rushhour.repository.GameResultRepository;

import java.util.List;
import java.util.Optional;

/**
 * Main JavaFX GUI Application for Two-Player Rush Hour and Board Editor.
 */
public class RushHourApp extends Application {

    private final GameResultRepository resultRepository = new GameResultRepository();
    private final BoardRepository boardRepository = new BoardRepository();

    private BorderPane rootLayout;
    private GuiGameSession activeGameSession;
    private BoardEditorPane boardEditorPane;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Rush Hour — Two-Player NxM Edition");

        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: #12121B;");

        // Top Navigation Bar
        HBox navBar = buildNavigationBar();
        rootLayout.setTop(navBar);

        // Start with Quick Play by default
        startQuickPlay();

        Scene scene = new Scene(rootLayout, 1080, 720);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        primaryStage.setOnCloseRequest(e -> {
            if (activeGameSession != null) {
                activeGameSession.dispose();
            }
            DatabaseManager.close();
        });

        primaryStage.show();
    }

    private HBox buildNavigationBar() {
        HBox nav = new HBox(16);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(12, 20, 12, 20));
        nav.setStyle("-fx-background-color: #1E1E2E; -fx-border-color: #2D2D3F; -fx-border-width: 0 0 1 0;");

        Label appTitle = new Label("🚗 RUSH HOUR 2P");
        appTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.web("#FF5252"));

        Button playBtn = createNavButton("🎮 Quick Play (6x12)");
        playBtn.setOnAction(e -> startQuickPlay());

        Button editorBtn = createNavButton("✏️ Board Editor");
        editorBtn.setOnAction(e -> openBoardEditor());

        Button loadDbBtn = createNavButton("📂 Play Saved Board");
        loadDbBtn.setOnAction(e -> openLoadBoardDialog());

        Button historyBtn = createNavButton("📊 Match History");
        historyBtn.setOnAction(e -> new HistoryDialog(resultRepository).show());

        Button helpBtn = createNavButton("📖 Rules & Help");
        helpBtn.setOnAction(e -> showRulesDialog());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label techBadge = new Label("H2 SQL • Strategy • State • Factory");
        techBadge.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        techBadge.setTextFill(Color.web("#7A7A9E"));

        nav.getChildren().addAll(appTitle, new Separator(), playBtn, editorBtn, loadDbBtn, historyBtn, helpBtn, spacer, techBadge);
        return nav;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #28283D; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 12;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #3949AB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 12;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #28283D; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 12;"));
        return btn;
    }

    private void startQuickPlay() {
        if (activeGameSession != null) {
            activeGameSession.dispose();
        }
        Board board = BoardLoaderFactory.create().load();
        activeGameSession = new GuiGameSession(board, "default", resultRepository);
        rootLayout.setCenter(activeGameSession);
    }

    private void openBoardEditor() {
        if (activeGameSession != null) {
            activeGameSession.dispose();
            activeGameSession = null;
        }
        boardEditorPane = new BoardEditorPane(boardRepository);
        boardEditorPane.setOnPlayLayoutListener(board -> {
            // Start game with the edited board
            activeGameSession = new GuiGameSession(board, "custom_layout", resultRepository);
            rootLayout.setCenter(activeGameSession);
        });
        rootLayout.setCenter(boardEditorPane);
    }

    private void openLoadBoardDialog() {
        List<String> names = boardRepository.listBoardNames();
        if (names.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "No custom boards saved in database yet. Open the Board Editor to create and save one!");
            alert.show();
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(names.get(0), names);
        dialog.setTitle("Play Saved Board");
        dialog.setHeaderText("Choose a board saved in the H2 Database");
        dialog.setContentText("Select board:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Board loaded = boardRepository.loadBoard(name);
            if (loaded != null) {
                if (activeGameSession != null) {
                    activeGameSession.dispose();
                }
                activeGameSession = new GuiGameSession(loaded, name, resultRepository);
                rootLayout.setCenter(activeGameSession);
            }
        });
    }

    private void showRulesDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Two-Player Rush Hour Rules");
        alert.setHeaderText("How to Play Two-Player Rush Hour");
        alert.setContentText("""
                1. Players:
                   - Human controls Hero Car A (Red) -> Aiming for the RIGHT margin exit (EXIT A).
                   - Machine AI controls Hero Car B (Blue) -> Aiming for the LEFT margin exit (EXIT B).
                   - Human player always makes the first move.
                
                2. Sliding Rules:
                   - Any vehicle (Hero cars or neutral obstacles) can be moved along its fixed axis.
                   - Long slides are allowed: slide across any number of empty contiguous cells in a single turn!
                   - Vehicles cannot jump over each other or rotate.
                
                3. Controls:
                   - Click any vehicle to select it.
                   - Translucent green dots highlight all legal destination squares.
                   - Click a green dot (or drag the car) to slide it!
                
                4. Win Condition:
                   - The game ends as soon as a player slides their Hero Car out of the board through its exit!
                """);
        alert.show();
    }
}
