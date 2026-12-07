package edu.calpoly.csc3100.smarthome.dashboard;

/**
 * Subject abstraction (Observer pattern) that registers a {@link StatusMessageObserver} to receive
 * live and retained device status updates.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public interface StatusSubscriber extends AutoCloseable {

  /**
   * Registers an observer and starts receiving device status updates.
   *
   * @param observer listener notified for each incoming status message
   */
  void subscribe(StatusMessageObserver observer);

  @Override
  default void close() {
    // No-op by default for test fakes.
  }
}
