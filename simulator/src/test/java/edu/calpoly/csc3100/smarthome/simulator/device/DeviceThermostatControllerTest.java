package edu.calpoly.csc3100.smarthome.simulator.device;

import edu.calpoly.csc3100.smarthome.temperature.EnergySavingMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceThermostatControllerTest {

    @Test
    void testNormalModeUpdatesDevice() {
        Thermostat thermostat = new Thermostat("home");

        DeviceThermostatController controller = new DeviceThermostatController(thermostat);

        controller.setCurrentTemperature(70.0);

        assertEquals(75.0, controller.applyStrategy(75.0));
        assertEquals(75.0, thermostat.getTemperature());
    }

    @Test
    void testEnergySavingModeUpdatesDevice() {
        Thermostat thermostat = new Thermostat("home");

        DeviceThermostatController controller = new DeviceThermostatController(thermostat);

        controller.setStrategy(new EnergySavingMode());
        controller.setCurrentTemperature(70.0);

        assertEquals(71.0, controller.applyStrategy(75.0));
        assertEquals(71.0, thermostat.getTemperature());
    }
}