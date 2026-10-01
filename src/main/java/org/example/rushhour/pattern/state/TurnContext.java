package org.example.rushhour.pattern.state;

import org.example.rushhour.model.GameState;
import org.example.rushhour.model.Move;

/**
 * Context interface that a concrete {@link GameTurnState} uses to request
 * a state transition on the owning controller.
 *
 * <p>Keeping this as a separate interface avoids a circular dependency between
 * the state package and the UI controller package.
 */
public interface TurnContext {

    /** Transitions to the supplied next state. */
    void setState(GameTurnState nextState);

    /** Called when a move has been successfully applied; refreshes the UI. */
    void onMovePlayed(Move move, GameState state);

    /** Called when the game reaches a terminal state. */
    void onGameOver(GameState state);
}
