package org.example.rushhour.pattern.factory;

/**
 * Static factory selector — chooses the appropriate {@link BoardLoader} at runtime.
 *
 * <p>Resolution order:
 * <ol>
 *   <li>If {@code default_board.json} is found on the classpath → {@link JsonBoardLoader}</li>
 *   <li>Otherwise → {@link DefaultBoardLoader} (hardcoded layout)</li>
 * </ol>
 *
 * <p>This is the Factory Method pattern: the static {@link #create()} method is
 * the factory method that returns the correct concrete {@link BoardLoader} subtype.
 */
public class BoardLoaderFactory {

    private static final String DEFAULT_JSON_RESOURCE = "default_board.json";

    private BoardLoaderFactory() {} // utility class

    /**
     * Creates and returns the best available {@link BoardLoader}.
     */
    public static BoardLoader create() {
        if (resourceExists(DEFAULT_JSON_RESOURCE)) {
            return new JsonBoardLoader(DEFAULT_JSON_RESOURCE);
        }
        return new DefaultBoardLoader();
    }

    /** Creates a JSON loader for a specific resource path. */
    public static BoardLoader createJson(String resourcePath) {
        return new JsonBoardLoader(resourcePath);
    }

    /** Always returns the hardcoded default loader. */
    public static BoardLoader createDefault() {
        return new DefaultBoardLoader();
    }

    private static boolean resourceExists(String path) {
        return BoardLoaderFactory.class.getClassLoader().getResource(path) != null;
    }
}
