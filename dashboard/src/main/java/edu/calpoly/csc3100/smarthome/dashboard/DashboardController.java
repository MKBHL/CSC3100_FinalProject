package edu.calpoly.csc3100.smarthome.dashboard;

import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * Coordinates user actions from the Swing UI with MQTT command publishing and routes incoming
 * MQTT status updates back onto the Swing Event Dispatch Thread (EDT).
 *
 * <p>Note (Issue #36 / #17): thermostat command/status routing is deferred until the
 * {@code temperature} module defines its MQTT topics and JSON schema.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class DashboardController implements AutoCloseable {
  private final DashboardTopics topics;
  private final CommandPublisher publisher;
  private final StatusSubscriber subscriber;
  private final DashboardView view;
  private final Executor uiExecutor;
  private final Map<String, LightState> roomStates = new ConcurrentHashMap<>();

  public DashboardController(
      DashboardTopics topics,
      CommandPublisher publisher,
      StatusSubscriber subscriber,
      DashboardView view) {
    this(topics, publisher, subscriber, view, SwingUtilities::invokeLater);
  }

  public DashboardController(
      DashboardTopics topics,
      CommandPublisher publisher,
      StatusSubscriber subscriber,
      DashboardView view,
      Executor uiExecutor) {
    this.topics = Objects.requireNonNull(topics, "topics must not be null");
    this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
    this.subscriber = Objects.requireNonNull(subscriber, "subscriber must not be null");
    this.view = Objects.requireNonNull(view, "view must not be null");
    this.uiExecutor = Objects.requireNonNull(uiExecutor, "uiExecutor must not be null");
    for (String room : DashboardTopics.ROOMS) {
      roomStates.put(room, LightState.UNKNOWN);
    }
  }

  /** Subscribes to status updates so retained and live light states flow to the UI. */
  public void start() {
    subscriber.subscribe(this::handleIncomingStatus);
  }

  /** Returns the latest reported state for {@code room}, or {@link LightState#UNKNOWN} initially. */
  public LightState roomState(String room) {
    String normalized = normalizeRoom(room);
    return roomStates.getOrDefault(normalized, LightState.UNKNOWN);
  }

  /** Publishes an explicit {@link LightState#ON} or {@link LightState#OFF} command for a room. */
  public void setLight(String room, LightState targetState) {
    String normalized = normalizeRoom(room);
    String payload = LightPayloads.commandJson(targetState);
    String topic = topics.lightSet(normalized);
    try {
      publisher.publish(topic, payload);
      uiExecutor.execute(() ->
          view.showActivity("Sent " + targetState + " command to " + topic, false));
    } catch (RuntimeException e) {
      uiExecutor.execute(() ->
          view.showActivity("Publish failed (" + normalized + "): " + e.getMessage(), true));
    }
  }

  /**
   * Toggles a room's light based on its last reported state: sends {@code OFF} if currently
   * reported {@code ON}, otherwise sends {@code ON}.
   */
  public void toggleLight(String room) {
    LightState current = roomState(room);
    LightState next = current == LightState.ON ? LightState.OFF : LightState.ON;
    setLight(room, next);
  }

  /**
   * Processes one incoming MQTT message. Safely ignores unknown topics or malformed JSON and
   * marshals valid UI updates onto {@code uiExecutor} (the Swing EDT in production).
   *
   * @return {@code true} if the message was a valid room light status update
   */
  public boolean handleIncomingStatus(String topic, String payload) {
    Optional<String> roomOpt = topics.roomFromLightStatusTopic(topic);
    if (roomOpt.isEmpty()) {
      return false;
    }
    Optional<LightState> stateOpt = LightPayloads.parseStatusJson(payload);
    if (stateOpt.isEmpty()) {
      return false;
    }
    String room = roomOpt.get();
    LightState state = stateOpt.get();
    roomStates.put(room, state);
    uiExecutor.execute(() -> {
      view.updateRoomState(room, state);
      view.showActivity("Status update: " + room + " is " + state, false);
    });
    return true;
  }

  private static String normalizeRoom(String room) {
    if (room == null) {
      throw new IllegalArgumentException("Room must not be null");
    }
    String normalized = room.trim().toLowerCase(Locale.ROOT);
    if (!DashboardTopics.ROOMS.contains(normalized)) {
      throw new IllegalArgumentException(
          "Unknown room '" + room + "'; expected one of " + DashboardTopics.ROOMS);
    }
    return normalized;
  }

  @Override
  public void close() {
    subscriber.close();
    publisher.close();
  }
}
