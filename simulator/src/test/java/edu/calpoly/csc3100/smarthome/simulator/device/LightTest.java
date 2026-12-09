package edu.calpoly.csc3100.smarthome.simulator.device;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LightTest {

    @Test
    void testInitialState() {
        Light light = new Light("livingroom");
        assertEquals("OFF", light.getState());
    }

    @Test
    void testTurnOn() {
        Light light = new Light("livingroom");
        light.setState("ON");
        assertEquals("ON", light.getState());
    }

    @Test
    void testTurnOff() {
        Light light = new Light("livingroom");
        light.setState("ON");
        light.setState("OFF");
        assertEquals("OFF", light.getState());
    }

    @Test
    void testInvalidState() {
        Light light = new Light("livingroom");

        assertThrows(IllegalArgumentException.class,
                () -> light.setState("INVALID"));

        assertEquals("OFF", light.getState());
    }

    @Test
    void testDeviceInformation() {
        Light light = new Light("livingroom");

        assertEquals("livingroom", light.getRoom());
        assertEquals("light", light.getType());
    }
}