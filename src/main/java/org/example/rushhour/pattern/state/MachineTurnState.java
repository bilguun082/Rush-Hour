package org.example.rushhour.pattern.state;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.RandomAiStrategy;

/**
 * State Pattern - Concrete state for the AI machine player's turn.
 */
public class MachineTurnState implements GameTurnState {

    /**
 * The AI move selection strategy.
 */
    private final RandomAiStrategy aiStrategy = new RandomAiStrategy();

    /**
 * The human turn state to transition back to after the machine moves.
 */
    private HumanTurnState humanTurnState;

    /**
 * Logger for move events.
 */
    private final GameLogger log = GameLogger.getInstance();
    // Constructor
    /**
 * Creates a MachineTurnState.
 */
    public MachineTurnState() { }

    /**
 * Sets the human turn state to return to after the machine has moved.
 * @param humanTurnState the human state (must not be null)
 */
    public void setHumanTurnState(HumanTurnState humanTurnState) {
        this.humanTurnState = humanTurnState;
    }
    // GameTurnState
    /**
 * Executes the machine player's turn.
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

    /**
 * Returns the status label.
 */
    @Override
    public String getStatusLabel() { return "Machine's turn"; }
}
