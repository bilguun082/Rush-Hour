package org.example.rushhour.ui;

import org.example.rushhour.model.Board;
import org.example.rushhour.model.Orientation;
import org.example.rushhour.model.Position;
import org.example.rushhour.model.Vehicle;
import org.example.rushhour.pattern.factory.BoardLoaderFactory;
import org.example.rushhour.repository.BoardRepository;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interactive command-line 2-person game board editor.
 *
 * <p><strong>Key Capabilities:</strong></p>
 * <ul>
 *   <li>Create custom N&times;M boards (configurable rows and columns)</li>
 *   <li>Add vehicles with validation against grid bounds and overlap collisions</li>
 *   <li>Remove vehicles by single-character identifier</li>
 *   <li>Full board validation (ensuring Hero Cars A and B exist horizontally and without collisions)</li>
 *   <li>Persist edited boards to the embedded H2 relational database via {@link BoardRepository}</li>
 *   <li>Load existing boards from database or external files (.json / .txt)</li>
 * </ul>
 */
public class BoardEditor {

    /** Current board being constructed or edited. */
    private Board currentBoard;

    /** Repository for saving and loading boards in the relational database. */
    private final BoardRepository repository;

    /** Renderer for displaying boards in the terminal. */
    private final BoardRenderer renderer;

    /** Input scanner for user commands. */
    private final Scanner scanner;

    /** Output stream for displaying messages. */
    private final PrintStream out;

    /**
     * Constructs a {@code BoardEditor} with specified dependencies.
     *
     * @param repository database repository for board persistence
     * @param scanner    input scanner
     * @param out        output stream
     */
    public BoardEditor(BoardRepository repository, Scanner scanner, PrintStream out) {
        this.repository = repository;
        this.scanner = scanner;
        this.out = out;
        this.renderer = new BoardRenderer();
        // Initialize with default board
        this.currentBoard = BoardLoaderFactory.createDefault().load();
    }

    /**
     * Returns the currently active board in the editor.
     *
     * @return active {@link Board}
     */
    public Board getCurrentBoard() {
        return currentBoard;
    }

    /**
     * Sets the active board in the editor.
     *
     * @param board new board to edit
     */
    public void setCurrentBoard(Board board) {
        this.currentBoard = board;
    }

    /**
     * Runs the interactive command loop for the board editor.
     */
    public void run() {
        out.println("\n=======================================================");
        out.println("            RUSH HOUR 2-PERSON BOARD EDITOR            ");
        out.println("=======================================================");

        boolean editing = true;
        while (editing) {
            printEditorMenu();
            out.print("Editor > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice.toLowerCase()) {
                case "1" -> showBoard();
                case "2" -> createNewBoard();
                case "3" -> addVehiclePrompt();
                case "4" -> removeVehiclePrompt();
                case "5" -> validateCurrentBoard();
                case "6" -> saveBoardToDatabase();
                case "7" -> loadBoardFromDatabase();
                case "8" -> listSavedBoards();
                case "9" -> resetToDefault();
                case "0", "exit", "quit" -> {
                    out.println("Exiting Board Editor.");
                    editing = false;
                }
                default -> out.println("Unknown option. Please choose 0-9.");
            }
        }
    }

    /**
     * Prints the editor action menu to the output stream.
     */
    private void printEditorMenu() {
        out.println("\nOptions:");
        out.println("  1. Display current board");
        out.println("  2. Create new blank board (set rows N and columns M)");
        out.println("  3. Add a vehicle");
        out.println("  4. Remove a vehicle by ID");
        out.println("  5. Validate current board configuration");
        out.println("  6. Save board to Database");
        out.println("  7. Load board from Database");
        out.println("  8. List boards stored in Database");
        out.println("  9. Reset to default board");
        out.println("  0. Back to Main Menu");
    }

    /**
     * Displays the current board and vehicle legend.
     */
    public void showBoard() {
        out.println("\n--- Current Board State (" + currentBoard.getRows() + "x" + currentBoard.getCols() + ") ---");
        renderer.render(currentBoard, out);
    }

    /**
     * Prompts the user for dimensions and initializes a new empty N&times;M board.
     */
    public void createNewBoard() {
        out.println("\n--- Create New Board ---");
        out.print("Enter number of rows (N, default 6): ");
        String rStr = scanner.nextLine().trim();
        int rows = rStr.isEmpty() ? 6 : Integer.parseInt(rStr);

        out.print("Enter number of columns (M, default 12): ");
        String cStr = scanner.nextLine().trim();
        int cols = cStr.isEmpty() ? 12 : Integer.parseInt(cStr);

        if (rows < 2 || cols < 4) {
            out.println("Error: Board must be at least 2 rows by 4 columns.");
            return;
        }

        this.currentBoard = new Board(new ArrayList<>(), rows, cols);
        out.println("Created new empty " + rows + "x" + cols + " board.");
        showBoard();
    }

