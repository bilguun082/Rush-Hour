package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.Board;

/**
 * <strong>Factory Method Pattern</strong> — Abstract board loader.
 *
 * <p>Concrete subclasses each implement a different loading strategy:
 * <ul>
 *   <li>{@link DefaultBoardLoader} – hardcoded 6×12 default layout, used when
 *       no external file is provided.</li>
 *   <li>{@link JsonBoardLoader}    – parses a {@code .json} file from the classpath.</li>
 *   <li>{@link TxtBoardLoader}     – parses a simple text-grid {@code .txt} file.</li>
 * </ul>
 *
 * <p>The static {@link BoardLoaderFactory} selects the appropriate concrete loader
 * at runtime.  Adding a new format (e.g., XML) requires only a new subclass —
 * existing code is unmodified (Open/Closed Principle).
 *
 * <h3>Contract</h3>
 * Every implementation of {@link #load()} must return a {@link Board} where:
 * <ul>
 *   <li>Exactly one horizontal vehicle with id {@code 'A'} exists.</li>
 *   <li>Exactly one horizontal vehicle with id {@code 'B'} exists.</li>
 *   <li>No two vehicles occupy the same cell.</li>
 * </ul>
 */
public abstract class BoardLoader {

    /**
     * Loads and returns a fully-initialised {@link Board} ready for play.
     *
     * <p>Implementations must guarantee the board contract described in the
     * class-level documentation. If the source is missing or malformed,
     * implementations should fall back to the {@link DefaultBoardLoader}.
     *
     * @return a valid, playable {@link Board}
     */
    public abstract Board load();
}
