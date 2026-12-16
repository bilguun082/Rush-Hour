package org.example.rushhour.pattern.state;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.HumanConsoleStrategy;
import org.example.rushhour.ui.MoveParser;

// State Pattern - Concrete state for the human player's turn.
public class HumanTurnState implements GameTurnState {

    private final HumanConsoleStrategy inputStrategy;
    private MachineTurnState machineTurnState;
    private final MoveParser moveParser = new MoveParser();
    private final GameLogger log = GameLogger.getInstance();
    // Constructor
    public HumanTurnState(HumanConsoleStrategy inputStrategy) {
        this.inputStrategy = inputStrategy;
    }
    public void setMachineTurnState(MachineTurnState machineTurnState) {
        this.machineTurnState = machineTurnState;
    }

    // GameTurnState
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

    // Returns a one-line hint displayed at the start of each human turn.
    private String getHint() {
        return "  Commands: <id> <direction> <steps>  |  board  |  help  |  quit";
    }

    // Returns a multi-line help string explaining all valid commands.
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

    // Returns the status label.
    @Override
    public String getStatusLabel() {
        return "Human's turn";
    }

    // Returns the underlying console input strategy (used for testing).
    public HumanConsoleStrategy getInputStrategy() { return inputStrategy; }
}
