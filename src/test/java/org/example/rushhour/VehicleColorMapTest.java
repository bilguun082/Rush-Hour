package org.example.rushhour;

import javafx.scene.paint.Color;
import org.example.rushhour.ui.gui.VehicleColorMap;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the GUI vehicle color mapping logic.
 */
class VehicleColorMapTest {

    @Test
    void heroCarsHaveDistinctColors() {
        Color carA = VehicleColorMap.getColorForVehicle('A');
        Color carB = VehicleColorMap.getColorForVehicle('B');

        assertThat(carA).isNotNull();
        assertThat(carB).isNotNull();
        assertThat(carA).isNotEqualTo(carB);
    }

    @Test
    void textColorsProvideReadability() {
        Color textA = VehicleColorMap.getTextColorForVehicle('A');
        Color text5 = VehicleColorMap.getTextColorForVehicle('5'); // Yellow car

        assertThat(textA).isEqualTo(Color.WHITE);
        assertThat(text5).isNotEqualTo(Color.WHITE);
    }

    @Test
    void defaultVehiclesGenerateConsistentColors() {
        Color c1 = VehicleColorMap.getColorForVehicle('Z');
        Color c2 = VehicleColorMap.getColorForVehicle('Z');

        assertThat(c1).isEqualTo(c2);
    }
}
