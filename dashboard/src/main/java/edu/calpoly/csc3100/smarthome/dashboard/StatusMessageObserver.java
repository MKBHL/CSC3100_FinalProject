package edu.calpoly.csc3100.smarthome.dashboard;

/**
 * Observer callback notified whenever a subscribed device status message arrives.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
@FunctionalInterface
public interface StatusMessageObserver {

  /**
   * Handles one incoming status message.
   *
   * @param topic   MQTT topic on which the message arrived
   * @param payload UTF-8 payload string
   */
  void onMessage(String topic, String payload);
}
