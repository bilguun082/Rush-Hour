package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

// Callback interface that GameTurnState implementations use to communicate with the owning game session.
public interface TurnContext {

    // Transitions the game to the given state.
    void setState(GameTurnState nextState);

    // Called after a move has been successfully applied to the board.
    void onMovePlayed(Move move, GameState state);

    // Called when the game reaches a terminal (win) state.
    void onGameOver(GameState state);

    // Displays the current board state to the user.
    void showBoard(GameState state);

    // Displays an informational message to the user.
    void showMessage(String message);

    // Displays an error or warning message to the user.
    void showError(String message);

    // Reads a single command line from the user.
    String readCommand(String prompt);
}
