package org.example.rushhour.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import org.example.rushhour.model.*;
import org.example.rushhour.repository.GameResultRepository;

import java.util.List;

/**
 * Builds and wires the complete JavaFX scene graph.
 *
 * <h3>UI Layout</h3>
 * <pre>
 * VBox (root)
 * ├── MenuBar
 * ├── HBox
 * │   ├── BoardView  (Canvas)
 * │   └── VBox (side panel)
 * │       ├── Controls (move buttons)
 * │       └── Leaderboard
 * └── StatusBar
 * </pre>
 *
 * <h3>Interaction model</h3>
 * <ol>
 *   <li>Click a vehicle on the board → it becomes "selected".</li>
 *   <li>Use arrow buttons or keyboard to specify direction and delta (1–3).</li>
 *   <li>Press "Move" → builds a {@link Move} and passes it to {@link GameController#submitHumanMove}.</li>
 * </ol>
 */
public class GameSceneBuilder {

    private final BoardView      boardView;
    private final StatusBar      statusBar;
    private final GameController controller;
    private final GameResultRepository repository = new GameResultRepository();

    // Side-panel controls
    private final Spinner<Integer> deltaSpinner = new Spinner<>(1, Board.COLS - 1, 1);
    private final Label selectedLabel = new Label("None selected");

    public GameSceneBuilder(BoardView boardView, StatusBar statusBar, GameController controller) {
        this.boardView  = boardView;
        this.statusBar  = statusBar;
        this.controller = controller;
    }

    public VBox buildRoot() {
        VBox root = new VBox();
        root.setStyle("-fx-background-color: #1a1a2e;");

        root.getChildren().addAll(
                buildMenuBar(),
                buildMainArea(),
                statusBar
        );

        return root;
    }

    // -------------------------------------------------------------------------
    // Menu bar
    // -------------------------------------------------------------------------

    private MenuBar buildMenuBar() {
        MenuBar bar = new MenuBar();
        bar.setStyle("-fx-background-color: #0f3460; -fx-text-fill: white;");

        Menu gameMenu = new Menu("Game");

        MenuItem newGame = new MenuItem("New Game");
        newGame.setOnAction(e -> controller.startNewGame());

        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> {
            controller.shutdown();
            javafx.application.Platform.exit();
        });

        gameMenu.getItems().addAll(newGame, new SeparatorMenuItem(), exit);

