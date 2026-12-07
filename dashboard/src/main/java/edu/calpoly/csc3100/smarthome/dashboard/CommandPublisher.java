package edu.calpoly.csc3100.smarthome.dashboard;

/**
 * Abstraction for publishing device control commands so dashboard controllers and Swing views
 * do not depend directly on Eclipse Paho.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
@FunctionalInterface
public interface CommandPublisher extends AutoCloseable {

  /**
   * Publishes a JSON command payload to the given MQTT topic (QoS 1, non-retained).
   *
   * @param topic   target MQTT command topic
   * @param payload UTF-8 JSON payload
   */
  void publish(String topic, String payload);

  @Override
  default void close() {
    // No-op by default for test fakes and lambdas.
  }
}
