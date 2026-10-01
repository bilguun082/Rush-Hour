package org.example.rushhour.pattern.factory;

import org.example.rushhour.model.Board;

/**
 * Factory Method Pattern — Abstract board loader.
 *
 * <p>Concrete subclasses:
 * <ul>
 *   <li>{@link DefaultBoardLoader} – hardcoded default 6×12 layout</li>
 *   <li>{@link JsonBoardLoader}    – loads layout from a JSON file on the classpath</li>
 * </ul>
 *
 * <p>The {@link BoardLoaderFactory} static helper selects the appropriate
 * concrete loader based on runtime availability of the resource file.
 */
public abstract class BoardLoader {

    /**
     * Loads and returns a fully-initialised {@link Board}.
     * Implementations must ensure:
     * <ul>
     *   <li>Car 'A' (HORIZONTAL, length 2) is on row {@value Board#EXIT_ROW} near the right edge.</li>
     *   <li>Car 'B' (HORIZONTAL, length 2) is on row {@value Board#EXIT_ROW} near the left edge.</li>
     *   <li>No two vehicles occupy the same cell.</li>
     * </ul>
     */
    public abstract Board load();
}
