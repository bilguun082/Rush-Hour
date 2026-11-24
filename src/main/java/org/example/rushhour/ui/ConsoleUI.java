package org.example.rushhour.ui;

import org.example.rushhour.model.Board;
import org.example.rushhour.pattern.factory.BoardLoader;
import org.example.rushhour.pattern.factory.BoardLoaderFactory;
import org.example.rushhour.repository.BoardRepository;
import org.example.rushhour.repository.DatabaseManager;
import org.example.rushhour.repository.GameResultRepository;

import java.io.File;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Main command-line application interface for the two-player Rush Hour game and board editor.
 *
 * <p><strong>Functional Areas:</strong></p>
 * <ol>
 *   <li><strong>Game Play:</strong> Human user against random machine opponent on an N&times;M board</li>
 *   <li><strong>Board Editor:</strong> Interactive creation, modification, validation, and SQL database persistence</li>
 *   <li><strong>Database Browser:</strong> Query match records, game lengths, winners, and custom boards</li>
 *   <li><strong>Rules &amp; Reference:</strong> Explains contiguous sliding, ray-cast checks, exit conditions, and coordinate mapping</li>
 * </ol>
 */
public class ConsoleUI {

    /** Database repository for match result records. */
    private final GameResultRepository resultRepository;

    /** Database repository for saved board configurations. */
    private final BoardRepository boardRepository;

    /** Input scanner for user commands. */
    private final Scanner scanner;

    /** Output print stream. */
    private final PrintStream out;

    /**
     * Constructs a {@code ConsoleUI} instance with default repositories, input, and output streams.
     */
    public ConsoleUI() {
        this(new GameResultRepository(), new BoardRepository(), new Scanner(System.in), System.out);
    }

    /**
     * Constructs a {@code ConsoleUI} with custom repositories and streams (enables testability).
     *
     * @param resultRepository game result repository
     * @param boardRepository  board repository
     * @param scanner          input scanner
     * @param out              output stream
     */
    public ConsoleUI(GameResultRepository resultRepository, BoardRepository boardRepository,
                     Scanner scanner, PrintStream out) {
        this.resultRepository = resultRepository;
        this.boardRepository = boardRepository;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Main application entry point.
     *
     * @param args command-line arguments (optional)
     */
    public static void main(String[] args) {
        ConsoleUI app = new ConsoleUI();
        try {
            app.run();
        } finally {
            DatabaseManager.close();
        }
    }

    /**
     * Executes the top-level main menu loop until the user exits.
     */
    public void run() {
        out.println("======================================================================");
        out.println("                 TWO-PLAYER RUSH HOUR: NxM EDITION                    ");
        out.println("          Strategic Sliding Block Game with Machine Opponent          ");
        out.println("======================================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            out.print("Choice > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> playDefaultBoard();
                case "2" -> playFromFile();
                case "3" -> playFromDatabase();
                case "4" -> openBoardEditor();
                case "5" -> showMatchHistory();
                case "6" -> showSavedBoards();
                case "7" -> showRulesAndHelp();
                case "8" -> launchGraphicalUi();
                case "9", "exit", "quit" -> {
                    out.println("\nThank you for playing Rush Hour! Goodbye.");
                    running = false;
                }
                default -> out.println("Invalid option. Please enter a number between 1 and 9.");
            }
        }
    }

    /**
     * Prints the primary application menu options.
     */
    private void printMainMenu() {
        out.println("\n--- MAIN MENU ---");
        out.println("  1. Quick Play (Default Board: 6x12)");
        out.println("  2. Play from File (.json or .txt)");
        out.println("  3. Play Saved Board from Database");
        out.println("  4. 2-Person Game Board Editor (Create & Save to SQL DB)");
        out.println("  5. View Match History (from Database)");
        out.println("  6. View Saved Boards in Database");
        out.println("  7. Game Rules & Coordinate Guide");
        out.println("  8. Launch Modern Graphical UI (JavaFX)");
        out.println("  9. Exit");
    }

    /**
     * Launches the modern JavaFX Graphical User Interface in a separate window.
     */
    public void launchGraphicalUi() {
        out.println("\nLaunching Modern Graphical UI (JavaFX)...");
        try {
            new Thread(() -> {
                org.example.rushhour.ui.gui.RushHourGuiLauncher.main(new String[]{});
            }).start();
        } catch (Exception e) {
            out.println("Could not launch Graphical UI: " + e.getMessage());
        }
    }

    /**
     * Launches a game on the hardcoded or classpath default board layout.
     */
    public void playDefaultBoard() {
        Board board = BoardLoaderFactory.create().load();
        GameSession session = new GameSession(board, "default", resultRepository, scanner, out);
        session.play();
    }

