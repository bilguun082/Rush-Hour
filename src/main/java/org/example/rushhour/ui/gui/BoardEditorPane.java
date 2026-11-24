package org.example.rushhour.ui.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.BoardLoaderFactory;
import org.example.rushhour.repository.BoardRepository;
import org.example.rushhour.ui.CoordinateParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Interactive JavaFX graphical board editor for creating, modifying, validating,
 * and saving two-player Rush Hour boards directly to the embedded relational database.
 */
public class BoardEditorPane extends BorderPane {

    private final BoardRepository boardRepository;
    private final BoardCanvas boardCanvas;
    private Board currentBoard;

    private final TextField idField;
    private final TextField coordField;
    private final ToggleGroup orientGroup;
    private final ToggleGroup lengthGroup;
    private final Label validationStatusLabel;

    private Consumer<Board> onPlayLayoutListener = null;

    /**
     * Constructs the BoardEditorPane.
     *
     * @param boardRepository repository for database persistence
     */
    public BoardEditorPane(BoardRepository boardRepository) {
        this.boardRepository = boardRepository;
        this.currentBoard = BoardLoaderFactory.createDefault().load();
        this.boardCanvas = new BoardCanvas(currentBoard);

        this.idField = new TextField("C");
        this.idField.setPrefWidth(60);

        this.coordField = new TextField("c3");
        this.coordField.setPrefWidth(70);

        this.orientGroup = new ToggleGroup();
        this.lengthGroup = new ToggleGroup();

        this.validationStatusLabel = new Label("Ready to edit.");
        this.validationStatusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        this.validationStatusLabel.setTextFill(Color.web("#B0B0D0"));

        setupLayout();
        setupCanvasInteractions();
    }

    /**
     * Sets a callback triggered when the user clicks "Play This Layout".
     *
     * @param listener consumer receiving the validated board to play
     */
    public void setOnPlayLayoutListener(Consumer<Board> listener) {
        this.onPlayLayoutListener = listener;
    }

    private void setupLayout() {
        setStyle("-fx-background-color: #12121B;");

        // Center: Board Canvas inside ScrollPane
        ScrollPane scrollPane = new ScrollPane(boardCanvas);
        scrollPane.setStyle("-fx-background: #12121B; -fx-background-color: transparent;");
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        setCenter(scrollPane);

        // Right: Control Sidebar
        VBox sidebar = new VBox(16);
        sidebar.setPrefWidth(320);
        sidebar.setPadding(new Insets(18));
        sidebar.setStyle("-fx-background-color: #1E1E2E; -fx-border-color: #2D2D3F; -fx-border-width: 0 0 0 1;");

        Label title = new Label("Board Editor Controls");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        // Section 1: Dimensions
        TitledPane dimPane = buildDimensionsSection();

        // Section 2: Add / Edit Vehicle
        TitledPane vehiclePane = buildVehicleEditSection();

        // Section 3: Validation & Database Actions
        VBox actionBox = buildActionsSection();

        sidebar.getChildren().addAll(title, dimPane, vehiclePane, actionBox);
        setRight(sidebar);
    }

    private TitledPane buildDimensionsSection() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField rowsField = new TextField(String.valueOf(currentBoard.getRows()));
        rowsField.setPrefWidth(50);
        TextField colsField = new TextField(String.valueOf(currentBoard.getCols()));
        colsField.setPrefWidth(50);

        Button resizeBtn = new Button("Apply Size");
        resizeBtn.setStyle("-fx-background-color: #3949AB; -fx-text-fill: white; -fx-font-weight: bold;");
        resizeBtn.setOnAction(e -> {
            try {
                int r = Integer.parseInt(rowsField.getText().trim());
                int c = Integer.parseInt(colsField.getText().trim());
                if (r < 2 || c < 4) {
                    showError("Rows must be >= 2 and Cols must be >= 4.");
                    return;
                }
                currentBoard = new Board(new ArrayList<>(), r, c);
                boardCanvas.setBoard(currentBoard);
                validateBoard();
            } catch (NumberFormatException ex) {
                showError("Invalid numbers for dimensions.");
            }
        });

        grid.addRow(0, new Label("Rows (N):"), rowsField);
        grid.addRow(1, new Label("Cols (M):"), colsField);
        grid.add(resizeBtn, 1, 2);

