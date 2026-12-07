package edu.calpoly.csc3100.smarthome.dashboard;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LightPayloads} JSON serialization and tolerant parsing.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
class LightPayloadsTest {

  @Test
  void commandJsonFormatsValidOnAndOffPayloads() {
    assertEquals("{\"state\":\"ON\"}", LightPayloads.commandJson(LightState.ON));
    assertEquals("{\"state\":\"OFF\"}", LightPayloads.commandJson(LightState.OFF));
  }

  @Test
  void commandJsonRejectsUnknownOrNullState() {
    assertThrows(IllegalArgumentException.class, () -> LightPayloads.commandJson(LightState.UNKNOWN));
    assertThrows(IllegalArgumentException.class, () -> LightPayloads.commandJson(null));
  }

  @Test
  void parseStatusJsonAcceptsValidStatesAndNormalizesCase() {
    assertEquals(Optional.of(LightState.ON), LightPayloads.parseStatusJson("{\"state\":\"ON\"}"));
    assertEquals(Optional.of(LightState.OFF), LightPayloads.parseStatusJson("{\"state\":\"OFF\"}"));
    assertEquals(Optional.of(LightState.OFF), LightPayloads.parseStatusJson("{\"state\":\" off \"}"));
  }

  @Test
  void parseStatusJsonRejectsMalformedOrInvalidPayloads() {
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson(null));
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson("   "));
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson("not-json"));
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson("{}"));
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson("{\"state\":1}"));
    assertEquals(Optional.empty(), LightPayloads.parseStatusJson("{\"state\":\"DIM\"}"));
  }
}
