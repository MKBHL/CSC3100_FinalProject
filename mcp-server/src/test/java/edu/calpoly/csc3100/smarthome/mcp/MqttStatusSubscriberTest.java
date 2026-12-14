package edu.calpoly.csc3100.smarthome.mcp;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that the status subscription is restored after an automatic reconnect.
 * Uses a direct executor so the callback runs synchronously and no broker is needed.
 *
 * @author Marcus Hauen-Limkilde
 * @version 1.0
 */
class MqttStatusSubscriberTest {

  @Test
  void resubscribesAfterReconnect() {
    AtomicInteger subscriptions = new AtomicInteger();
    MqttStatusSubscriber.ResubscribeOnReconnect callback =
        new MqttStatusSubscriber.ResubscribeOnReconnect(subscriptions::incrementAndGet, Runnable::run);

    callback.connectComplete(true, "tcp://broker.example:1883");

    assertEquals(1, subscriptions.get());
  }

  @Test
  void doesNotResubscribeOnFirstConnect() {
    AtomicInteger subscriptions = new AtomicInteger();
    MqttStatusSubscriber.ResubscribeOnReconnect callback =
        new MqttStatusSubscriber.ResubscribeOnReconnect(subscriptions::incrementAndGet, Runnable::run);

    callback.connectComplete(false, "tcp://broker.example:1883");

    assertEquals(0, subscriptions.get());
  }

  @Test
  void resubscribesAgainOnEveryReconnect() {
    AtomicInteger subscriptions = new AtomicInteger();
    MqttStatusSubscriber.ResubscribeOnReconnect callback =
        new MqttStatusSubscriber.ResubscribeOnReconnect(subscriptions::incrementAndGet, Runnable::run);

    callback.connectComplete(true, "tcp://broker.example:1883");
    callback.connectComplete(true, "tcp://broker.example:1883");

    assertEquals(2, subscriptions.get());
  }

  @Test
  void connectionLostWithNullCauseDoesNotThrow() {
    MqttStatusSubscriber.ResubscribeOnReconnect callback =
        new MqttStatusSubscriber.ResubscribeOnReconnect(() -> { }, Runnable::run);

    assertDoesNotThrow(() -> callback.connectionLost(null));
  }
}
