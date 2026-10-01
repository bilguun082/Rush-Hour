package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.HumanInputStrategy;

/**
 * Concrete State — Human player's turn.
 *
 * <p>Delegates move selection to the {@link HumanInputStrategy} which blocks until
 * the JavaFX UI posts a move onto the strategy's internal queue.
 * Once a valid move is obtained the board is updated, win conditions are checked,
 * and the context transitions to {@link MachineTurnState} (or {@link GameOverState}).
 *
 * <p>The {@link MachineTurnState} reference is set via {@link #setMachineTurnState}
 * after both states are constructed, avoiding circular constructor dependencies.
 */
public class HumanTurnState implements GameTurnState {

    private final HumanInputStrategy inputStrategy;
    private MachineTurnState         machineTurnState;

    public HumanTurnState(HumanInputStrategy inputStrategy) {
        this.inputStrategy = inputStrategy;
    }

    /** Called by the controller after creating both states. */
    public void setMachineTurnState(MachineTurnState machineTurnState) {
        this.machineTurnState = machineTurnState;
    }

    @Override
    public void handleTurn(GameState state, TurnContext context) {
        Move move = inputStrategy.selectMove(state);
        if (move == null) return; // interrupted

        // Validate the move — if invalid, do not switch turn; caller loop retries
        if (!state.getBoard().canMove(move.vehicle(), move.delta())) {
            return;
        }

        state.getBoard().applyMove(move);
        context.onMovePlayed(move, state);

        // Check win condition for Player A
        if (state.getBoard().isPlayerAWinner()) {
            state.recordWin(state.getPlayerA());
            context.setState(new GameOverState());
            context.onGameOver(state);
            return;
        }

        // Switch to AI turn
        state.switchTurn();
        context.setState(machineTurnState);
    }

    @Override
    public String getStatusLabel() {
        return "Your turn — click a vehicle then press a direction";
    }

    public HumanInputStrategy getInputStrategy() { return inputStrategy; }
}
