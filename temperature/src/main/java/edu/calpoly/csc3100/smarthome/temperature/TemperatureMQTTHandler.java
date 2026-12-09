package edu.calpoly.csc3100.smarthome.temperature;

import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Receives thermostat commands and publishes the resulting thermostat status.
 *
 * @author Anthony Soto
 */
public final class TemperatureMQTTHandler implements AutoCloseable {
    private final IMqttClient client;
    private final ThermostatController controller;
    private boolean subscribed;

    /**
     * Creates a handler using the simulator's connected MQTT client.
     *
     * @param client the connected MQTT client
     * @param controller the thermostat controller
     * @throws NullPointerException if either argument is {@code null}
     */
    public TemperatureMQTTHandler(IMqttClient client, ThermostatController controller) {
        this.client = Objects.requireNonNull(client, "client must not be null");
        this.controller = Objects.requireNonNull(controller, "controller must not be null");
    }

    /**
     * Subscribes to thermostat commands. The client connection remains owned by the caller.
     *
     * @throws IllegalStateException if the MQTT client is not connected or subscription fails
     */
    public void start() {
        if (subscribed) {
            return;
        }
        if (!client.isConnected()) {
            throw new IllegalStateException("MQTT client must be connected before subscribing.");
        }
        try {
            client.subscribe(MQTTTopics.THERMOSTAT_COMMAND, MQTTTopics.QOS, this::handleCommand);
            subscribed = true;
        } catch (MqttException e) {
            throw new IllegalStateException("Failed to subscribe to thermostat commands.", e);
        }
    }

    @Override
    public void close() {
        if (!subscribed) {
            return;
        }
        try {
            if (client.isConnected()) {
                client.unsubscribe(MQTTTopics.THERMOSTAT_COMMAND);
            }
            subscribed = false;
        } catch (MqttException e) {
            throw new IllegalStateException("Failed to unsubscribe from thermostat commands.", e);
        }
    }

    private void handleCommand(String topic, MqttMessage message) throws Exception {
        if (!MQTTTopics.THERMOSTAT_COMMAND.equals(topic)) {
            System.err.println("Rejected thermostat command on unexpected topic: " + topic);
            return;
        }

        TemperaturePayload command;
        try {
            String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
            command = TemperaturePayload.parseCommand(payload);
        } catch (IllegalArgumentException e) {
            System.err.println("Rejected thermostat command: " + e.getMessage());
            return;
        }

        controller.setStrategy(switch (command.mode()) {
            case NORMAL -> new NormalMode();
            case ENERGY_SAVING -> new EnergySavingMode();
        });
        controller.setCurrentTemperature(command.currentTemperature());
        double resultingTemperature = controller.applyStrategy(command.temperature());

        MqttMessage statusMessage = new MqttMessage(
                TemperaturePayload.statusJson(resultingTemperature, command.mode())
                        .getBytes(StandardCharsets.UTF_8));
        statusMessage.setQos(MQTTTopics.QOS);
        statusMessage.setRetained(true);
        try {
            client.publish(MQTTTopics.THERMOSTAT_STATUS, statusMessage);
        } catch (MqttException e) {
            throw new IllegalStateException("Failed to publish thermostat status.", e);
        }
    }
}
