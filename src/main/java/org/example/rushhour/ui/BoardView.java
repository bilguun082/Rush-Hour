package org.example.rushhour.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.rushhour.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * JavaFX Canvas-based view that renders the Rush Hour board.
 *
 * <h3>Coordinate system</h3>
 * <pre>
 *   pixel_x = MARGIN + col * (CELL_SIZE + GAP)
 *   pixel_y = MARGIN + row * (CELL_SIZE + GAP)
 * </pre>
 *
 * <p>Clickable vehicle selection is handled in {@link GameSceneBuilder} where
 * mouse-click events are forwarded here via {@link #getVehicleAt(double, double)}.
 */
public class BoardView extends Canvas {

    // ---------- sizing ----------
    public static final int CELL_SIZE = 68;
    public static final int GAP       = 4;
    public static final int MARGIN    = 24;

    private static final int CANVAS_W = MARGIN * 2 + Board.COLS * (CELL_SIZE + GAP) - GAP;
    private static final int CANVAS_H = MARGIN * 2 + Board.ROWS * (CELL_SIZE + GAP) - GAP;

    // ---------- colours ----------
    private static final Color BG_COLOR       = Color.web("#1a1a2e");
    private static final Color GRID_COLOR     = Color.web("#16213e");
    private static final Color EXIT_ROW_COLOR = Color.web("#0f3460");
    private static final Color HERO_A_COLOR   = Color.web("#e94560");   // red — Player 1
    private static final Color HERO_B_COLOR   = Color.web("#533483");   // purple — AI
    private static final Color OBSTACLE_COLOR = Color.web("#4a90d9");
    private static final Color SELECTED_STROKE = Color.YELLOW;
    private static final Color TEXT_COLOR      = Color.WHITE;

    // ---------- palette ----------
    private static final Color[] PALETTE = {
            Color.web("#4a90d9"), Color.web("#50c878"), Color.web("#ffa500"),
            Color.web("#ff6b6b"), Color.web("#9b59b6"), Color.web("#1abc9c"),
            Color.web("#f39c12"), Color.web("#e74c3c"), Color.web("#3498db"),
            Color.web("#2ecc71"), Color.web("#e91e63"), Color.web("#00bcd4")
    };

    // ---------- state ----------
    private Board  currentBoard;
    private Vehicle selectedVehicle;
    private final Map<Character, Integer> vehicleColorIndex = new HashMap<>();
    private int colorCounter = 0;

    public BoardView() {
        super(CANVAS_W, CANVAS_H);
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Full board repaint. Call from FX thread. */
    public void render(Board board) {
        this.currentBoard = board;
        GraphicsContext gc = getGraphicsContext2D();
        drawBackground(gc);
        drawExitIndicators(gc);
        for (Vehicle v : board.getVehicles()) {
            drawVehicle(gc, v, v.equals(selectedVehicle));
        }
    }

    /** Briefly flashes the moved vehicle. */
    public void animateLastMove(Move move) {
        // Simple implementation: re-render — a flash effect could be added with a Timeline
        if (currentBoard != null) render(currentBoard);
    }

    /** Highlights the winner's car with a pulsing glow. */
    public void highlightWinner(Board board, Player winner) {
        if (winner == null || currentBoard == null) return;
        board.getVehicleById(winner.getVehicleId()).ifPresent(v -> {
            GraphicsContext gc = getGraphicsContext2D();
            gc.setEffect(new javafx.scene.effect.Glow(0.9));
            drawVehicle(gc, v, false);
            gc.setEffect(null);
        });
    }

    /** Returns the vehicle at pixel coordinate (px, py), or null. */
    public Vehicle getVehicleAt(double px, double py) {
        if (currentBoard == null) return null;
        int col = (int) Math.floor((px - MARGIN) / (CELL_SIZE + GAP));
        int row = (int) Math.floor((py - MARGIN) / (CELL_SIZE + GAP));
        if (!Board.inBounds(row, col)) return null;
        char id = currentBoard.getCell(row, col);
        if (id == '\0') return null;
        return currentBoard.getVehicleById(id).orElse(null);
    }

    public void setSelected(Vehicle v) {
        this.selectedVehicle = v;
        if (currentBoard != null) render(currentBoard);
    }

    public Vehicle getSelected() { return selectedVehicle; }

    // -------------------------------------------------------------------------
    // Drawing helpers
    // -------------------------------------------------------------------------

    private void drawBackground(GraphicsContext gc) {
        gc.setFill(BG_COLOR);
        gc.fillRect(0, 0, CANVAS_W, CANVAS_H);
        // Draw grid cells
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                double x = cellX(c), y = cellY(r);
                gc.setFill(r == Board.EXIT_ROW ? EXIT_ROW_COLOR : GRID_COLOR);
                gc.fillRoundRect(x, y, CELL_SIZE, CELL_SIZE, 8, 8);
            }
        }
    }

    private void drawExitIndicators(GraphicsContext gc) {
        gc.setFill(HERO_A_COLOR);
        double exitAY = cellY(Board.EXIT_ROW) + CELL_SIZE / 2.0 - 8;
        gc.fillText("►", CANVAS_W - MARGIN + 2, exitAY + 14);

        gc.setFill(HERO_B_COLOR);
        gc.fillText("◄", 2, exitAY + 14);
    }

    private void drawVehicle(GraphicsContext gc, Vehicle v, boolean selected) {
        Color color = colorFor(v);
        List<Position> cells = v.getOccupiedPositions();

        // Bounding box of the vehicle
        int minR = cells.stream().mapToInt(Position::row).min().orElse(0);
        int minC = cells.stream().mapToInt(Position::col).min().orElse(0);
        int maxR = cells.stream().mapToInt(Position::row).max().orElse(0);
        int maxC = cells.stream().mapToInt(Position::col).max().orElse(0);

        double x = cellX(minC);
        double y = cellY(minR);
        double w = (maxC - minC + 1) * (CELL_SIZE + GAP) - GAP;
        double h = (maxR - minR + 1) * (CELL_SIZE + GAP) - GAP;

        // Shadow
        gc.setFill(Color.color(0, 0, 0, 0.35));
        gc.fillRoundRect(x + 3, y + 3, w, h, 12, 12);

        // Body
        gc.setFill(color);
        gc.fillRoundRect(x, y, w, h, 12, 12);

        // Highlight stripe
        gc.setFill(Color.color(1, 1, 1, 0.18));
        gc.fillRoundRect(x + 4, y + 4, w - 8, h * 0.4, 8, 8);

        // Selection ring
        if (selected) {
            gc.setStroke(SELECTED_STROKE);
            gc.setLineWidth(3);
            gc.strokeRoundRect(x + 1.5, y + 1.5, w - 3, h - 3, 12, 12);
        }

        // Label
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.fillText(String.valueOf(v.getId()), x + w / 2 - 6, y + h / 2 + 7);
    }

    private Color colorFor(Vehicle v) {
        if (v.getId() == 'A') return HERO_A_COLOR;
        if (v.getId() == 'B') return HERO_B_COLOR;
        return PALETTE[vehicleColorIndex.computeIfAbsent(v.getId(), k -> colorCounter++ % PALETTE.length)];
    }

    private static double cellX(int col) { return MARGIN + col * (CELL_SIZE + GAP); }
    private static double cellY(int row) { return MARGIN + row * (CELL_SIZE + GAP); }
}
