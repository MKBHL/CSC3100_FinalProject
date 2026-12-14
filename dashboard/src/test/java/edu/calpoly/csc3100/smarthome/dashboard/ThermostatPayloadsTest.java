package edu.calpoly.csc3100.smarthome.dashboard;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ThermostatPayloads} against the {@code temperature} module's JSON contract.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
class ThermostatPayloadsTest {

  @Test
  void commandJsonMatchesTemperatureModuleContract() {
    assertEquals(
        "{\"temperature\":72.0,\"currentTemperature\":68.0,\"mode\":\"ENERGY_SAVING\"}",
        ThermostatPayloads.commandJson(72.0, 68.0, ThermostatMode.ENERGY_SAVING));
  }

  @Test
  void commandJsonRejectsInvalidInput() {
    assertThrows(IllegalArgumentException.class,
        () -> ThermostatPayloads.commandJson(Double.NaN, 68.0, ThermostatMode.NORMAL));
    assertThrows(IllegalArgumentException.class,
        () -> ThermostatPayloads.commandJson(72.0, Double.POSITIVE_INFINITY, ThermostatMode.NORMAL));
    assertThrows(NullPointerException.class,
        () -> ThermostatPayloads.commandJson(72.0, 68.0, null));
  }

  @Test
  void parsesSimulatorStatus() {
    assertEquals(
        Optional.of(new ThermostatStatus(66.0, ThermostatMode.ENERGY_SAVING)),
        ThermostatPayloads.parseStatusJson(
            "{\"temperature\":66.0,\"mode\":\"ENERGY_SAVING\",\"status\":\"SUCCESS\"}"));
    assertEquals(
        Optional.of(new ThermostatStatus(72, ThermostatMode.NORMAL)),
        ThermostatPayloads.parseStatusJson("{\"temperature\":72,\"mode\":\"NORMAL\"}"));
  }

  @Test
  void malformedStatusReturnsEmptyWithoutThrowing() {
    String[] bad = {
        null, "", "  ", "not-json", "[]", "{}",
        "{\"temperature\":\"hot\",\"mode\":\"NORMAL\"}",
        "{\"temperature\":70.0}",
        "{\"temperature\":70.0,\"mode\":\"TURBO\"}",
        "{\"temperature\":70.0,\"mode\":5}",
        "{\"temperature\":70.0,\"mode\":\"NORMAL\",\"status\":\"ERROR\"}"
    };
    for (String payload : bad) {
      assertEquals(Optional.empty(), ThermostatPayloads.parseStatusJson(payload), payload);
    }
  }
}
