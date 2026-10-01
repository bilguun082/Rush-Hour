package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.ui.MoveParser;

import java.util.Scanner;

/**
 * <strong>Strategy Pattern</strong> — Move selection strategy for a human player
 * interacting via the console ({@code System.in}).
 *
 * <p>When {@link #selectMove(GameState)} is called, this strategy reads one line
 * from the shared {@link Scanner} and delegates parsing to {@link MoveParser}.
 * Returning {@code null} signals a quit request to the calling
 * {@link org.example.rushhour.pattern.state.HumanTurnState}.
 *
 * <p>This class does <em>not</em> loop on invalid input — that responsibility belongs
 * to {@link org.example.rushhour.pattern.state.HumanTurnState}, which owns the
 * retry/validation loop and can display context-aware error messages.
 */
public class HumanConsoleStrategy implements MoveStrategy {

    /** Scanner used to read commands from the user. */
    private final Scanner scanner;

    /** Parses raw text commands into {@link Move} objects. */
    private final MoveParser parser;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a strategy that reads from the given scanner.
     *
     * @param scanner the console input scanner (must not be {@code null})
     */
    public HumanConsoleStrategy(Scanner scanner) {
        this.scanner = scanner;
        this.parser  = new MoveParser();
    }

    // -------------------------------------------------------------------------
    // MoveStrategy
    // -------------------------------------------------------------------------

    /**
     * Reads one line of input from the console and parses it into a {@link Move}.
     *
     * <p>Special inputs:
     * <ul>
     *   <li>{@code "quit"} or {@code "exit"} → returns {@code null} (quit signal).</li>
     *   <li>Any string that cannot be parsed as a move → returns {@code null}
     *       (the calling state will handle the error).</li>
     * </ul>
     *
     * @param state the current game state (used by the parser to look up vehicles)
     * @return the parsed move, or {@code null} to signal an invalid/quit input
     */
    @Override
    public Move selectMove(GameState state) {
        if (!scanner.hasNextLine()) return null;
        String line = scanner.nextLine().trim();
        if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
            return null;
        }
        return parser.parse(line, state.getBoard());
    }

    /**
     * Returns the raw last line that was read, before parsing.
     * Useful for logging invalid input in the calling state.
     *
     * @return the last read line; {@code null} if nothing has been read yet
     */
    public String getLastRawInput() {
        return parser.getLastRawInput();
    }
}
