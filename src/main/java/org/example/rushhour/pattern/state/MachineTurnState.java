package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.RandomAiStrategy;

/**
 * Concrete State — AI (machine) player's turn.
 *
 * <p>Invokes the {@link RandomAiStrategy} to select a uniformly random legal
 * move, applies it, checks win conditions, and transitions back to
 * {@link HumanTurnState} (or {@link GameOverState}).
 *
 * <p>The {@link HumanTurnState} reference is injected at construction time
 * by the {@link org.example.rushhour.ui.GameController}, avoiding any circular
 * dependency between the state objects.
 */
public class MachineTurnState implements GameTurnState {

    private final RandomAiStrategy aiStrategy    = new RandomAiStrategy();
    private final HumanTurnState   humanTurnState;

    public MachineTurnState(HumanTurnState humanTurnState) {
        this.humanTurnState = humanTurnState;
    }

    @Override
    public void handleTurn(GameState state, TurnContext context) {
        Move move = aiStrategy.selectMove(state);

        if (move == null) {
            // AI is completely locked — skip turn (very rare on standard board)
            state.switchTurn();
            context.setState(humanTurnState);
            return;
        }

        state.getBoard().applyMove(move);
        context.onMovePlayed(move, state);

        // Check win condition for Player B
        if (state.getBoard().isPlayerBWinner()) {
            state.recordWin(state.getPlayerB());
            context.setState(new GameOverState());
            context.onGameOver(state);
            return;
        }

        // Switch back to human turn
        state.switchTurn();
        context.setState(humanTurnState);
    }

    @Override
    public String getStatusLabel() { return "AI is thinking…"; }
}
