package org.example.rushhour.ui.gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.rushhour.repository.GameResultRepository;
import org.example.rushhour.repository.GameResultRepository.GameResult;

import java.util.List;

/**
 * Dialog displaying recent match records retrieved from the relational database.
 */
public class HistoryDialog extends Dialog<Void> {

    public HistoryDialog(GameResultRepository repository) {
        setTitle("Match History (Database Records)");
        setHeaderText("Recent Games Stored in Local H2 Database");

        TableView<GameResult> table = new TableView<>();
        table.setPrefWidth(680);
        table.setPrefHeight(380);

        TableColumn<GameResult, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().id()));
        idCol.setPrefWidth(50);

        TableColumn<GameResult, String> winnerCol = new TableColumn<>("Winner");
        winnerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().winner()));
        winnerCol.setPrefWidth(120);

        TableColumn<GameResult, String> boardCol = new TableColumn<>("Board");
        boardCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().boardName() != null ? data.getValue().boardName() : "default"));
        boardCol.setPrefWidth(130);

        TableColumn<GameResult, String> sizeCol = new TableColumn<>("Dimensions");
        sizeCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().boardRows() + "x" + data.getValue().boardCols()));
        sizeCol.setPrefWidth(90);

        TableColumn<GameResult, Number> movesCol = new TableColumn<>("Moves");
        movesCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().totalMoves()));
        movesCol.setPrefWidth(70);

        TableColumn<GameResult, String> durationCol = new TableColumn<>("Duration");
        durationCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().durationSeconds() + "s"));
        durationCol.setPrefWidth(80);

        TableColumn<GameResult, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().playedAt().toString().replace('T', ' ')));
        dateCol.setPrefWidth(140);

        table.getColumns().addAll(idCol, winnerCol, boardCol, sizeCol, movesCol, durationCol, dateCol);

        List<GameResult> results = repository.getRecentGames(50);
        table.setItems(FXCollections.observableArrayList(results));

        VBox content = new VBox(table);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
    }
}
