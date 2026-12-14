package edu.calpoly.csc3100.smarthome.dashboard;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Serializes thermostat commands and parses thermostat status payloads, matching the
 * {@code temperature} module's contract.
 *
 * <p>Command: {@code {"temperature":72.0,"currentTemperature":68.0,"mode":"ENERGY_SAVING"}}.
 * Status: {@code {"temperature":66.0,"mode":"ENERGY_SAVING","status":"SUCCESS"}}.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class ThermostatPayloads {
  private static final JsonMapper JSON = JsonMapper.builder().build();

  private ThermostatPayloads() { }

  /** Builds the thermostat command JSON. Rejects non-finite temperatures and a null mode. */
  public static String commandJson(double target, double current, ThermostatMode mode) {
    requireFinite(target, "target");
    requireFinite(current, "current");
    Objects.requireNonNull(mode, "mode must not be null");
    ObjectNode node = JSON.createObjectNode();
    node.put("temperature", target);
    node.put("currentTemperature", current);
    node.put("mode", mode.name());
    try {
      return JSON.writeValueAsString(node);
    } catch (JacksonException e) {
      throw new IllegalStateException("Could not serialize thermostat command", e);
    }
  }

  /**
   * Extracts the reported temperature and mode. Never throws: malformed JSON, missing or
   * non-numeric temperature, unknown mode, or a status other than {@code SUCCESS} return empty.
   */
  public static Optional<ThermostatStatus> parseStatusJson(String payload) {
    if (payload == null || payload.isBlank()) {
      return Optional.empty();
    }
    try {
      return fromJson(JSON.readTree(payload));
    } catch (JacksonException e) {
      return Optional.empty();
    }
  }

  private static Optional<ThermostatStatus> fromJson(JsonNode root) {
    if (root == null || !root.isObject() || !isSuccess(root.get("status"))) {
      return Optional.empty();
    }
    OptionalDouble temperature = readTemperature(root.get("temperature"));
    Optional<ThermostatMode> mode = readMode(root.get("mode"));
    if (temperature.isEmpty() || mode.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(new ThermostatStatus(temperature.getAsDouble(), mode.get()));
  }

  /** A missing {@code status} field is accepted; a present one must be {@code SUCCESS}. */
  private static boolean isSuccess(JsonNode status) {
    return status == null || "SUCCESS".equals(status.asText());
  }

  private static OptionalDouble readTemperature(JsonNode node) {
    if (node == null || !node.isNumber() || !Double.isFinite(node.asDouble())) {
      return OptionalDouble.empty();
    }
    return OptionalDouble.of(node.asDouble());
  }

  private static Optional<ThermostatMode> readMode(JsonNode node) {
    if (node == null || !node.isTextual()) {
      return Optional.empty();
    }
    try {
      return Optional.of(ThermostatMode.valueOf(node.asText()));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }

  private static void requireFinite(double value, String name) {
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException(name + " temperature must be finite, got: " + value);
    }
  }
}
