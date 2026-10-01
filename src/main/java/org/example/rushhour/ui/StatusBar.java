package org.example.rushhour.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Thin status-bar widget displayed below the game board.
 * Shows the current turn owner, last move played, and general status messages.
 */
public class StatusBar extends HBox {

    private final Label turnLabel   = new Label("Turn: Player 1");
    private final Label statusLabel = new Label("Welcome to Rush Hour!");
    private final Label moveLabel   = new Label("");

    public StatusBar() {
        super(16);
        setAlignment(Pos.CENTER_LEFT);
        setStyle("-fx-background-color: #16213e; -fx-padding: 8 16;");

        Font bold14 = Font.font("Arial", FontWeight.BOLD, 14);
        Font norm13 = Font.font("Arial", 13);

        turnLabel.setFont(bold14);
        turnLabel.setTextFill(Color.web("#e94560"));

        statusLabel.setFont(norm13);
        statusLabel.setTextFill(Color.WHITE);

        moveLabel.setFont(norm13);
        moveLabel.setTextFill(Color.LIGHTGRAY);

        getChildren().addAll(turnLabel, statusLabel, moveLabel);
    }

    public void setTurnLabel(String text)  { turnLabel.setText(text); }
    public void setStatus(String text)     { statusLabel.setText(text); }
    public void setMoveLog(String text)    { moveLabel.setText(text); }
}
