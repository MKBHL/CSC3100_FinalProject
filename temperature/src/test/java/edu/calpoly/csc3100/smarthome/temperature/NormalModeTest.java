package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class NormalModeTest {

    @Test
    void retainsDefaultAndUpdatedTargetTemperature() {
        NormalMode mode = new NormalMode();

        assertEquals(70.0, mode.getTargetTemperature());

        mode.setTargetTemperature(68.5);
        assertEquals(68.5, mode.getTargetTemperature());
    }

    @Test
    void reportsLatestCurrentTemperatureAndRequiresAnInitialReading() {
        NormalMode mode = new NormalMode();

        assertThrows(IllegalStateException.class, mode::getCurrentTemperature);

        mode.setCurrentTemperature(69.0);
        assertEquals(69.0, mode.getCurrentTemperature());
    }

    @Test
    void rejectsNonFiniteTemperatureValues() {
        NormalMode mode = new NormalMode();

        assertThrows(IllegalArgumentException.class,
                () -> mode.setTargetTemperature(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> mode.setCurrentTemperature(Double.POSITIVE_INFINITY));
    }
}
