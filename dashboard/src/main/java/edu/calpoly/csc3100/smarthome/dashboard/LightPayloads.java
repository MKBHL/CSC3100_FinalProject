package edu.calpoly.csc3100.smarthome.dashboard;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.Optional;

/**
 * Serializes light control commands and parses incoming light status JSON payloads.
 *
 * <p>Expected JSON shape: {@code {"state":"ON"}} or {@code {"state":"OFF"}}.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class LightPayloads {
  private static final JsonMapper JSON = JsonMapper.builder().build();

  private LightPayloads() { }

  /** Builds {@code {"state":"ON"}} or {@code {"state":"OFF"}} for a command topic. */
  public static String commandJson(LightState targetState) {
    if (targetState != LightState.ON && targetState != LightState.OFF) {
      throw new IllegalArgumentException("Command state must be ON or OFF, got: " + targetState);
    }
    return "{\"state\":\"" + targetState.name() + "\"}";
  }

  /**
   * Extracts a valid {@link LightState#ON} or {@link LightState#OFF} from a JSON payload.
   * Never throws: malformed JSON, missing fields, or invalid states return {@link Optional#empty()}.
   */
  public static Optional<LightState> parseStatusJson(String payload) {
    if (payload == null || payload.isBlank()) {
      return Optional.empty();
    }
    try {
      JsonNode root = JSON.readTree(payload);
      JsonNode stateNode = root != null ? root.get("state") : null;
      if (stateNode == null || !stateNode.isTextual()) {
        return Optional.empty();
      }
      return LightState.fromWireValue(stateNode.asText());
    } catch (JacksonException e) {
      return Optional.empty();
    }
  }
}
