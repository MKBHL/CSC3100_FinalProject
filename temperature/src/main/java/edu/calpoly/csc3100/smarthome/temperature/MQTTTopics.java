package edu.calpoly.csc3100.smarthome.temperature;

/**
 * Defines MQTT topics used by the temperature module.
 *
 * @author Anthony Soto
 */
public final class MQTTTopics {
    public static final String THERMOSTAT_COMMAND = "smarthome/thermostat/set";
    public static final String THERMOSTAT_STATUS = "smarthome/thermostat/status";
    public static final int QOS = 1;

    private MQTTTopics() {
    }
}