    /**
     * Prompts the user to add a vehicle to the current board.
     */
    public void addVehiclePrompt() {
        out.println("\n--- Add Vehicle ---");
        out.print("Vehicle ID (A=Hero Car A, B=Hero Car B, or 1-9, C-Z): ");
        String idStr = scanner.nextLine().trim();
        if (idStr.isEmpty()) {
            out.println("ID cannot be empty.");
            return;
        }
        char id = idStr.charAt(0);

        if (currentBoard.getVehicleById(id).isPresent()) {
            out.println("Error: A vehicle with ID '" + id + "' already exists! Remove it first.");
            return;
        }

        out.print("Head coordinate (e.g. 'a1', 'b2', 'j2'): ");
        String coordStr = scanner.nextLine().trim();
        Position head;
        try {
            head = CoordinateParser.parseCoordinate(coordStr);
        } catch (Exception e) {
            out.println("Invalid coordinate: " + e.getMessage());
            return;
        }

        out.print("Orientation (H for Horizontal, V for Vertical): ");
        String orientStr = scanner.nextLine().trim().toUpperCase();
        Orientation orientation = orientStr.startsWith("V") ? Orientation.VERTICAL : Orientation.HORIZONTAL;

        out.print("Length (e.g. 2 or 3, default 2): ");
        String lenStr = scanner.nextLine().trim();
        int length = lenStr.isEmpty() ? 2 : Integer.parseInt(lenStr);

        boolean isTarget = (id == 'A' || id == 'B');
        if (!isTarget) {
            out.print("Is target/hero car? (y/N): ");
            String tStr = scanner.nextLine().trim();
            isTarget = tStr.equalsIgnoreCase("y") || tStr.equalsIgnoreCase("yes");
        }

        Vehicle vehicle = new Vehicle(id, head, length, orientation, isTarget);

        // Validation against bounds and collisions
        for (Position pos : vehicle.getOccupiedPositions()) {
            if (!currentBoard.inBounds(pos)) {
                out.println("Error: Vehicle cell " + CoordinateParser.formatCoordinate(pos)
                        + " falls outside board boundaries!");
                return;
            }
            if (currentBoard.getCell(pos.row(), pos.col()) != '\0') {
                char occupant = currentBoard.getCell(pos.row(), pos.col());
                out.println("Error: Cell " + CoordinateParser.formatCoordinate(pos)
                        + " is already occupied by vehicle '" + occupant + "'!");
                return;
            }
        }

        currentBoard.addVehicle(vehicle);
        out.println("Vehicle '" + id + "' added successfully.");
        showBoard();
    }

    /**
     * Prompts the user to remove a vehicle by ID.
     */
    public void removeVehiclePrompt() {
        out.println("\n--- Remove Vehicle ---");
        out.print("Enter ID of vehicle to remove: ");
        String idStr = scanner.nextLine().trim();
        if (idStr.isEmpty()) return;
        char id = idStr.charAt(0);

        boolean removed = currentBoard.removeVehicle(id);
        if (removed) {
            out.println("Vehicle '" + id + "' removed successfully.");
            showBoard();
        } else {
            out.println("No vehicle found with ID '" + id + "'.");
        }
    }

    /**
     * Validates the active board against game rules and prints diagnostic messages.
     *
     * @return {@code true} if the board is valid and ready for gameplay
     */
    public boolean validateCurrentBoard() {
        out.println("\n--- Validating Board ---");
        List<String> errors = currentBoard.validate();
        if (errors.isEmpty()) {
            out.println("VALIDATION PASSED: The board is ready for gameplay!");
            return true;
        } else {
            out.println("VALIDATION FAILED with " + errors.size() + " issue(s):");
            for (String err : errors) {
                out.println("  - " + err);
            }
            return false;
        }
    }

    /**
     * Saves the current board into the relational database under a user-defined name.
     */
    public void saveBoardToDatabase() {
        out.println("\n--- Save Board to Database ---");
        if (!validateCurrentBoard()) {
            out.print("Board has validation errors. Do you still want to save? (y/N): ");
            String ans = scanner.nextLine().trim();
            if (!ans.equalsIgnoreCase("y")) {
                out.println("Save aborted.");
                return;
            }
        }

        out.print("Enter unique name for this board layout: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            out.println("Name cannot be empty.");
            return;
        }

        boolean ok = repository.saveBoard(name, currentBoard);
        if (ok) {
            out.println("SUCCESS: Board '" + name + "' saved into local SQL database.");
        } else {
            out.println("FAILURE: Could not save board to database.");
        }
    }

    /**
     * Loads a named board layout from the relational database into the editor.
     */
    public void loadBoardFromDatabase() {
        out.println("\n--- Load Board from Database ---");
        List<String> names = repository.listBoardNames();
        if (names.isEmpty()) {
            out.println("No saved boards found in database.");
            return;
        }

        out.println("Saved boards in database:");
        for (int i = 0; i < names.size(); i++) {
            out.println("  " + (i + 1) + ". " + names.get(i));
        }

        out.print("Enter board name or number to load: ");
        String input = scanner.nextLine().trim();
        String selectedName = input;
        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < names.size()) {
                selectedName = names.get(idx);
            }
        } catch (NumberFormatException ignored) {}

        Board loaded = repository.loadBoard(selectedName);
        if (loaded != null) {
            this.currentBoard = loaded;
            out.println("SUCCESS: Loaded board '" + selectedName + "'.");
            showBoard();
        } else {
            out.println("Error: Board '" + selectedName + "' not found.");
        }
    }

    /**
     * Lists all saved board layout names currently in the database.
     */
    public void listSavedBoards() {
        out.println("\n--- Stored Boards in Database ---");
        List<String> names = repository.listBoardNames();
        if (names.isEmpty()) {
            out.println("No boards stored yet.");
        } else {
            for (String name : names) {
                out.println("  * " + name);
            }
        }
    }

    /**
     * Resets the active board to the default 6&times;12 layout.
     */
    public void resetToDefault() {
        this.currentBoard = BoardLoaderFactory.createDefault().load();
        out.println("Board reset to default layout.");
        showBoard();
    }
}
