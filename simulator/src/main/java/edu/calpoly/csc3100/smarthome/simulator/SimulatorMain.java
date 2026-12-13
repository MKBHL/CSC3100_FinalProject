package edu.calpoly.csc3100.smarthome.simulator;

import edu.calpoly.csc3100.smarthome.simulator.device.DeviceFactory;
import edu.calpoly.csc3100.smarthome.simulator.device.Light;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import edu.calpoly.csc3100.smarthome.temperature.ThermostatController;
import edu.calpoly.csc3100.smarthome.temperature.TemperatureMQTTHandler;

import edu.calpoly.csc3100.smarthome.simulator.device.Thermostat;
import edu.calpoly.csc3100.smarthome.simulator.device.DeviceThermostatController;

/**
 * Runs the smart home device simulator and handles MQTT communication.
 *
 * @author Marcus Hauen-Limkilde (module skeleton)
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public final class SimulatorMain {

  private static final String DEFAULT_BROKER = "tcp://broker.hivemq.com:1883";

  private static final String DEFAULT_ROOT = "smarthome";

  private static final List<String> ROOMS = List.of("livingroom", "bedroom", "kitchen");

  private static final ObjectMapper JSON = new ObjectMapper();

  private static final int QOS = 1;

  private SimulatorMain() {
  }

  /**
   * Starts the simulator and connects it to the MQTT broker.
   *
   * @param args command-line arguments
   * @throws Exception if the simulator cannot start
   */
  public static void main(String[] args) throws Exception {

    String broker = System.getenv("MQTT_BROKER");

    if (broker == null || broker.isBlank()) {
      broker = DEFAULT_BROKER;
    }

    String root = System.getenv("TOPIC_ROOT");

    if (root == null || root.isBlank()) {
      root = DEFAULT_ROOT;
    }

    root = root.trim().replaceAll("/+$", "");

    if (root.isEmpty()) {
      root = DEFAULT_ROOT;
    }

    MqttClient client = new MqttClient(
        broker.trim(),
        MqttClient.generateClientId(),
        new MemoryPersistence());

    MqttConnectOptions options = new MqttConnectOptions();
    options.setCleanSession(true);

    client.connect(options);

    System.out.println("Connected to MQTT broker: " + broker);
    System.out.println("Topic root: " + root);

    for (String room : ROOMS) {

      Light light = (Light) DeviceFactory.createDevice(
          "light", room);

      String commandTopic = root + "/" + room + "/light/set";
      String statusTopic = root + "/" + room + "/light/status";

      publishLightStatus(client, statusTopic, light);

      client.subscribe(commandTopic, QOS, (topic, message) -> {

        String payload = new String(
            message.getPayload(),
            StandardCharsets.UTF_8);

        try {
          JsonNode json = JSON.readTree(payload);
          JsonNode state = json == null ? null : json.get("state");

          if (state == null || !state.isTextual()) {
            throw new IllegalArgumentException(
                "Missing or invalid light state");
          }

          light.setState(state.asText());

        } catch (Exception e) {
          System.err.println(
              "Rejected light command: " + payload);
          return;
        }

        publishLightStatus(client, statusTopic, light);
      });

      System.out.println("Subscribed to: " + commandTopic);
    }

    Thermostat thermostat = (Thermostat) DeviceFactory.createDevice("thermostat", "home");

    ThermostatController thermostatController = new DeviceThermostatController(thermostat);

    TemperatureMQTTHandler temperatureHandler = new TemperatureMQTTHandler(client, thermostatController);

    temperatureHandler.start();

    System.out.println("Thermostat MQTT handler started.");

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        temperatureHandler.close();

        if (client.isConnected()) {
          client.disconnect();
        }
        client.close();
      } catch (MqttException e) {
        System.err.println(e.getMessage());
      }
    }));

    System.out.println("Smart home simulator is running.");

    new CountDownLatch(1).await();
  }

  /**
   * Publishes the current light state as a retained MQTT message.
   *
   * @param client connected MQTT client
   * @param topic  status topic
   * @param light  simulated light
   * @throws MqttException if publishing fails
   */
  private static void publishLightStatus(
      MqttClient client, String topic, Light light)
      throws MqttException {

    String payload = "{\"state\":\"" + light.getState() + "\"}";

    MqttMessage message = new MqttMessage(
        payload.getBytes(StandardCharsets.UTF_8));

    message.setQos(QOS);
    message.setRetained(true);

    client.publish(topic, message);

    System.out.println("Published: " + topic + " " + payload);
  }
}