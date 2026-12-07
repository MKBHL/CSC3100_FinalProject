package edu.calpoly.csc3100.smarthome.dashboard;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Eclipse Paho implementation of {@link CommandPublisher}. Publishes commands at QoS 1 with
 * {@code retained = false} so commands are not re-fired on broker reconnect.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class MqttCommandPublisher implements CommandPublisher {
  private static final int CONNECT_TIMEOUT_SECONDS = 10;

  private final MqttClient client;

  public MqttCommandPublisher(String brokerUrl) throws MqttException {
    this.client = new MqttClient(
        brokerUrl,
        "smarthome-dashboard-pub-" + UUID.randomUUID(),
        new MemoryPersistence());
    MqttConnectOptions options = new MqttConnectOptions();
    options.setCleanSession(true);
    options.setAutomaticReconnect(true);
    options.setConnectionTimeout(CONNECT_TIMEOUT_SECONDS);
    this.client.connect(options);
  }

  @Override
  public void publish(String topic, String payload) {
    MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
    message.setQos(1);
    message.setRetained(false);
    try {
      client.publish(topic, message);
    } catch (MqttException e) {
      throw new IllegalStateException("Failed to publish MQTT command: " + e.getMessage(), e);
    }
  }

  public boolean isConnected() {
    return client.isConnected();
  }

  @Override
  public void close() {
    try {
      if (client.isConnected()) {
        client.disconnect();
      }
    } catch (MqttException e) {
      System.err.println("MQTT publisher disconnect warning: " + e.getMessage());
    }
    try {
      client.close();
    } catch (MqttException e) {
      System.err.println("MQTT publisher close warning: " + e.getMessage());
    }
  }
}
