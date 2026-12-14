package edu.calpoly.csc3100.smarthome.dashboard;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * MQTT broker defaults and topic contract for the Swing dashboard.
 *
 * <p>Matches the light topic contract shared with {@code mcp-server} and {@code simulator}:
 * commands are published to {@code <root>/<room>/light/set} (QoS 1, non-retained) and status
 * updates arrive on {@code <root>/<room>/light/status} (QoS 1, retained).
 *
 * <p>Thermostat topics share the same configurable root with the {@code temperature} module:
 * commands go to {@link #thermostatSet()} ({@code <root>/thermostat/set}) and status arrives on
 * {@link #thermostatStatus()} ({@code <root>/thermostat/status}, QoS 1, retained).
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class DashboardTopics {
  public static final String DEFAULT_BROKER = "tcp://broker.hivemq.com:1883";
  public static final String DEFAULT_ROOT = "smarthome";
  public static final List<String> ROOMS = List.of("livingroom", "bedroom", "kitchen");

  private final String root;

  public DashboardTopics(String root) {
    Objects.requireNonNull(root, "root must not be null");
    String cleaned = stripTrailingSlashes(root.trim());
    this.root = cleaned.isEmpty() ? DEFAULT_ROOT : cleaned;
  }

  /** Reads {@code MQTT_BROKER} from the process environment, falling back to {@link #DEFAULT_BROKER}. */
  public static String brokerFromEnv() {
    return brokerFromEnv(System.getenv());
  }

  /** Reads {@code MQTT_BROKER} from the supplied environment map, falling back to {@link #DEFAULT_BROKER}. */
  public static String brokerFromEnv(Map<String, String> env) {
    String value = env.get("MQTT_BROKER");
    if (value == null || value.isBlank()) {
      return DEFAULT_BROKER;
    }
    return value.trim();
  }

  /** Reads {@code TOPIC_ROOT} from the process environment, falling back to {@link #DEFAULT_ROOT}. */
  public static String rootFromEnv() {
    return rootFromEnv(System.getenv());
  }

  /** Reads {@code TOPIC_ROOT} from the supplied environment map, falling back to {@link #DEFAULT_ROOT}. */
  public static String rootFromEnv(Map<String, String> env) {
    String value = env.get("TOPIC_ROOT");
    if (value == null || value.isBlank()) {
      return DEFAULT_ROOT;
    }
    String cleaned = stripTrailingSlashes(value.trim());
    return cleaned.isEmpty() ? DEFAULT_ROOT : cleaned;
  }

  public String root() {
    return root;
  }

  /** Command topic for one room's light: {@code <root>/<room>/light/set}. */
  public String lightSet(String room) {
    return root + "/" + room + "/light/set";
  }

  /** Status topic for one room's light: {@code <root>/<room>/light/status}. */
  public String lightStatus(String room) {
    return root + "/" + room + "/light/status";
  }

  /** Wildcard subscription filter for all room light statuses: {@code <root>/+/light/status}. */
  public String allLightStatus() {
    return root + "/+/light/status";
  }

  /** Command topic for the thermostat: {@code <root>/thermostat/set}. */
  public String thermostatSet() {
    return root + "/thermostat/set";
  }

  /** Status topic for the thermostat: {@code <root>/thermostat/status}. */
  public String thermostatStatus() {
    return root + "/thermostat/status";
  }

  /** Returns the known room matching {@code <root>/<room>/light/status}, or empty if unrecognized. */
  public Optional<String> roomFromLightStatusTopic(String topic) {
    if (topic == null) {
      return Optional.empty();
    }
    for (String room : ROOMS) {
      if (topic.equals(lightStatus(room))) {
        return Optional.of(room);
      }
    }
    return Optional.empty();
  }

  private static String stripTrailingSlashes(String text) {
    int end = text.length();
    while (end > 0 && text.charAt(end - 1) == '/') {
      end--;
    }
    return text.substring(0, end);
  }
}
