package org.example.rushhour.logging;

import java.io.IOException;
import java.util.logging.*;

// Singleton facade for game event logging, backed by java.
public class GameLogger {

    private static final Logger LOGGER = Logger.getLogger(GameLogger.class.getName());
    private static final String LOG_FILE = "rushhour.log";
    private static GameLogger instance;

    // Initialization
    // Private constructor: sets up console and file handlers.
    private GameLogger() {
        LOGGER.setUseParentHandlers(false);

        // Console handler: only warnings and above
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.WARNING);
        consoleHandler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(consoleHandler);

        // File handler: all levels (FINE and above)
        try {
            FileHandler fileHandler = new FileHandler(LOG_FILE, /* append */ true);
            fileHandler.setLevel(Level.FINE);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
        } catch (IOException e) {
            LOGGER.warning("Could not open log file '" + LOG_FILE + "': " + e.getMessage());
        }

        LOGGER.setLevel(Level.FINE);
    }

    // Returns the singleton GameLogger instance, creating it if necessary.
    public static synchronized GameLogger getInstance() {
        if (instance == null) instance = new GameLogger();
        return instance;
    }

    // Game lifecycle events
    // Logs the start of a new game.
    public void gameStarted(String boardName, String humanName, String machineName) {
        LOGGER.info(String.format("GAME STARTED | board=%s | human=%s | machine=%s",
                boardName, humanName, machineName));
    }

    // Logs a move that was successfully played.
    public void movePlayed(String playerName, String moveDesc, int moveNumber) {
        LOGGER.info(String.format("MOVE #%d | player=%s | move=%s",
                moveNumber, playerName, moveDesc));
    }

    // Logs an invalid move attempt by a human player.
    public void invalidMove(String playerName, String input, String reason) {
        LOGGER.warning(String.format("INVALID MOVE | player=%s | input='%s' | reason=%s",
                playerName, input, reason));
    }

    // Logs the end of a game.
    public void gameEnded(String winnerName, int totalMoves, long durationSeconds) {
        LOGGER.info(String.format("GAME ENDED | winner=%s | moves=%d | duration=%ds",
                winnerName, totalMoves, durationSeconds));
    }

    // Board editor events
    public void boardSaved(String boardName) {
        LOGGER.info("BOARD SAVED | name=" + boardName);
    }

    // Logs a board configuration being loaded from the database.
    public void boardLoaded(String boardName) {
        LOGGER.info("BOARD LOADED | name=" + boardName);
    }

    // Error events
    // Logs a database error.
    public void dbError(String operation, String message) {
        LOGGER.severe("DB ERROR | op=" + operation + " | " + message);
    }

    // Logs a general warning message.
    public void warn(String message) {
        LOGGER.warning(message);
    }

    // Logs an informational message.
    public void info(String message) {
        LOGGER.info(message);
    }
}
