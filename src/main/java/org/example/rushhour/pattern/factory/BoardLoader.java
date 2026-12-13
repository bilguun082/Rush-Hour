package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.Board;

/**
 * Factory Method Pattern - Abstract board loader.
 */
public abstract class BoardLoader {

    /**
 * Loads and returns a fully-initialised Board ready for play.
 * @return a valid, playable Board
 */
    public abstract Board load();
}
