package org.example.rushhour.pattern.factory;

/**
 * Factory Method Pattern - Static factory selector that chooses the appropriate BoardLoader at runtime.
 */
public class BoardLoaderFactory {

    /**
 * Classpath path to the JSON board resource.
 */
    private static final String JSON_RESOURCE = "default_board.json";

    /**
 * Classpath path to the TXT board resource.
 */
    private static final String TXT_RESOURCE  = "default_board.txt";

    /**
 * Private constructor - utility class, not instantiable.
 */
    private BoardLoaderFactory() { }

    /**
 * Creates and returns the best available BoardLoader based on classpath resource availability.
 * @return a concrete BoardLoader ready to call BoardLoader.load()
 */
    public static BoardLoader create() {
        if (resourceExists(JSON_RESOURCE)) return new JsonBoardLoader(JSON_RESOURCE);
        if (resourceExists(TXT_RESOURCE))  return new TxtBoardLoader(TXT_RESOURCE);
        return new DefaultBoardLoader();
    }

    /**
 * Returns a JsonBoardLoader for the specified classpath resource path.
 * @param resourcePath classpath-relative path to the JSON file
 * @return a new JsonBoardLoader
 */
    public static BoardLoader createJson(String resourcePath) {
        return new JsonBoardLoader(resourcePath);
    }

    /**
 * Returns a TxtBoardLoader for the specified classpath resource path.
 * @param resourcePath classpath-relative path to the TXT file
 * @return a new TxtBoardLoader
 */
    public static BoardLoader createTxt(String resourcePath) {
        return new TxtBoardLoader(resourcePath);
    }

    /**
 * Returns a DefaultBoardLoader unconditionally.
 * @return a new DefaultBoardLoader
 */
    public static BoardLoader createDefault() {
        return new DefaultBoardLoader();
    }

    /**
 * Checks whether the given path resolves to a non-null classpath resource.
 * @param path the classpath-relative path to check
 * @return true if the resource exists on the classpath
 */
    private static boolean resourceExists(String path) {
        return BoardLoaderFactory.class.getClassLoader().getResource(path) != null;
    }
}
