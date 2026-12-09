package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ThermostatControllerTest {

    @Test
    void appliesTheSelectedStrategyToARequestedTemperature() {
        ThermostatController controller = new ThermostatController(new NormalMode());

        assertEquals(68.5, controller.applyStrategy(68.5));
    }

    @Test
    void appliesCurrentReadingAndNewStrategyWhenSelectionChanges() {
        ThermostatController controller = new ThermostatController(new NormalMode());
        controller.setCurrentTemperature(68.0);
        controller.setStrategy(new EnergySavingMode());

        assertEquals(66.0, controller.applyStrategy(70.0));
    }

    @Test
    void energySavingStrategyRequiresCurrentReadingBeforeApplication() {
        ThermostatController controller = new ThermostatController(new EnergySavingMode());

        assertThrows(IllegalStateException.class, () -> controller.applyStrategy(70.0));

        controller.setCurrentTemperature(68.0);
        assertEquals(66.0, controller.applyStrategy(70.0));
    }

    @Test
    void rejectsNullStrategies() {
        ThermostatController controller = new ThermostatController(new NormalMode());

        assertThrows(NullPointerException.class, () -> controller.setStrategy(null));
        assertThrows(NullPointerException.class, () -> new ThermostatController(null));
    }
}