        TitledPane pane = new TitledPane("Board Dimensions", grid);
        pane.setExpanded(true);
        return pane;
    }

    private TitledPane buildVehicleEditSection() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        HBox idBox = new HBox(10, new Label("Vehicle ID:"), idField);
        idBox.setAlignment(Pos.CENTER_LEFT);

        HBox coordBox = new HBox(10, new Label("Start Coord:"), coordField);
        coordBox.setAlignment(Pos.CENTER_LEFT);

        // Orientation
        HBox orientBox = new HBox(10, new Label("Orient:"));
        RadioButton horizRadio = new RadioButton("Horizontal");
        horizRadio.setToggleGroup(orientGroup);
        horizRadio.setSelected(true);
        RadioButton vertRadio = new RadioButton("Vertical");
        vertRadio.setToggleGroup(orientGroup);
        orientBox.getChildren().addAll(horizRadio, vertRadio);

        // Length
        HBox lenBox = new HBox(10, new Label("Length:"));
        RadioButton len2Radio = new RadioButton("2 cells");
        len2Radio.setToggleGroup(lengthGroup);
        len2Radio.setSelected(true);
        RadioButton len3Radio = new RadioButton("3 cells");
        len3Radio.setToggleGroup(lengthGroup);
        lenBox.getChildren().addAll(len2Radio, len3Radio);

        HBox btnBox = new HBox(10);
        Button addBtn = new Button("+ Add Vehicle");
        addBtn.setStyle("-fx-background-color: #43A047; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> handleAddVehicle());

        Button removeBtn = new Button("- Remove Selected");
        removeBtn.setStyle("-fx-background-color: #E53935; -fx-text-fill: white; -fx-font-weight: bold;");
        removeBtn.setOnAction(e -> handleRemoveVehicle());

        btnBox.getChildren().addAll(addBtn, removeBtn);

        vbox.getChildren().addAll(idBox, coordBox, orientBox, lenBox, btnBox);

        TitledPane pane = new TitledPane("Vehicle Editor", vbox);
        pane.setExpanded(true);
        return pane;
    }

    private VBox buildActionsSection() {
        VBox box = new VBox(12);

        Button validateBtn = new Button("✓ Validate Layout");
        validateBtn.setMaxWidth(Double.MAX_VALUE);
        validateBtn.setStyle("-fx-background-color: #00897B; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        validateBtn.setOnAction(e -> validateBoard());

        Button saveDbBtn = new Button("💾 Save Layout to Database");
        saveDbBtn.setMaxWidth(Double.MAX_VALUE);
        saveDbBtn.setStyle("-fx-background-color: #1E88E5; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        saveDbBtn.setOnAction(e -> handleSaveToDb());

        Button loadDbBtn = new Button("📂 Load Saved Layout from Database");
        loadDbBtn.setMaxWidth(Double.MAX_VALUE);
        loadDbBtn.setStyle("-fx-background-color: #5E35B1; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        loadDbBtn.setOnAction(e -> handleLoadFromDb());

        Button playBtn = new Button("▶ Play With This Layout");
        playBtn.setMaxWidth(Double.MAX_VALUE);
        playBtn.setStyle("-fx-background-color: #E53935; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 10;");
        playBtn.setOnAction(e -> {
            if (validateBoard()) {
                if (onPlayLayoutListener != null) {
                    onPlayLayoutListener.accept(currentBoard);
                }
            } else {
                showError("Please fix validation errors before starting a game.");
            }
        });

        box.getChildren().addAll(validateBtn, validationStatusLabel, saveDbBtn, loadDbBtn, new Separator(), playBtn);
        return box;
    }

    private void setupCanvasInteractions() {
        boardCanvas.setSelectionListener(selected -> {
            if (selected != null) {
                idField.setText(String.valueOf(selected.getId()));
                coordField.setText(CoordinateParser.formatCoordinate(selected.getHeadPosition()));
                if (selected.getOrientation() == Orientation.HORIZONTAL) {
                    orientGroup.getToggles().get(0).setSelected(true);
                } else {
                    orientGroup.getToggles().get(1).setSelected(true);
                }
                if (selected.getLength() == 2) {
                    lengthGroup.getToggles().get(0).setSelected(true);
                } else {
                    lengthGroup.getToggles().get(1).setSelected(true);
                }
            }
        });
    }

    private void handleAddVehicle() {
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            showError("Vehicle ID cannot be empty.");
            return;
        }
        char id = idText.charAt(0);

        if (currentBoard.getVehicleById(id).isPresent()) {
            showError("Vehicle with ID '" + id + "' already exists! Remove it first.");
            return;
        }

        Position head;
        try {
            head = CoordinateParser.parseCoordinate(coordField.getText().trim());
        } catch (Exception ex) {
            showError("Invalid coordinate: " + ex.getMessage());
            return;
        }

        Orientation orientation = orientGroup.getSelectedToggle() == orientGroup.getToggles().get(0)
                ? Orientation.HORIZONTAL : Orientation.VERTICAL;

        int len = lengthGroup.getSelectedToggle() == lengthGroup.getToggles().get(0) ? 2 : 3;
        boolean isTarget = (id == 'A' || id == 'B');

        Vehicle vehicle = new Vehicle(id, head, len, orientation, isTarget);

        // Check bounds & overlaps
        for (Position p : vehicle.getOccupiedPositions()) {
            if (!currentBoard.inBounds(p)) {
                showError("Vehicle cell " + CoordinateParser.formatCoordinate(p) + " is outside board boundaries!");
                return;
            }
            if (currentBoard.getCell(p.row(), p.col()) != '\0') {
                showError("Cell " + CoordinateParser.formatCoordinate(p) + " is already occupied by '"
                        + currentBoard.getCell(p.row(), p.col()) + "'!");
                return;
            }
        }

        currentBoard.addVehicle(vehicle);
        boardCanvas.redraw();
        validateBoard();
    }

    private void handleRemoveVehicle() {
        Vehicle sel = boardCanvas.getSelectedVehicle();
        if (sel != null) {
            currentBoard.removeVehicle(sel.getId());
            boardCanvas.setSelectedVehicle(null);
            boardCanvas.redraw();
            validateBoard();
            return;
        }

        String idText = idField.getText().trim();
        if (!idText.isEmpty()) {
            boolean removed = currentBoard.removeVehicle(idText.charAt(0));
            if (removed) {
                boardCanvas.redraw();
                validateBoard();
            } else {
                showError("No vehicle found with ID '" + idText + "'.");
            }
        }
    }

    /**
     * Validates the active board against standard two-player game rules.
     *
     * @return {@code true} if valid
     */
    public boolean validateBoard() {
        List<String> errors = currentBoard.validate();
        if (errors.isEmpty()) {
            validationStatusLabel.setText("✓ VALIDATION PASSED (Ready for play)");
            validationStatusLabel.setTextFill(Color.web("#4CAF50"));
            return true;
        } else {
            validationStatusLabel.setText("⚠ " + errors.get(0));
            validationStatusLabel.setTextFill(Color.web("#FF5252"));
            return false;
        }
    }

    private void handleSaveToDb() {
        TextInputDialog dialog = new TextInputDialog("Custom_Board_1");
        dialog.setTitle("Save Board to Database");
        dialog.setHeaderText("Save your layout to the local SQL database");
        dialog.setContentText("Enter layout name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (name.trim().isEmpty()) return;
            boolean ok = boardRepository.saveBoard(name.trim(), currentBoard);
            if (ok) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Board '" + name + "' successfully saved to database!");
                alert.show();
            } else {
                showError("Failed to save board to database.");
            }
        });
    }

    private void handleLoadFromDb() {
        List<String> names = boardRepository.listBoardNames();
        if (names.isEmpty()) {
            showError("No saved boards found in database.");
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(names.get(0), names);
        dialog.setTitle("Load Board from Database");
        dialog.setHeaderText("Choose a board layout saved in H2 Database");
        dialog.setContentText("Select board:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Board loaded = boardRepository.loadBoard(name);
            if (loaded != null) {
                this.currentBoard = loaded;
                boardCanvas.setBoard(currentBoard);
                validateBoard();
            } else {
                showError("Could not load board '" + name + "'.");
            }
        });
    }

    private void showError(String msg) {
        validationStatusLabel.setText("⚠ " + msg);
        validationStatusLabel.setTextFill(Color.web("#FF5252"));
    }
}
