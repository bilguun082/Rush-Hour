package org.example.rushhour.ui.gui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.rushhour.model.*;
import org.example.rushhour.ui.CoordinateParser;

import java.util.*;
import java.util.function.Consumer;

/**
 * High-performance JavaFX Canvas component that visually renders an N&times;M Rush Hour board,
 * handles user interaction (vehicle selection, click-to-slide, and drag-to-slide),
 * highlights legal move paths, and visualizes margin exit points.
 */
public class BoardCanvas extends Pane {

    private final Canvas canvas;
    private Board board;

    private double cellSize = 54.0;
    private final double leftMargin = 110.0;  // Space for Exit B marker and row numbers
    private final double rightMargin = 110.0; // Space for Exit A marker
    private final double topMargin = 40.0;    // Space for column letters
    private final double bottomMargin = 20.0;

    private Vehicle selectedVehicle = null;
    private final Map<Integer, Position> legalTargetCells = new HashMap<>(); // delta -> target head/tail pos
    private Consumer<Move> moveListener = null;
    private Consumer<Vehicle> selectionListener = null;

    private boolean interactive = true;
    private double dragStartX = 0;
    private double dragStartY = 0;

    /**
     * Constructs a new BoardCanvas displaying the given board.
     *
     * @param board initial board state
     */
    public BoardCanvas(Board board) {
        this.board = board;
        this.canvas = new Canvas();
        getChildren().add(canvas);

        setupMouseHandlers();
        updateDimensions();
        redraw();
    }

    /**
     * Sets the active board and redraws the canvas.
     *
     * @param board new board state
     */
    public void setBoard(Board board) {
        this.board = board;
        this.selectedVehicle = null;
        this.legalTargetCells.clear();
        updateDimensions();
        redraw();
    }

    /**
     * Returns the currently rendered board.
     *
     * @return active board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Registers a listener callback invoked when the user slides a vehicle.
     *
     * @param listener consumer receiving the completed {@link Move}
     */
    public void setMoveListener(Consumer<Move> listener) {
        this.moveListener = listener;
    }

    /**
     * Registers a listener callback invoked when a vehicle is clicked/selected.
     *
     * @param listener consumer receiving the selected {@link Vehicle}
     */
    public void setSelectionListener(Consumer<Vehicle> listener) {
        this.selectionListener = listener;
    }

