package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EnergySavingModeTest {

    @Test
    void adjustsTargetAwayFromSetpointBasedOnCurrentTemperature() {
        EnergySavingMode mode = new EnergySavingMode();

        assertThrows(IllegalStateException.class, mode::getTargetTemperature);

        mode.setCurrentTemperature(68.0);
        assertEquals(66.0, mode.getTargetTemperature());

        mode.setCurrentTemperature(72.0);
        assertEquals(74.0, mode.getTargetTemperature());

        mode.setCurrentTemperature(70.0);
        assertEquals(70.0, mode.getTargetTemperature());
    }

    @Test
    void appliesOffsetToUpdatedSetpoint() {
        EnergySavingMode mode = new EnergySavingMode();
        mode.setTargetTemperature(75.0);
        mode.setCurrentTemperature(73.0);

        assertEquals(71.0, mode.getTargetTemperature());
    }

    @Test
    void rejectsNonFiniteTemperatureValues() {
        EnergySavingMode mode = new EnergySavingMode();

        assertThrows(IllegalArgumentException.class,
                () -> mode.setTargetTemperature(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> mode.setCurrentTemperature(Double.NEGATIVE_INFINITY));
    }
}
