package edu.calpoly.csc3100.smarthome.dashboard;

import java.util.Locale;
import java.util.Optional;

/**
 * Possible states of a room light in the dashboard. Starts as {@link #UNKNOWN} until a retained
 * or live status message arrives from the simulator.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public enum LightState {
  UNKNOWN,
  ON,
  OFF;

  /** Parses {@code "ON"} or {@code "OFF"} (case-insensitive, trimmed); returns empty otherwise. */
  public static Optional<LightState> fromWireValue(String raw) {
    if (raw == null) {
      return Optional.empty();
    }
    String normalized = raw.trim().toUpperCase(Locale.ROOT);
    if ("ON".equals(normalized)) {
      return Optional.of(ON);
    }
    if ("OFF".equals(normalized)) {
      return Optional.of(OFF);
    }
    return Optional.empty();
  }
}
