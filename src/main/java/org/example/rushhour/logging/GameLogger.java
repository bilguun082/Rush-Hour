package org.example.rushhour.logging;

import java.io.IOException;
import java.util.logging.*;

/**
 * Singleton facade for game event logging, backed by {@link java.util.logging}.
 *
 * <p>All events are written to both the console ({@link Level#WARNING} and above)
 * and a rotating log file {@code rushhour.log} in the working directory
 * ({@link Level#FINE} and above).
 *
 * <h3>Log levels used</h3>
 * <ul>
 *   <li>{@link Level#INFO}    – game start, moves played, game end.</li>
 *   <li>{@link Level#WARNING} – invalid move attempts, board validation errors.</li>
 *   <li>{@link Level#SEVERE}  – database errors, unexpected exceptions.</li>
 *   <li>{@link Level#FINE}    – AI move enumeration (verbose debug).</li>
 * </ul>
 *
 * <p>Typical usage:
 * <pre>{@code
 *   GameLogger log = GameLogger.getInstance();
 *   log.gameStarted("default", "Player 1", "AI");
 *   log.movePlayed("Player 1", "A right 2");
 *   log.gameEnded("Player 1", 14, 37);
 * }</pre>
 */
public class GameLogger {

    /** Underlying JUL logger named after this class. */
    private static final Logger LOGGER = Logger.getLogger(GameLogger.class.getName());

    /** Log file name written to the working directory. */
    private static final String LOG_FILE = "rushhour.log";

    /** Singleton instance. */
    private static GameLogger instance;

    // -------------------------------------------------------------------------
    // Initialization
    // -------------------------------------------------------------------------

    /** Private constructor: sets up console and file handlers. */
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

    /**
     * Returns the singleton {@code GameLogger} instance, creating it if necessary.
     *
     * @return the shared logger instance
     */
    public static synchronized GameLogger getInstance() {
        if (instance == null) instance = new GameLogger();
        return instance;
    }

    // -------------------------------------------------------------------------
    // Game lifecycle events
    // -------------------------------------------------------------------------

    /**
     * Logs the start of a new game.
     *
     * @param boardName   name or description of the board being used
     * @param humanName   name of the human player
     * @param machineName name of the machine player
     */
    public void gameStarted(String boardName, String humanName, String machineName) {
        LOGGER.info(String.format("GAME STARTED | board=%s | human=%s | machine=%s",
                boardName, humanName, machineName));
    }

    /**
     * Logs a move that was successfully played.
     *
     * @param playerName  display name of the player who made the move
     * @param moveDesc    human-readable move description (e.g. {@code "Move A right 2"})
     * @param moveNumber  sequential move number within the current game
     */
    public void movePlayed(String playerName, String moveDesc, int moveNumber) {
        LOGGER.info(String.format("MOVE #%d | player=%s | move=%s",
                moveNumber, playerName, moveDesc));
    }

    /**
     * Logs an invalid move attempt by a human player.
     *
     * @param playerName display name of the player
     * @param input      the raw input string that was rejected
     * @param reason     a short explanation of why the move was rejected
     */
    public void invalidMove(String playerName, String input, String reason) {
        LOGGER.warning(String.format("INVALID MOVE | player=%s | input='%s' | reason=%s",
                playerName, input, reason));
    }

    /**
     * Logs the end of a game.
     *
     * @param winnerName      display name of the winning player
     * @param totalMoves      total number of turns played
     * @param durationSeconds wall-clock duration of the game in seconds
     */
    public void gameEnded(String winnerName, int totalMoves, long durationSeconds) {
        LOGGER.info(String.format("GAME ENDED | winner=%s | moves=%d | duration=%ds",
                winnerName, totalMoves, durationSeconds));
    }

    // -------------------------------------------------------------------------
    // Board editor events
    // -------------------------------------------------------------------------

    /**
     * Logs a board configuration being saved to the database.
     *
     * @param boardName the name under which the board is saved
     */
    public void boardSaved(String boardName) {
        LOGGER.info("BOARD SAVED | name=" + boardName);
    }

    /**
     * Logs a board configuration being loaded from the database.
     *
     * @param boardName the name of the loaded board
     */
    public void boardLoaded(String boardName) {
        LOGGER.info("BOARD LOADED | name=" + boardName);
    }

    // -------------------------------------------------------------------------
    // Error events
    // -------------------------------------------------------------------------

    /**
     * Logs a database error.
     *
     * @param operation short description of the operation that failed (e.g. {@code "saveResult"})
     * @param message   error message
     */
    public void dbError(String operation, String message) {
        LOGGER.severe("DB ERROR | op=" + operation + " | " + message);
    }

    /**
     * Logs a general warning message.
     *
     * @param message the warning text
     */
    public void warn(String message) {
        LOGGER.warning(message);
    }

    /**
     * Logs an informational message.
     *
     * @param message the info text
     */
    public void info(String message) {
        LOGGER.info(message);
    }
}
