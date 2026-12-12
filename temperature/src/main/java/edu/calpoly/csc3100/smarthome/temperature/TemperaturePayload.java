package edu.calpoly.csc3100.smarthome.temperature;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.Objects;

/**
 * Represents and validates thermostat commands and serializes status payloads.
 *
 * <p>Command temperatures are expressed in degrees Fahrenheit.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public record TemperaturePayload(double temperature, double currentTemperature, Mode mode) {
    private static final JsonMapper JSON = JsonMapper.builder().build();

    /**
     * Supported thermostat control modes in command payloads.
     *
     * @version 1.0
     */
    public enum Mode {
        NORMAL,
        ENERGY_SAVING
    }

    public TemperaturePayload {
        validateTemperature(temperature, "temperature");
        validateTemperature(currentTemperature, "currentTemperature");
        Objects.requireNonNull(mode, "mode must not be null");
    }

    /**
     * Parses a thermostat command with {@code temperature}, {@code currentTemperature}, and
     * {@code mode} fields.
     *
     * @param payload the UTF-8-decoded JSON command
     * @return the validated command
     * @throws IllegalArgumentException if the payload is malformed or contains invalid fields
     */
    public static TemperaturePayload parseCommand(String payload) {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("Command payload must not be blank.");
        }

        JsonNode root;
        try {
            root = JSON.readTree(payload);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Command payload must be valid JSON.", e);
        }
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException("Command payload must be a JSON object.");
        }

        double temperature = readTemperature(root, "temperature");
        double currentTemperature = readTemperature(root, "currentTemperature");
        JsonNode modeNode = root.get("mode");
        if (modeNode == null || !modeNode.isTextual()) {
            throw new IllegalArgumentException("Command mode must be a string.");
        }

        Mode mode;
        try {
            mode = Mode.valueOf(modeNode.asText());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Command mode must be NORMAL or ENERGY_SAVING.", e);
        }
        return new TemperaturePayload(temperature, currentTemperature, mode);
    }

    /**
     * Serializes a successful thermostat status payload.
     *
     * @param temperature the resulting temperature in degrees Fahrenheit
     * @param mode the selected thermostat mode
     * @return the status JSON
     * @throws IllegalArgumentException if the temperature is not finite
     */
    public static String statusJson(double temperature, Mode mode) {
        validateTemperature(temperature, "temperature");
        Objects.requireNonNull(mode, "mode must not be null");

        ObjectNode status = JSON.createObjectNode();
        status.put("temperature", temperature);
        status.put("mode", mode.name());
        status.put("status", "SUCCESS");
        try {
            return JSON.writeValueAsString(status);
        } catch (JacksonException e) {
            throw new IllegalStateException("Could not serialize thermostat status.", e);
        }
    }

    private static double readTemperature(JsonNode root, String fieldName) {
        JsonNode value = root.get(fieldName);
        if (value == null || !value.isNumber()) {
            throw new IllegalArgumentException("Command field '" + fieldName + "' must be numeric.");
        }
        double temperature = value.asDouble();
        validateTemperature(temperature, fieldName);
        return temperature;
    }

    private static void validateTemperature(double temperature, String fieldName) {
        if (!Double.isFinite(temperature)) {
            throw new IllegalArgumentException(
                    "Command field '" + fieldName + "' must be a finite Fahrenheit value.");
        }
    }
}
