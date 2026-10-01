package org.example.rushhour.pattern.factory;

/**
 * <strong>Factory Method Pattern</strong> — Static factory selector that
 * chooses the appropriate {@link BoardLoader} at runtime.
 *
 * <h3>Resolution order</h3>
 * <ol>
 *   <li>If {@code default_board.json} is found on the classpath → {@link JsonBoardLoader}.</li>
 *   <li>If {@code default_board.txt}  is found on the classpath → {@link TxtBoardLoader}.</li>
 *   <li>Otherwise → {@link DefaultBoardLoader} (hardcoded fallback).</li>
 * </ol>
 *
 * <p>This is the entry point for the Factory Method pattern: {@link #create()} is
 * the <em>factory method</em> that returns the correct concrete {@link BoardLoader}
 * subtype without the caller needing to know which one.
 */
public class BoardLoaderFactory {

    /** Classpath path to the JSON board resource. */
    private static final String JSON_RESOURCE = "default_board.json";

    /** Classpath path to the TXT board resource. */
    private static final String TXT_RESOURCE  = "default_board.txt";

    /** Private constructor — utility class, not instantiable. */
    private BoardLoaderFactory() { }

    /**
     * Creates and returns the best available {@link BoardLoader} based on
     * classpath resource availability.
     *
     * @return a concrete {@link BoardLoader} ready to call {@link BoardLoader#load()}
     */
    public static BoardLoader create() {
        if (resourceExists(JSON_RESOURCE)) return new JsonBoardLoader(JSON_RESOURCE);
        if (resourceExists(TXT_RESOURCE))  return new TxtBoardLoader(TXT_RESOURCE);
        return new DefaultBoardLoader();
    }

    /**
     * Returns a {@link JsonBoardLoader} for the specified classpath resource path.
     *
     * @param resourcePath classpath-relative path to the JSON file
     * @return a new {@link JsonBoardLoader}
     */
    public static BoardLoader createJson(String resourcePath) {
        return new JsonBoardLoader(resourcePath);
    }

    /**
     * Returns a {@link TxtBoardLoader} for the specified classpath resource path.
     *
     * @param resourcePath classpath-relative path to the TXT file
     * @return a new {@link TxtBoardLoader}
     */
    public static BoardLoader createTxt(String resourcePath) {
        return new TxtBoardLoader(resourcePath);
    }

    /**
     * Returns a {@link DefaultBoardLoader} unconditionally.
     *
     * @return a new {@link DefaultBoardLoader}
     */
    public static BoardLoader createDefault() {
        return new DefaultBoardLoader();
    }

    /**
     * Checks whether the given path resolves to a non-null classpath resource.
     *
     * @param path the classpath-relative path to check
     * @return {@code true} if the resource exists on the classpath
     */
    private static boolean resourceExists(String path) {
        return BoardLoaderFactory.class.getClassLoader().getResource(path) != null;
    }
}
