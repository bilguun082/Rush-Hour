package org.example.rushhour.pattern.strategy;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.ui.MoveParser;

import java.util.Scanner;

// Strategy Pattern - Move selection strategy for a human player interacting via the console (System.
public class HumanConsoleStrategy implements MoveStrategy {

    private final Scanner scanner;
    private final MoveParser parser;
    public HumanConsoleStrategy(Scanner scanner) {
        this.scanner = scanner;
        this.parser  = new MoveParser();
    }
    // MoveStrategy
    // Reads one line of input from the console and parses it into a Move.
    @Override
    public Move selectMove(GameState state) {
        if (!scanner.hasNextLine()) return null;
        String line = scanner.nextLine().trim();
        if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
            return null;
        }
        return parser.parse(line, state.getBoard());
    }

    // Returns the raw last line that was read, before parsing.
    public String getLastRawInput() {
        return parser.getLastRawInput();
    }
}