        Menu helpMenu = new Menu("Help");
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> showAbout());
        helpMenu.getItems().add(about);

        bar.getMenus().addAll(gameMenu, helpMenu);
        return bar;
    }

    // -------------------------------------------------------------------------
    // Main area
    // -------------------------------------------------------------------------

    private HBox buildMainArea() {
        HBox area = new HBox(16);
        area.setPadding(new Insets(12));
        area.setAlignment(Pos.TOP_LEFT);

        setupBoardInteraction();

        area.getChildren().addAll(boardView, buildSidePanel());
        return area;
    }

    // -------------------------------------------------------------------------
    // Board mouse interaction
    // -------------------------------------------------------------------------

    private void setupBoardInteraction() {
        boardView.setOnMouseClicked(this::handleBoardClick);
    }

    private void handleBoardClick(MouseEvent evt) {
        Vehicle v = boardView.getVehicleAt(evt.getX(), evt.getY());
        if (v != null) {
            boardView.setSelected(v);
            selectedLabel.setText("Selected: " + v.getId()
                    + " (" + v.getOrientation().name().toLowerCase() + ")");
        }
    }

    // -------------------------------------------------------------------------
    // Side panel
    // -------------------------------------------------------------------------

    private VBox buildSidePanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(4));
        panel.setPrefWidth(220);
        panel.setStyle("-fx-background-color: #16213e; -fx-background-radius: 8; -fx-padding: 12;");

        panel.getChildren().addAll(
                sectionLabel("Controls"),
                selectedLabel,
                buildDeltaRow(),
                buildDirectionButtons(),
                new Separator(),
                sectionLabel("History"),
                buildLeaderboard()
        );

        selectedLabel.setTextFill(Color.LIGHTGRAY);
        selectedLabel.setFont(Font.font("Arial", 13));

        return panel;
    }

    private Node buildDeltaRow() {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label("Steps:");
        lbl.setTextFill(Color.LIGHTGRAY);
        deltaSpinner.setStyle("-fx-pref-width: 70;");
        row.getChildren().addAll(lbl, deltaSpinner);
        return row;
    }

    private Node buildDirectionButtons() {
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);

        Button up    = moveBtn("▲", 0, -1);
        Button down  = moveBtn("▼", 0, +1);
        Button left  = moveBtn("◄", -1, 0);
        Button right = moveBtn("►", +1, 0);

        grid.add(up,    1, 0);
        grid.add(left,  0, 1);
        grid.add(right, 2, 1);
        grid.add(down,  1, 2);

        return grid;
    }

    /**
     * Creates a directional move button.
     *
     * @param label   Arrow symbol
     * @param hSign   +1 for right/down, -1 for left/up (horizontal component)
     * @param vSign   +1 for down, -1 for up, 0 for horizontal (vertical component)
     */
    private Button moveBtn(String label, int hSign, int vSign) {
        Button btn = new Button(label);
        btn.setStyle("-fx-background-color: #0f3460; -fx-text-fill: white; "
                + "-fx-font-size: 16; -fx-pref-width: 48; -fx-pref-height: 40;");
        btn.setOnAction(e -> submitSelectedVehicleMove(hSign, vSign));
        return btn;
    }

    private void submitSelectedVehicleMove(int hSign, int vSign) {
        Vehicle selected = boardView.getSelected();
        if (selected == null) {
            statusBar.setStatus("⚠ Select a vehicle first");
            return;
        }

        int steps = deltaSpinner.getValue();
        int delta;

        if (selected.getOrientation() == Orientation.HORIZONTAL) {
            if (hSign == 0) { statusBar.setStatus("⚠ That vehicle moves horizontally"); return; }
            delta = hSign * steps;
        } else {
            if (vSign == 0) { statusBar.setStatus("⚠ That vehicle moves vertically"); return; }
            delta = vSign * steps;
        }

        GameState state = controller.getGameState();
        if (state == null || state.isOver()) return;

        // Validate on UI thread before submitting (prevents bad moves from reaching the queue)
        if (!state.getBoard().canMove(selected, delta)) {
            statusBar.setStatus("⚠ Illegal move — path is blocked!");
            return;
        }

        // Resolve the vehicle reference from the live board (selected may be stale)
        Vehicle live = state.getBoard().getVehicleById(selected.getId()).orElse(selected);
        controller.submitHumanMove(new Move(live, delta));
        boardView.setSelected(null);
        selectedLabel.setText("None selected");
    }

    // -------------------------------------------------------------------------
    // Leaderboard
    // -------------------------------------------------------------------------

    private Node buildLeaderboard() {
        VBox box = new VBox(4);
        List<GameResultRepository.GameResult> results = repository.getRecentGames(5);
        if (results.isEmpty()) {
            Label empty = new Label("No games yet");
            empty.setTextFill(Color.GRAY);
            box.getChildren().add(empty);
        } else {
            for (GameResultRepository.GameResult r : results) {
                Label lbl = new Label(r.toString());
                lbl.setTextFill(Color.LIGHTGRAY);
                lbl.setFont(Font.font("Monospaced", 11));
                lbl.setWrapText(true);
                box.getChildren().add(lbl);
            }
        }
        return box;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Label sectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lbl.setTextFill(Color.web("#e94560"));
        return lbl;
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Rush Hour");
        alert.setHeaderText("Rush Hour — Two-Player Edition");
        alert.setContentText("""
                Car A (red) — You. Reach the RIGHT exit.
                Car B (purple) — AI. Reach the LEFT exit.
                
                Click a vehicle, set steps, then press a direction arrow.
                
                Design patterns: Strategy · Factory · State
                Persistence: H2 embedded database
                """);
        alert.showAndWait();
    }
}
