package org.example.rushhour.ui.gui;

import javafx.scene.paint.Color;

/**
 * Provides a modern, accessible color palette for vehicles displayed in the JavaFX GUI.
 */
public final class VehicleColorMap {

    private VehicleColorMap() {}

    /**
     * Returns the primary fill color for a given vehicle character ID.
     *
     * @param id vehicle character identifier
     * @return JavaFX {@link Color}
     */
    public static Color getColorForVehicle(char id) {
        char upper = Character.toUpperCase(id);
        return switch (upper) {
            case 'A' -> Color.web("#E53935"); // Coral Crimson (Human Hero Car)
            case 'B' -> Color.web("#1E88E5"); // Electric Azure (Machine Hero Car)
            case 'C' -> Color.web("#43A047"); // Emerald Green
            case 'D' -> Color.web("#FB8C00"); // Warm Amber
            case 'E' -> Color.web("#7CB342"); // Lime Green
            case 'F' -> Color.web("#8D6E63"); // Warm Cocoa Brown
            case '1' -> Color.web("#8E24AA"); // Vivid Violet
            case '2' -> Color.web("#00897B"); // Deep Teal
            case '3' -> Color.web("#3949AB"); // Indigo Slate
            case '4' -> Color.web("#D81B60"); // Rose Magenta
            case '5' -> Color.web("#FDD835"); // Golden Sunflower
            case '6' -> Color.web("#F4511E"); // Rust Orange
            case '7' -> Color.web("#00ACC1"); // Vibrant Cyan
            case '8' -> Color.web("#546E7A"); // Slate Gray
            case '9' -> Color.web("#6D4C41"); // Coffee
            default  -> {
                // Generate a deterministic pleasing color from the character code
                int hash = Math.abs(Character.hashCode(upper));
                double hue = (hash * 47) % 360;
                yield Color.hsb(hue, 0.70, 0.85);
            }
        };
    }

    /**
     * Returns an appropriate contrasting text color (white or near-black) for vehicle labels.
     *
     * @param id vehicle character identifier
     * @return JavaFX {@link Color} for text
     */
    public static Color getTextColorForVehicle(char id) {
        char upper = Character.toUpperCase(id);
        if (upper == '5') { // Yellow vehicle needs dark text
            return Color.web("#212121");
        }
        return Color.WHITE;
    }
}