    /**
     * Sets whether the board accepts user click/drag input.
     *
     * @param interactive {@code true} to enable user moves, {@code false} during AI turns
     */
    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        redraw();
    }

    /**
     * Selects a vehicle programmatically and recalculates its legal moves.
     *
     * @param vehicle vehicle to select (or {@code null} to deselect)
     */
    public void setSelectedVehicle(Vehicle vehicle) {
        this.selectedVehicle = vehicle;
        computeLegalMovesForSelected();
        redraw();
    }

    /**
     * Returns the currently selected vehicle.
     *
     * @return selected {@link Vehicle}, or {@code null}
     */
    public Vehicle getSelectedVehicle() {
        return selectedVehicle;
    }

    private void updateDimensions() {
        if (board == null) return;
        double w = leftMargin + (board.getCols() * cellSize) + rightMargin;
        double h = topMargin + (board.getRows() * cellSize) + bottomMargin;

        canvas.setWidth(w);
        canvas.setHeight(h);
        setPrefSize(w, h);
    }

    private void setupMouseHandlers() {
        canvas.setOnMouseClicked(e -> {
            if (!interactive || board == null) return;

            int col = (int) ((e.getX() - leftMargin) / cellSize);
            int row = (int) ((e.getY() - topMargin) / cellSize);

            // Check if clicking on an exit indicator cell
            if (selectedVehicle != null) {
                // If Car A is selected and clicking on or past right margin on its row
                if (selectedVehicle.getId() == 'A' && row == selectedVehicle.getHeadPosition().row() && col >= board.getCols()) {
                    for (Map.Entry<Integer, Position> entry : legalTargetCells.entrySet()) {
                        if (entry.getKey() > 0) { // Moving right into exit
                            executeMove(new Move(selectedVehicle, entry.getKey()));
                            return;
                        }
                    }
                }
                // If Car B is selected and clicking on or past left margin on its row
                if (selectedVehicle.getId() == 'B' && row == selectedVehicle.getHeadPosition().row() && col < 0) {
                    for (Map.Entry<Integer, Position> entry : legalTargetCells.entrySet()) {
                        if (entry.getKey() < 0) { // Moving left into exit
                            executeMove(new Move(selectedVehicle, entry.getKey()));
                            return;
                        }
                    }
                }

                // Check if clicking on a highlighted legal target cell
                for (Map.Entry<Integer, Position> entry : legalTargetCells.entrySet()) {
                    Position target = entry.getValue();
                    if (target.row() == row && target.col() == col) {
                        executeMove(new Move(selectedVehicle, entry.getKey()));
                        return;
                    }
                }
            }

            // Otherwise, select the vehicle at (row, col)
            if (board.inBounds(row, col)) {
                char occupant = board.getCell(row, col);
                if (occupant != '\0') {
                    Optional<Vehicle> vOpt = board.getVehicleById(occupant);
                    if (vOpt.isPresent()) {
                        selectedVehicle = vOpt.get();
                        computeLegalMovesForSelected();
                        if (selectionListener != null) selectionListener.accept(selectedVehicle);
                        redraw();
                        return;
                    }
                }
            }

            // Clicked empty space: deselect
            selectedVehicle = null;
            legalTargetCells.clear();
            if (selectionListener != null) selectionListener.accept(null);
            redraw();
        });

        canvas.setOnMousePressed(e -> {
            dragStartX = e.getX();
            dragStartY = e.getY();
        });

        canvas.setOnMouseReleased(e -> {
            if (!interactive || board == null || selectedVehicle == null) return;

            double dx = e.getX() - dragStartX;
            double dy = e.getY() - dragStartY;

            // Detect drag gesture
            if (selectedVehicle.getOrientation() == Orientation.HORIZONTAL) {
                int steps = (int) Math.round(dx / cellSize);
                if (steps != 0 && board.canMove(selectedVehicle, steps)) {
                    executeMove(new Move(selectedVehicle, steps));
                }
            } else {
                int steps = (int) Math.round(dy / cellSize);
                if (steps != 0 && board.canMove(selectedVehicle, steps)) {
                    executeMove(new Move(selectedVehicle, steps));
                }
            }
        });
    }

    private void executeMove(Move move) {
        board.applyMove(move);
        selectedVehicle = null;
        legalTargetCells.clear();
        redraw();
        if (moveListener != null) {
            moveListener.accept(move);
        }
    }

    private void computeLegalMovesForSelected() {
        legalTargetCells.clear();
        if (selectedVehicle == null || board == null) return;

        // Probe positive direction (+1, +2, ...)
        int delta = +1;
        while (board.canMove(selectedVehicle, delta)) {
            Position targetPos = computeTargetHighlightPos(selectedVehicle, delta);
            if (targetPos != null) legalTargetCells.put(delta, targetPos);
            delta++;
        }

        // Probe negative direction (-1, -2, ...)
        delta = -1;
        while (board.canMove(selectedVehicle, delta)) {
            Position targetPos = computeTargetHighlightPos(selectedVehicle, delta);
            if (targetPos != null) legalTargetCells.put(delta, targetPos);
            delta--;
        }
    }

    private Position computeTargetHighlightPos(Vehicle v, int delta) {
        if (v.getOrientation() == Orientation.HORIZONTAL) {
            int row = v.getHeadPosition().row();
            if (delta > 0) {
                // Front edge moving right is tail
                int col = v.getTailPosition().col() + delta;
                return new Position(row, col);
            } else {
                // Front edge moving left is head
                int col = v.getHeadPosition().col() + delta;
                return new Position(row, col);
            }
        } else {
            int col = v.getHeadPosition().col();
            if (delta > 0) {
                // Front edge moving down is tail
                int row = v.getTailPosition().row() + delta;
                return new Position(row, col);
            } else {
                // Front edge moving up is head
                int row = v.getHeadPosition().row() + delta;
                return new Position(row, col);
            }
        }
    }

    /**
     * Redraws the entire board, vehicles, coordinates, and exit markers.
     */
    public void redraw() {
        if (board == null) return;

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        int rows = board.getRows();
        int cols = board.getCols();

        // 1. Draw Grid Background
        gc.setFill(Color.web("#1E1E2E")); // Dark theme board background
        gc.fillRoundRect(leftMargin - 6, topMargin - 6,
                (cols * cellSize) + 12, (rows * cellSize) + 12, 16, 16);

        // 2. Draw Grid Cells
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double x = leftMargin + c * cellSize;
                double y = topMargin + r * cellSize;

                // Alternate subtle cell shading
                if ((r + c) % 2 == 0) {
                    gc.setFill(Color.web("#28283D"));
                } else {
                    gc.setFill(Color.web("#2F2F45"));
                }
                gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 8, 8);

                // Cell coordinate text in subtle faint gray
                gc.setFill(Color.web("#565675"));
                gc.setFont(Font.font("Menlo", FontWeight.NORMAL, 9));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setTextBaseline(VPos.CENTER);
                gc.fillText("" + CoordinateParser.columnToLetter(c) + (r + 1), x + cellSize / 2, y + cellSize / 2);
            }
        }

        // 3. Draw Column Headers (letters a, b, c...)
        gc.setFill(Color.web("#B0B0D0"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        for (int c = 0; c < cols; c++) {
            double x = leftMargin + c * cellSize + cellSize / 2;
            gc.fillText(String.valueOf(CoordinateParser.columnToLetter(c)), x, topMargin - 14);
        }

        // 4. Draw Row Headers (numbers 1, 2, 3...)
        for (int r = 0; r < rows; r++) {
            double y = topMargin + r * cellSize + cellSize / 2;
            gc.fillText(String.valueOf(r + 1), leftMargin - 18, y);
        }

        // 5. Draw Exit Markers
        drawExitMarkers(gc, rows, cols);

        // 6. Draw Legal Move Destination Highlights
        drawLegalHighlights(gc);

        // 7. Draw Vehicles
        for (Vehicle v : board.getVehicles()) {
            drawVehicle(gc, v, v.equals(selectedVehicle));
        }
    }

    private void drawExitMarkers(GraphicsContext gc, int rows, int cols) {
        // Exit A Marker (Right side of Car A's row)
        Optional<Vehicle> carAOpt = board.getVehicleById('A');
        if (carAOpt.isPresent()) {
            int exitRowA = carAOpt.get().getHeadPosition().row();
            double x = leftMargin + cols * cellSize + 12;
            double y = topMargin + exitRowA * cellSize + 4;

            gc.setFill(Color.web("#E53935", 0.20));
            gc.setStroke(Color.web("#FF5252"));
            gc.setLineWidth(2.0);
            gc.fillRoundRect(x, y, 86, cellSize - 8, 10, 10);
            gc.strokeRoundRect(x, y, 86, cellSize - 8, 10, 10);

            gc.setFill(Color.web("#FF5252"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText("EXIT A →", x + 43, y + (cellSize - 8) / 2);
        }

        // Exit B Marker (Left side of Car B's row)
        Optional<Vehicle> carBOpt = board.getVehicleById('B');
        if (carBOpt.isPresent()) {
            int exitRowB = carBOpt.get().getHeadPosition().row();
            double x = leftMargin - 102;
            double y = topMargin + exitRowB * cellSize + 4;

            gc.setFill(Color.web("#1E88E5", 0.20));
            gc.setStroke(Color.web("#40C4FF"));
            gc.setLineWidth(2.0);
            gc.fillRoundRect(x, y, 86, cellSize - 8, 10, 10);
            gc.strokeRoundRect(x, y, 86, cellSize - 8, 10, 10);

            gc.setFill(Color.web("#40C4FF"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText("← EXIT B", x + 43, y + (cellSize - 8) / 2);
        }
    }

    private void drawLegalHighlights(GraphicsContext gc) {
        if (selectedVehicle == null) return;

        gc.setFill(Color.web("#00E676", 0.35)); // Vibrant Translucent Green
        gc.setStroke(Color.web("#00E676"));
        gc.setLineWidth(2.0);

        for (Map.Entry<Integer, Position> entry : legalTargetCells.entrySet()) {
            Position pos = entry.getValue();
            if (board.inBounds(pos)) {
                double x = leftMargin + pos.col() * cellSize;
                double y = topMargin + pos.row() * cellSize;
                gc.fillRoundRect(x + 4, y + 4, cellSize - 8, cellSize - 8, 10, 10);
                gc.strokeRoundRect(x + 4, y + 4, cellSize - 8, cellSize - 8, 10, 10);

                // Small center dot
                gc.setFill(Color.web("#FFFFFF", 0.85));
                gc.fillOval(x + cellSize / 2 - 4, y + cellSize / 2 - 4, 8, 8);
                gc.setFill(Color.web("#00E676", 0.35));
            }
        }
    }

    private void drawVehicle(GraphicsContext gc, Vehicle v, boolean isSelected) {
        Position head = v.getHeadPosition();
        double startX = leftMargin + head.col() * cellSize;
        double startY = topMargin + head.row() * cellSize;

        double width, height;
        if (v.getOrientation() == Orientation.HORIZONTAL) {
            width = v.getLength() * cellSize - 6;
            height = cellSize - 6;
        } else {
            width = cellSize - 6;
            height = v.getLength() * cellSize - 6;
        }

        double x = startX + 3;
        double y = startY + 3;

        Color baseColor = VehicleColorMap.getColorForVehicle(v.getId());
        Color textColor = VehicleColorMap.getTextColorForVehicle(v.getId());

        // Shadow / Glow effect
        if (isSelected) {
            gc.save();
            DropShadow glow = new DropShadow(18, Color.GOLD);
            gc.setEffect(glow);
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(3.5);
            gc.strokeRoundRect(x - 2, y - 2, width + 4, height + 4, 14, 14);
            gc.restore();
        }

        // Vehicle Body Fill
        gc.setFill(baseColor);
        gc.fillRoundRect(x, y, width, height, 12, 12);

        // Highlight sheen on top
        gc.setFill(Color.web("#FFFFFF", 0.15));
        gc.fillRoundRect(x, y, width, height * 0.45, 12, 12);

        // Vehicle Border
        gc.setStroke(isSelected ? Color.GOLD : baseColor.darker());
        gc.setLineWidth(isSelected ? 2.5 : 1.5);
        gc.strokeRoundRect(x, y, width, height, 12, 12);

        // Vehicle Identifier & Details
        gc.setFill(textColor);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        double centerX = x + width / 2;
        double centerY = y + height / 2;

        String label = String.valueOf(v.getId());
        if (v.getId() == 'A') label = "★ A ★";
        if (v.getId() == 'B') label = "★ B ★";

        gc.fillText(label, centerX, centerY);
    }
}
