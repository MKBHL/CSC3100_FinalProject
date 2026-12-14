package edu.calpoly.csc3100.smarthome.mcp;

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
import java.util.concurrent.Executor;

/**
 * Subscribes to every room's light status and hands each message to a LightStatusListener.
 *
 * <p>The client uses a clean session with automatic reconnect. With a clean session the broker
 * forgets our subscription whenever the connection drops (for example when the laptop sleeps),
 * and Paho's automatic reconnect restores only the connection, not the subscription. So after
 * every reconnect we subscribe again; otherwise get_light_status would keep answering with
 * stale state forever.
 *
 * @author Marcus Hauen-Limkilde
 * @version 1.1
 */
public final class MqttStatusSubscriber implements AutoCloseable {
  private final MqttClient client;
  private final String topicFilter;
  private final LightStatusListener listener;

  public MqttStatusSubscriber(String broker, Topics topics, LightStatusListener listener) throws MqttException {
    this.listener = Objects.requireNonNull(listener);
    // Wildcard "+" matches one level, so this receives livingroom, bedroom and kitchen status.
    this.topicFilter = topics.allLightStatus();
    client = new MqttClient(broker, "smarthome-mcp-status-" + UUID.randomUUID(), new MemoryPersistence());

    // Re-subscribe on a separate thread: subscribe() blocks until the broker acknowledges, and
    // blocking inside a Paho callback can stall the thread that delivers that acknowledgment.
    Executor background = task -> new Thread(task, "mcp-status-resubscribe").start();
    client.setCallback(new ResubscribeOnReconnect(this::subscribeQuietly, background));

    MqttConnectOptions options = new MqttConnectOptions();
    options.setCleanSession(true);
    options.setAutomaticReconnect(true);
    client.connect(options);

    // If the simulator publishes status as RETAINED, we also get the current state right away.
    subscribe();
  }

  private void subscribe() throws MqttException {
    client.subscribe(topicFilter, 1, (topic, message) ->
        listener.accept(topic, new String(message.getPayload(), StandardCharsets.UTF_8)));
  }

  private void subscribeQuietly() {
    try {
      subscribe();
      System.err.println("Re-subscribed to " + topicFilter + " after reconnect.");
    } catch (MqttException e) {
      // stderr only: stdout is reserved for MCP JSON-RPC messages.
      System.err.println("Could not re-subscribe to " + topicFilter + ": " + e.getMessage());
    }
  }

  @Override
  public void close() throws MqttException {
    if (client.isConnected()) {
      client.disconnect();
    }
    client.close();
  }

  /**
   * Paho callback that restores the status subscription after an automatic reconnect.
   * Package-private so tests can check it without a broker.
   */
  static final class ResubscribeOnReconnect implements MqttCallbackExtended {
    private final Runnable resubscribe;
    private final Executor executor;

    ResubscribeOnReconnect(Runnable resubscribe, Executor executor) {
      this.resubscribe = Objects.requireNonNull(resubscribe);
      this.executor = Objects.requireNonNull(executor);
    }

    @Override
    public void connectComplete(boolean reconnect, String serverUri) {
      // The first connect is handled by the constructor; only reconnects need a new subscription.
      if (reconnect) {
        executor.execute(resubscribe);
      }
    }

    @Override
    public void connectionLost(Throwable cause) {
      String detail = cause != null ? cause.getMessage() : "unknown cause";
      System.err.println("MQTT status connection lost (will reconnect): " + detail);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
      // Messages are delivered to the listener passed to subscribe(), not here.
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
      // This client only subscribes; it never publishes.
    }
  }
}
