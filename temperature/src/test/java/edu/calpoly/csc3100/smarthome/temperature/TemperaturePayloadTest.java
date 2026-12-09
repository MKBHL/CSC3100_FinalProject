package edu.calpoly.csc3100.smarthome.temperature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TemperaturePayloadTest {

    @Test
    void parsesAValidCommand() {
        TemperaturePayload payload = TemperaturePayload.parseCommand(
                "{\"temperature\":72.0,\"currentTemperature\":68.0,\"mode\":\"ENERGY_SAVING\"}");

        assertEquals(72.0, payload.temperature());
        assertEquals(68.0, payload.currentTemperature());
        assertEquals(TemperaturePayload.Mode.ENERGY_SAVING, payload.mode());
    }

    @Test
    void rejectsMalformedOrInvalidCommandFields() {
        assertThrows(IllegalArgumentException.class,
                () -> TemperaturePayload.parseCommand("{"));
        assertThrows(IllegalArgumentException.class,
                () -> TemperaturePayload.parseCommand(
                        "{\"temperature\":72.0,\"currentTemperature\":\"68.0\",\"mode\":\"NORMAL\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> TemperaturePayload.parseCommand(
                        "{\"temperature\":72.0,\"currentTemperature\":68.0,\"mode\":\"UNKNOWN\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> TemperaturePayload.parseCommand(
                        "{\"temperature\":1e1000,\"currentTemperature\":68.0,\"mode\":\"NORMAL\"}"));
    }

    @Test
    void serializesSuccessfulStatus() {
        assertEquals(
                "{\"temperature\":68.0,\"mode\":\"ENERGY_SAVING\",\"status\":\"SUCCESS\"}",
                TemperaturePayload.statusJson(68.0, TemperaturePayload.Mode.ENERGY_SAVING));
    }
}
