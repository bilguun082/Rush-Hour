package org.example.rushhour.pattern.state;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.HumanConsoleStrategy;
import org.example.rushhour.ui.MoveParser;

/**
 * <strong>State Pattern</strong> — Concrete state for the human player's turn.
 *
 * <h3>Turn flow</h3>
 * <ol>
 *   <li>Display the current board via {@link TurnContext#showBoard}.</li>
 *   <li>Display the help hint.</li>
 *   <li>Read a command line from the console via {@link TurnContext#readCommand}.</li>
 *   <li>Handle special commands ({@code board}, {@code help}, {@code quit}).</li>
 *   <li>Attempt to parse the input as a move using
 *       {@link org.example.rushhour.ui.MoveParser}.</li>
 *   <li>Validate the parsed move with {@link org.example.rushhour.model.Board#canMove}.</li>
 *   <li>If valid: apply the move, check win condition, transition state.</li>
 *   <li>If invalid: display an error and restart the loop at step 3.</li>
 * </ol>
 *
 * <p>The retry loop is entirely contained in this class, keeping the game session
 * free of turn-specific logic.
 */
public class HumanTurnState implements GameTurnState {

    /** Strategy used to read raw input from the console. */
    private final HumanConsoleStrategy inputStrategy;

    /** The machine state to transition to after a successful human move. */
    private MachineTurnState machineTurnState;

    /** Parser that converts text commands to {@link Move} objects. */
    private final MoveParser moveParser = new MoveParser();

    /** Logger for move and error events. */
    private final GameLogger log = GameLogger.getInstance();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a HumanTurnState backed by the given console input strategy.
     *
     * @param inputStrategy the strategy that reads from the console (must not be {@code null})
     */
    public HumanTurnState(HumanConsoleStrategy inputStrategy) {
        this.inputStrategy = inputStrategy;
    }

    /**
     * Sets the machine state to transition to after a successful human turn.
     * Called by the game session after both states are constructed.
     *
     * @param machineTurnState the machine turn state (must not be {@code null})
     */
    public void setMachineTurnState(MachineTurnState machineTurnState) {
        this.machineTurnState = machineTurnState;
    }

    // -------------------------------------------------------------------------
    // GameTurnState
    // -------------------------------------------------------------------------

    /**
     * Runs the human player's turn loop.
     *
     * <p>The loop continues until the player enters a valid move, types {@code quit},
     * or the input stream closes. Special commands ({@code board}, {@code help}) are
     * handled inside the loop without consuming a turn.
     *
     * @param state   the mutable game state
     * @param context the game session used for display and state transitions
     */
    @Override
    public void handleTurn(GameState state, TurnContext context) {
        context.showBoard(state);
        context.showMessage(getHint());

        while (true) {
            String input = context.readCommand("  Your move: ");
            if (input == null) return; // end of stream

            // Special commands that don't consume a turn
            if (input.equalsIgnoreCase("board")) { context.showBoard(state); continue; }
            if (input.equalsIgnoreCase("help"))  { context.showMessage(getHelp()); continue; }
            if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                context.showMessage("Quitting current game.");
                return;
            }

            // Attempt to parse as a move
            Move move = moveParser.parse(input, state.getBoard());
            if (move == null) {
                String reason = moveParser.getLastError();
                log.invalidMove(state.getCurrentPlayer().getName(), input, reason);
                context.showError("Invalid input: " + reason + "  (type 'help' for usage)");
                continue;
            }

            // Validate the move against the board
            if (!state.getBoard().canMove(move.vehicle(), move.delta())) {
                String reason = "path is blocked or out of bounds";
                log.invalidMove(state.getCurrentPlayer().getName(), input, reason);
                context.showError("Illegal move: " + reason);
                continue;
            }

            // Apply the valid move
            state.getBoard().applyMove(move);
            log.movePlayed(state.getCurrentPlayer().getName(), move.toString(), state.getTotalMoves() + 1);
            context.onMovePlayed(move, state);

            // Check win condition for human (car A)
            if (state.getBoard().isPlayerAWinner()) {
                state.recordWin(state.getPlayerA());
                context.setState(new GameOverState());
                context.onGameOver(state);
                return;
            }

            // Hand off to machine
            state.switchTurn();
            context.setState(machineTurnState);
            return;
        }
    }

    /**
     * Returns a one-line hint displayed at the start of each human turn.
     *
     * @return the hint string
     */
    private String getHint() {
        return "  Commands: <id> <direction> <steps>  |  board  |  help  |  quit";
    }

    /**
     * Returns a multi-line help string explaining all valid commands.
     *
     * @return the help text
     */
    private String getHelp() {
        return """
                --- Help ---
                Move a vehicle:  <id> <direction> <steps>
                  id        : vehicle identifier (A, B, C, 1, 2, ...)
                  direction : right | left | up | down
                  steps     : positive integer (e.g. 1, 2, 3)
                  Example   : A right 2   (slide car A two cells to the right)
                  Example   : C down 1   (slide obstacle C one cell down)
                Special:
                  board  – redisplay the current board
                  help   – show this message
                  quit   – abandon the current game
                """;
    }

    /** {@inheritDoc} */
    @Override
    public String getStatusLabel() {
        return "Human's turn";
    }

    /**
     * Returns the underlying console input strategy (used for testing).
     *
     * @return the {@link HumanConsoleStrategy}
     */
    public HumanConsoleStrategy getInputStrategy() { return inputStrategy; }
}
