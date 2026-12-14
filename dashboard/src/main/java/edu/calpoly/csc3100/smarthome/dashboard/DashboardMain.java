package edu.calpoly.csc3100.smarthome.dashboard;

import org.eclipse.paho.client.mqttv3.MqttException;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Entry point for the Java Swing Smart Home Dashboard.
 *
 * <p>Reads {@code MQTT_BROKER} (default {@code tcp://broker.hivemq.com:1883}) and
 * {@code TOPIC_ROOT} (default {@code smarthome}) from environment variables, opens the Swing UI on
 * the Event Dispatch Thread, and connects to MQTT asynchronously so network latency never freezes
 * window startup.
 *
 * @author Marcus Hauen-Limkilde (module skeleton); Tobin Discoe
 * @version 1.0
 */
public final class DashboardMain {
  private DashboardMain() { }

  public static void main(String[] args) {
    String broker = DashboardTopics.brokerFromEnv();
    String root = DashboardTopics.rootFromEnv();
    DashboardTopics topics = new DashboardTopics(root);
    AtomicBoolean closed = new AtomicBoolean(false);
    AtomicReference<AutoCloseable> activeResources = new AtomicReference<>();

    Runnable shutdown = () -> {
      closed.set(true);
      closeQuietly(activeResources.getAndSet(null));
    };
    Runtime.getRuntime().addShutdownHook(new Thread(shutdown, "dashboard-mqtt-shutdown"));

    SwingUtilities.invokeLater(() -> {
      installSystemLookAndFeel();
      DashboardFrame frame = new DashboardFrame(broker, topics, shutdown);
      frame.setVisible(true);
      connectInBackground(broker, topics, frame, closed, activeResources);
    });
  }

  private static void connectInBackground(
      String broker,
      DashboardTopics topics,
      DashboardFrame frame,
      AtomicBoolean closed,
      AtomicReference<AutoCloseable> activeResources) {
    Thread connector = new Thread(() -> {
      MqttCommandPublisher publisher = null;
      MqttStatusSubscriber subscriber = null;
      try {
        publisher = new MqttCommandPublisher(broker);
        subscriber = new MqttStatusSubscriber(broker, topics);
        DashboardController controller =
            new DashboardController(topics, publisher, subscriber, frame);
        if (closed.get()) {
          closeQuietly(controller);
          return;
        }
        activeResources.set(controller);
        SwingUtilities.invokeLater(() -> {
          frame.bindController(controller);
          frame.updateConnectionStatus(
              true, "Connected to " + broker + " · topic root: " + topics.root());
          frame.showActivity("Subscribed to " + topics.allLightStatus() + " and "
              + DashboardTopics.THERMOSTAT_STATUS, false);
        });
        controller.start();
      } catch (MqttException | RuntimeException e) {
        closeQuietly(subscriber);
        closeQuietly(publisher);
        String reason = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        SwingUtilities.invokeLater(() -> {
          frame.updateConnectionStatus(
              false, "Disconnected from " + broker + " (" + reason + ")");
          frame.showActivity("Could not connect to MQTT broker: " + reason, true);
        });
      }
    }, "dashboard-mqtt-connect");
    connector.setDaemon(true);
    connector.start();
  }

  private static void installSystemLookAndFeel() {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception ignored) {
      // Fall back to Swing's cross-platform Look and Feel.
    }
  }

  private static void closeQuietly(AutoCloseable resource) {
    if (resource == null) {
      return;
    }
    try {
      resource.close();
    } catch (Exception e) {
      System.err.println("Error closing MQTT resource: " + e.getMessage());
    }
  }
}
