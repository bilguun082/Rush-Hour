package org.example.rushhour.ui.gui;

import javafx.application.Application;

/**
 * Bootstrap launcher for the JavaFX GUI application.
 *
 * <p>Having a separate launcher class that does not extend {@link Application}
 * allows 1-click execution in modern IDEs (such as IntelliJ IDEA) and standard classpath
 * executions without requiring modular {@code --module-path} JVM options.
 */
public class RushHourGuiLauncher {

    /**
     * Launches the Rush Hour JavaFX graphical application.
     *
     * @param args command-line arguments (passed to JavaFX)
     */
    public static void main(String[] args) {
        Application.launch(RushHourApp.class, args);
    }
}
