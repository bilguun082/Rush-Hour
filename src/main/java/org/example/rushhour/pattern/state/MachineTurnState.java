package org.example.rushhour.pattern.state;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.RandomAiStrategy;

/**
 * <strong>State Pattern</strong> — Concrete state for the AI machine player's turn.
 *
 * <h3>Turn flow</h3>
 * <ol>
 *   <li>Display a "machine is thinking…" message.</li>
 *   <li>Invoke {@link RandomAiStrategy#selectMove} to obtain a randomly selected
 *       legal move (or {@code null} if the board is completely locked).</li>
 *   <li>If {@code null}: skip the turn and hand back to the human.</li>
 *   <li>Apply the selected move, check for a win, transition state.</li>
 * </ol>
 *
 * <p>The {@link HumanTurnState} reference is injected after construction via
 * {@link #setHumanTurnState(HumanTurnState)}, breaking the circular dependency
 * between the two concrete state objects.
 */
public class MachineTurnState implements GameTurnState {

    /** The AI move selection strategy. */
    private final RandomAiStrategy aiStrategy = new RandomAiStrategy();

    /**
     * The human turn state to transition back to after the machine moves.
     * Set via {@link #setHumanTurnState(HumanTurnState)} after construction.
     */
    private HumanTurnState humanTurnState;

    /** Logger for move events. */
    private final GameLogger log = GameLogger.getInstance();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a MachineTurnState.
     * Call {@link #setHumanTurnState(HumanTurnState)} before the first turn.
     */
    public MachineTurnState() { }

    /**
     * Sets the human turn state to return to after the machine has moved.
     *
     * @param humanTurnState the human state (must not be {@code null})
     */
    public void setHumanTurnState(HumanTurnState humanTurnState) {
        this.humanTurnState = humanTurnState;
    }

    // -------------------------------------------------------------------------
    // GameTurnState
    // -------------------------------------------------------------------------

    /**
     * Executes the machine player's turn.
     *
     * <p>If the AI has no legal moves (extremely rare on a standard board),
     * the turn is skipped and control returns to the human immediately.
     *
     * @param state   the mutable game state
     * @param context the game session used for display and state transitions
     */
    @Override
    public void handleTurn(GameState state, TurnContext context) {
        context.showMessage("\n  [AI] Thinking…");

        Move move = aiStrategy.selectMove(state);

        if (move == null) {
            context.showMessage("  [AI] No legal moves available — skipping turn.");
            state.switchTurn();
            context.setState(humanTurnState);
            return;
        }

        state.getBoard().applyMove(move);
        log.movePlayed(state.getCurrentPlayer().getName(), move.toString(), state.getTotalMoves() + 1);
        context.showMessage("  [AI] played: " + move);
        context.onMovePlayed(move, state);

        // Check win condition for AI (car B)
        if (state.getBoard().isPlayerBWinner()) {
            state.recordWin(state.getPlayerB());
            context.setState(new GameOverState());
            context.onGameOver(state);
            return;
        }

        // Return control to human
        state.switchTurn();
        context.setState(humanTurnState);
    }

    /** {@inheritDoc} */
    @Override
    public String getStatusLabel() { return "Machine's turn"; }
}