    /**
     * Prompts the user for a file path (.json or .txt) and launches a match on the parsed layout.
     */
    public void playFromFile() {
        out.print("\nEnter file path (.json or .txt): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) return;

        Board board;
        if (path.endsWith(".json")) {
            board = BoardLoaderFactory.createJson(path).load();
        } else if (path.endsWith(".txt")) {
            board = BoardLoaderFactory.createTxt(path).load();
        } else {
            out.println("Unsupported format. Please provide a .json or .txt file.");
            return;
        }

        List<String> errors = board.validate();
        if (!errors.isEmpty()) {
            out.println("Error: Board configuration has errors:");
            for (String err : errors) out.println("  - " + err);
            return;
        }

        String boardName = new File(path).getName();
        GameSession session = new GameSession(board, boardName, resultRepository, scanner, out);
        session.play();
    }

    /**
     * Prompts the user to pick a saved board from the database and launches a game session.
     */
    public void playFromDatabase() {
        List<String> names = boardRepository.listBoardNames();
        if (names.isEmpty()) {
            out.println("\nNo saved boards found in the database. Use option 4 to create one!");
            return;
        }

        out.println("\n--- Saved Boards in Database ---");
        for (int i = 0; i < names.size(); i++) {
            out.println("  " + (i + 1) + ". " + names.get(i));
        }

        out.print("Select board by name or number: ");
        String input = scanner.nextLine().trim();
        String selected = input;
        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < names.size()) {
                selected = names.get(idx);
            }
        } catch (NumberFormatException ignored) {}

        Board board = boardRepository.loadBoard(selected);
        if (board == null) {
            out.println("Could not load board '" + selected + "'.");
            return;
        }

        List<String> errors = board.validate();
        if (!errors.isEmpty()) {
            out.println("Warning: Board has validation warnings:");
            for (String err : errors) out.println("  - " + err);
        }

        GameSession session = new GameSession(board, selected, resultRepository, scanner, out);
        session.play();
    }

    /**
     * Opens the interactive board editor for creating and saving boards.
     */
    public void openBoardEditor() {
        BoardEditor editor = new BoardEditor(boardRepository, scanner, out);
        editor.run();
    }

    /**
     * Queries and displays recent match records from the relational database.
     */
    public void showMatchHistory() {
        out.println("\n--- Match History (Recent Games from Database) ---");
        var results = resultRepository.getRecentGames(10);
        if (results.isEmpty()) {
            out.println("No games recorded in database yet.");
        } else {
            out.println(String.format("%-4s  %-14s  %-12s  %-10s  %-8s  %-10s",
                    "ID", "WINNER", "BOARD", "MOVES", "TIME", "DATE"));
            out.println("----------------------------------------------------------------------");
            for (var r : results) {
                out.println(r.toString());
            }
        }
    }

    /**
     * Lists all board layouts stored in the relational database.
     */
    public void showSavedBoards() {
        out.println("\n--- Saved Boards in Database ---");
        List<String> names = boardRepository.listBoardNames();
        if (names.isEmpty()) {
            out.println("No boards currently saved.");
        } else {
            for (String name : names) {
                Board b = boardRepository.loadBoard(name);
                String dims = b != null ? "(" + b.getRows() + "x" + b.getCols() + ", " + b.getVehicles().size() + " vehicles)" : "";
                out.println("  * " + name + " " + dims);
            }
        }
    }

    /**
     * Displays a thorough guide to the game rules, sliding block mechanics, and coordinate format.
     */
    public void showRulesAndHelp() {
        out.println("\n======================================================================");
        out.println("                      RUSH HOUR 2-PERSON RULES                        ");
        out.println("======================================================================");
        out.println("""
                1. BOARD & DIMENSIONS:
                   - Played on an NxM grid (default N=6 rows, M=12 columns).
                   - Rows are numbered 1..N; columns are lettered a..M (e.g. 'a' through 'l').
                   - Core game engine internally maps these to 0-indexed Position(row, col).

                2. HERO CARS & EXIT CONDITIONS:
                   - Human controls Hero Car 'A' (horizontal), aiming for the RIGHT edge.
                   - Machine controls Hero Car 'B' (horizontal), aiming for the LEFT edge.
                   - The cars do NOT need to share the same row axis.
                   - Terminal winning condition: successfully slide your Hero Car out of
                     the grid boundaries through its designated margin exit.

                3. CONTIGUOUS SLIDING RULES:
                   - During a turn, you may slide ANY vehicle on the board along its fixed axis.
                   - Long slides are allowed: slide any number of contiguous empty cells!
                   - Ray-cast collision check: vehicles cannot jump over each other, overlap,
                     rotate, or move outside board boundaries (except hero cars exiting).

                4. MACHINE OPPONENT ALGORITHM:
                   - The AI enumerates all legal moves reachable in 1 turn across all vehicles.
                   - It chooses one move with uniform random probability (1/K).

                5. COMMAND SYNTAX DURING GAMEPLAY:
                   - Move syntax:  <id> <direction> <steps>   (e.g. 'A right 2', '1 down 1')
                   - Direction aliases: r (right), l (left), u (up), d (down)
                   - Coordinate selection:  <coord> <direction> <steps> (e.g. 'j2 right 2')
                   - Auxiliary commands:
                       'board' - redraw current board
                       'help'  - display command help
                       'quit'  - forfeit / abandon match
                """);
    }
}
