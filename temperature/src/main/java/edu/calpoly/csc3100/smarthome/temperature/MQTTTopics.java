package edu.calpoly.csc3100.smarthome.temperature;

import java.util.Map;
import java.util.Objects;

/**
 * Resolves the shared MQTT root and builds thermostat topics.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public final class MQTTTopics {
    public static final String DEFAULT_ROOT = "smarthome";
    public static final int QOS = 1;

    private final String root;

    public MQTTTopics(String root) {
        Objects.requireNonNull(root, "root must not be null");
        String cleaned = stripTrailingSlashes(root.trim());
        this.root = cleaned.isEmpty() ? DEFAULT_ROOT : cleaned;
    }

    /** Reads {@code TOPIC_ROOT} from the process environment, falling back to {@link #DEFAULT_ROOT}. */
    public static String rootFromEnv() {
        return rootFromEnv(System.getenv());
    }

    /** Reads {@code TOPIC_ROOT} from the supplied environment map, falling back to {@link #DEFAULT_ROOT}. */
    public static String rootFromEnv(Map<String, String> env) {
        Objects.requireNonNull(env, "env must not be null");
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

    /** Command topic for thermostat setpoints: {@code <root>/thermostat/set}. */
    public String thermostatCommandTopic() {
        return root + "/thermostat/set";
    }

    /** Status topic for thermostat updates: {@code <root>/thermostat/status}. */
    public String thermostatStatusTopic() {
        return root + "/thermostat/status";
    }

    private static String stripTrailingSlashes(String text) {
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '/') {
            end--;
        }
        return text.substring(0, end);
    }
}
