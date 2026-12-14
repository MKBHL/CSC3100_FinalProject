package edu.calpoly.csc3100.smarthome.dashboard;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * Eclipse Paho implementation of {@link StatusSubscriber}. Subscribes to all room light statuses
 * and the thermostat status at QoS 1 so retained
 * {@code /status} messages populate the dashboard immediately upon subscription and after
 * automatic reconnects.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class MqttStatusSubscriber implements StatusSubscriber {
  private static final int CONNECT_TIMEOUT_SECONDS = 10;

  private final MqttClient client;
  private final DashboardTopics topics;
  private volatile StatusMessageObserver observer;

  public MqttStatusSubscriber(String brokerUrl, DashboardTopics topics) throws MqttException {
    this.topics = Objects.requireNonNull(topics, "topics must not be null");
    this.client = new MqttClient(
        brokerUrl,
        "smarthome-dashboard-sub-" + UUID.randomUUID(),
        new MemoryPersistence());

    this.client.setCallback(new MqttCallbackExtended() {
      @Override
      public void connectComplete(boolean reconnect, String serverURI) {
        if (reconnect && observer != null) {
          subscribeFilter();
        }
      }

      @Override
      public void connectionLost(Throwable cause) {
        String detail = cause != null ? cause.getMessage() : "unknown cause";
        System.err.println("MQTT status subscriber connection lost: " + detail);
      }

      @Override
      public void messageArrived(String topic, MqttMessage message) {
        StatusMessageObserver active = observer;
        if (active != null) {
          dispatchSafely(active, topic, message);
        }
      }

      @Override
      public void deliveryComplete(IMqttDeliveryToken token) {
        // Subscriber does not publish messages.
      }
    });

    MqttConnectOptions options = new MqttConnectOptions();
    options.setCleanSession(true);
    options.setAutomaticReconnect(true);
    options.setConnectionTimeout(CONNECT_TIMEOUT_SECONDS);
    this.client.connect(options);
  }

  @Override
  public void subscribe(StatusMessageObserver observer) {
    this.observer = Objects.requireNonNull(observer, "observer must not be null");
    subscribeFilter();
  }

  private void subscribeFilter() {
    try {
      client.subscribe(
          new String[] {topics.allLightStatus(), DashboardTopics.THERMOSTAT_STATUS},
          new int[] {1, 1});
    } catch (MqttException e) {
      throw new IllegalStateException("Failed to subscribe to MQTT status topics: " + e.getMessage(), e);
    }
  }

  private static void dispatchSafely(StatusMessageObserver target, String topic, MqttMessage message) {
    String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
    try {
      target.onMessage(topic, payload);
    } catch (RuntimeException e) {
      System.err.println("Ignored error in status observer: " + e.getMessage());
    }
  }

  @Override
  public void close() {
    try {
      if (client.isConnected()) {
        client.disconnect();
      }
    } catch (MqttException e) {
      System.err.println("MQTT subscriber disconnect warning: " + e.getMessage());
    }
    try {
      client.close();
    } catch (MqttException e) {
      System.err.println("MQTT subscriber close warning: " + e.getMessage());
    }
  }
}
