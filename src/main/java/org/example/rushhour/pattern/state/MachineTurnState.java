package org.example.rushhour.pattern.state;

import org.example.rushhour.logging.GameLogger;
import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;
import org.example.rushhour.pattern.strategy.RandomAiStrategy;

// State Pattern - Concrete state for the AI machine player's turn.
public class MachineTurnState implements GameTurnState {

    private final RandomAiStrategy aiStrategy = new RandomAiStrategy();

    private HumanTurnState humanTurnState;

    private final GameLogger log = GameLogger.getInstance();
    public MachineTurnState() { }

    // Sets the human turn state to return to after the machine has moved.
    public void setHumanTurnState(HumanTurnState humanTurnState) {
        this.humanTurnState = humanTurnState;
    }
    // GameTurnState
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

    @Override
    public String getStatusLabel() { return "Machine's turn"; }
}
