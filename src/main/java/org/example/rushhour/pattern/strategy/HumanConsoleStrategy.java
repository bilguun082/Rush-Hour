package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.ui.MoveParser;

import java.util.Scanner;

/**
 * Strategy Pattern - Move selection strategy for a human player interacting via the console (System.
 */
public class HumanConsoleStrategy implements MoveStrategy {

    /**
 * Scanner used to read commands from the user.
 */
    private final Scanner scanner;

    /**
 * Parses raw text commands into Move objects.
 */
    private final MoveParser parser;
    // Constructor
    /**
 * Creates a strategy that reads from the given scanner.
 * @param scanner the console input scanner (must not be null)
 */
    public HumanConsoleStrategy(Scanner scanner) {
        this.scanner = scanner;
        this.parser  = new MoveParser();
    }
    // MoveStrategy
    /**
 * Reads one line of input from the console and parses it into a Move.
 * @param state the current game state (used by the parser to look up vehicles)
 * @return the parsed move, or null to signal an invalid/quit input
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
 * @return the last read line; null if nothing has been read yet
 */
    public String getLastRawInput() {
        return parser.getLastRawInput();
    }
}
