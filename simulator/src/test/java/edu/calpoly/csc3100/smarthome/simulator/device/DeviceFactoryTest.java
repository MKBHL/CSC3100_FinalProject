package edu.calpoly.csc3100.smarthome.simulator.device;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeviceFactoryTest {

    @Test
    void testCreateLight() {
        SmartDevice device = DeviceFactory.createDevice("light", "livingroom");

        assertInstanceOf(Light.class, device);
        assertEquals("livingroom", device.getRoom());
        assertEquals("OFF", device.getState());
    }

    @Test
    void testCreateThermostat() {
        SmartDevice device = DeviceFactory.createDevice("thermostat", "bedroom");

        assertInstanceOf(Thermostat.class, device);
        assertEquals("bedroom", device.getRoom());
        assertEquals("70.0", device.getState());
    }

    @Test
    void testInvalidDeviceType() {
        assertThrows(IllegalArgumentException.class,
                () -> DeviceFactory.createDevice("invalid", "kitchen"));
    }

    @Test
    void testCaseInsensitiveDeviceType() {
        SmartDevice device = DeviceFactory.createDevice("LIGHT", "kitchen");

        assertInstanceOf(Light.class, device);
    }
}