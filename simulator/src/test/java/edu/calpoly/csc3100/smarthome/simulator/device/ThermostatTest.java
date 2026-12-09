package edu.calpoly.csc3100.smarthome.simulator.device;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThermostatTest {

    @Test
    void testInitialTemperature() {
        Thermostat thermostat = new Thermostat("bedroom");
        assertEquals(70.0, thermostat.getTemperature());
    }

    @Test
    void testChangeTemperature() {
        Thermostat thermostat = new Thermostat("bedroom");
        thermostat.setTemperature(75.0);

        assertEquals(75.0, thermostat.getTemperature());
        assertEquals("75.0", thermostat.getState());
    }

    @Test
    void testInvalidNaNTemperature() {
        Thermostat thermostat = new Thermostat("bedroom");

        assertThrows(IllegalArgumentException.class,
                () -> thermostat.setTemperature(Double.NaN));

        assertEquals(70.0, thermostat.getTemperature());
    }

    @Test
    void testInvalidInfiniteTemperature() {
        Thermostat thermostat = new Thermostat("bedroom");

        assertThrows(IllegalArgumentException.class,
                () -> thermostat.setTemperature(Double.POSITIVE_INFINITY));

        assertThrows(IllegalArgumentException.class,
                () -> thermostat.setTemperature(Double.NEGATIVE_INFINITY));

        assertEquals(70.0, thermostat.getTemperature());
    }

    @Test
    void testDecimalTemperature() {
        Thermostat thermostat = new Thermostat("bedroom");
        thermostat.setTemperature(72.5);

        assertEquals(72.5, thermostat.getTemperature());
        assertEquals("72.5", thermostat.getState());
    }

    @Test
    void testDeviceInformation() {
        Thermostat thermostat = new Thermostat("bedroom");

        assertEquals("bedroom", thermostat.getRoom());
        assertEquals("thermostat", thermostat.getType());
    }
}