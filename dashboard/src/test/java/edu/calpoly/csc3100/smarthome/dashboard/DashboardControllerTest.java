package edu.calpoly.csc3100.smarthome.dashboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Broker-independent unit tests for {@link DashboardController} and {@link RoomLightPanel}.
 * Uses fake {@link CommandPublisher}, {@link StatusSubscriber}, and {@link DashboardView}
 * implementations so all tests run deterministically offline in CI.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
class DashboardControllerTest {

  private record PublishedCommand(String topic, String payload) { }

  private static final class FakeSubscriber implements StatusSubscriber {
    private StatusMessageObserver observer;
    private boolean closed;

    @Override
    public void subscribe(StatusMessageObserver observer) {
      this.observer = observer;
    }

    void deliver(String topic, String payload) {
      assertNotNull(observer, "Controller must subscribe before receiving messages");
      observer.onMessage(topic, payload);
    }

    @Override
    public void close() {
      this.closed = true;
    }
  }

  private static final class RecordingView implements DashboardView {
    private final Map<String, LightState> displayedStates = new HashMap<>();
    private ThermostatStatus thermostat;
    private String lastActivity;
    private boolean lastError;

    @Override
    public void updateThermostat(ThermostatStatus status) {
      this.thermostat = status;
    }

    @Override
    public void updateRoomState(String room, LightState state) {
      displayedStates.put(room, state);
    }

    @Override
    public void updateConnectionStatus(boolean connected, String detail) {
      // Not exercised directly by controller unit tests.
    }

    @Override
    public void showActivity(String message, boolean error) {
      this.lastActivity = message;
      this.lastError = error;
    }
  }

  private List<PublishedCommand> published;
  private AtomicBoolean publisherClosed;
  private FakeSubscriber subscriber;
  private RecordingView view;
  private DashboardController controller;

  @BeforeEach
  void setUp() {
    published = new ArrayList<>();
    publisherClosed = new AtomicBoolean(false);
    CommandPublisher fakePublisher = new CommandPublisher() {
      @Override
      public void publish(String topic, String payload) {
        published.add(new PublishedCommand(topic, payload));
      }

      @Override
      public void close() {
        publisherClosed.set(true);
      }
    };
    subscriber = new FakeSubscriber();
    view = new RecordingView();
    controller = new DashboardController(
        new DashboardTopics("smarthome"),
        fakePublisher,
        subscriber,
        view,
        Runnable::run);
    controller.start();
  }

  @Test
  void allRoomsInitializeToUnknownState() {
    for (String room : DashboardTopics.ROOMS) {
      assertEquals(LightState.UNKNOWN, controller.roomState(room));
    }
  }

  @Test
  void setLightPublishesExpectedTopicAndPayloadForEveryRoom() {
    controller.setLight("livingroom", LightState.ON);
    controller.setLight("bedroom", LightState.OFF);
    controller.setLight(" Kitchen ", LightState.ON);

    assertEquals(
        List.of(
            new PublishedCommand("smarthome/livingroom/light/set", "{\"state\":\"ON\"}"),
            new PublishedCommand("smarthome/bedroom/light/set", "{\"state\":\"OFF\"}"),
            new PublishedCommand("smarthome/kitchen/light/set", "{\"state\":\"ON\"}")),
        published);
    assertFalse(view.lastError);
  }

  @Test
  void toggleLightTransitionsFromUnknownOrOffToOnAndFromOnToOff() {
    // Initial state is UNKNOWN -> toggle sends ON
    controller.toggleLight("livingroom");
    assertEquals(
        List.of(new PublishedCommand("smarthome/livingroom/light/set", "{\"state\":\"ON\"}")),
        published);

    // Simulator confirms livingroom is ON -> next toggle sends OFF
    subscriber.deliver("smarthome/livingroom/light/status", "{\"state\":\"ON\"}");
    controller.toggleLight("livingroom");
    assertEquals(
        new PublishedCommand("smarthome/livingroom/light/set", "{\"state\":\"OFF\"}"),
        published.get(1));

    // Simulator confirms livingroom is OFF -> next toggle sends ON
    subscriber.deliver("smarthome/livingroom/light/status", "{\"state\":\"OFF\"}");
    controller.toggleLight("livingroom");
    assertEquals(
        new PublishedCommand("smarthome/livingroom/light/set", "{\"state\":\"ON\"}"),
        published.get(2));
  }

  @Test
  void invalidRoomOrUnknownCommandIsRejectedWithoutPublishing() {
    assertThrows(IllegalArgumentException.class, () -> controller.setLight("garage", LightState.ON));
    assertThrows(IllegalArgumentException.class, () -> controller.setLight(null, LightState.ON));
    assertThrows(IllegalArgumentException.class, () -> controller.setLight("kitchen", LightState.UNKNOWN));
    assertTrue(published.isEmpty());
  }

  @Test
  void incomingStatusMessagesUpdateModelAndViewAndIgnoreInvalidTraffic() {
    subscriber.deliver("smarthome/kitchen/light/status", "{\"state\":\"ON\"}");
    assertEquals(LightState.ON, controller.roomState("kitchen"));
    assertEquals(LightState.ON, view.displayedStates.get("kitchen"));

    // Malformed payloads and unrelated topics must be ignored
    assertFalse(controller.handleIncomingStatus("smarthome/kitchen/light/status", "bad-json"));
    assertFalse(controller.handleIncomingStatus("smarthome/kitchen/light/status", "{\"state\":\"DIM\"}"));
    assertFalse(controller.handleIncomingStatus("smarthome/kitchen/light/set", "{\"state\":\"OFF\"}"));
    assertFalse(controller.handleIncomingStatus("smarthome/garage/light/status", "{\"state\":\"OFF\"}"));

    // Kitchen state remains ON
    assertEquals(LightState.ON, controller.roomState("kitchen"));
    assertEquals(LightState.ON, view.displayedStates.get("kitchen"));
  }

  @Test
  void publisherFailureReportsErrorActivityInsteadOfCrashing() {
    CommandPublisher failingPublisher = (topic, payload) -> {
      throw new IllegalStateException("broker unreachable");
    };
    DashboardController failingController = new DashboardController(
        new DashboardTopics("smarthome"),
        failingPublisher,
        subscriber,
        view,
        Runnable::run);

    assertDoesNotThrow(() -> failingController.setLight("bedroom", LightState.ON));
    assertTrue(view.lastError);
    assertTrue(view.lastActivity.contains("broker unreachable"));
  }

  @Test
  void defaultControllerMarshalsStatusUpdatesOntoSwingEdt() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicBoolean ranOnEdt = new AtomicBoolean(false);

    DashboardView edtCheckingView = new DashboardView() {
      @Override
      public void updateRoomState(String room, LightState state) {
        ranOnEdt.set(SwingUtilities.isEventDispatchThread());
        latch.countDown();
      }

      @Override
      public void updateThermostat(ThermostatStatus status) { }

      @Override
      public void updateConnectionStatus(boolean connected, String detail) { }

      @Override
      public void showActivity(String message, boolean error) { }
    };

    FakeSubscriber edtSubscriber = new FakeSubscriber();
    DashboardController edtController = new DashboardController(
        new DashboardTopics("smarthome"),
        (topic, payload) -> { },
        edtSubscriber,
        edtCheckingView);
    edtController.start();

    edtSubscriber.deliver("smarthome/bedroom/light/status", "{\"state\":\"ON\"}");
    assertTrue(latch.await(3, TimeUnit.SECONDS), "View update did not arrive on Swing EDT");
    assertTrue(ranOnEdt.get(), "View update must execute on the Swing EDT");
  }

  @Test
  void roomLightPanelSwitchFollowsReportedStateAndFiresToggle() throws Exception {
    List<String> actions = new ArrayList<>();
    SwingUtilities.invokeAndWait(() -> {
      RoomLightPanel panel = new RoomLightPanel(
          "livingroom",
          "Living Room",
          "smarthome",
          () -> actions.add("TOGGLE"));

      assertEquals("UNKNOWN", panel.badgeText());
      assertEquals(LightState.UNKNOWN, panel.lightSwitch().state());
      assertFalse(panel.lightSwitch().isEnabled());

      // Disabled switch ignores clicks.
      panel.lightSwitch().doClick();
      assertTrue(actions.isEmpty());

      panel.setControlsEnabled(true);
      panel.setLightState(LightState.ON);
      assertEquals("ON", panel.badgeText());
      assertEquals(LightState.ON, panel.lightSwitch().state());

      // Clicking requests a toggle but does not move the knob until status confirms it.
      panel.lightSwitch().doClick();
      assertEquals(LightState.ON, panel.lightSwitch().state());

      panel.setLightState(LightState.OFF);
      assertEquals(LightState.OFF, panel.lightSwitch().state());
    });

    assertEquals(List.of("TOGGLE"), actions);
  }

  @Test
  void setThermostatPublishesTemperatureModuleContract() {
    controller.setThermostat(72.0, 68.0, ThermostatMode.ENERGY_SAVING);
    assertEquals(List.of(new PublishedCommand("smarthome/thermostat/set",
        "{\"temperature\":72.0,\"currentTemperature\":68.0,\"mode\":\"ENERGY_SAVING\"}")),
        published);
    assertFalse(view.lastError);
  }

  @Test
  void invalidThermostatCommandIsReportedNotThrownOrPublished() {
    assertDoesNotThrow(() -> controller.setThermostat(Double.NaN, 68.0, ThermostatMode.NORMAL));
    assertDoesNotThrow(() -> controller.setThermostat(72.0, 68.0, null));
    assertTrue(published.isEmpty());
    assertTrue(view.lastError);
  }

  @Test
  void thermostatStatusUpdatesModelAndViewAndIgnoresInvalidTraffic() {
    assertTrue(controller.thermostatStatus().isEmpty());
    subscriber.deliver("smarthome/thermostat/status",
        "{\"temperature\":66.0,\"mode\":\"ENERGY_SAVING\",\"status\":\"SUCCESS\"}");
    ThermostatStatus expected = new ThermostatStatus(66.0, ThermostatMode.ENERGY_SAVING);
    assertEquals(expected, controller.thermostatStatus().orElseThrow());
    assertEquals(expected, view.thermostat);

    assertFalse(controller.handleIncomingStatus("smarthome/thermostat/status", "bad-json"));
    assertFalse(controller.handleIncomingStatus("smarthome/thermostat/status",
        "{\"temperature\":70.0,\"mode\":\"TURBO\"}"));
    assertFalse(controller.handleIncomingStatus("smarthome/thermostat/set",
        "{\"temperature\":70.0,\"mode\":\"NORMAL\"}"));
    assertFalse(controller.handleIncomingStatus("other/thermostat/status",
        "{\"temperature\":70.0,\"mode\":\"NORMAL\",\"status\":\"SUCCESS\"}"));
    assertEquals(expected, view.thermostat);
  }

  @Test
  void thermostatPanelDisplaysStatusAndFiresApply() throws Exception {
    List<String> sent = new ArrayList<>();
    SwingUtilities.invokeAndWait(() -> {
      ThermostatPanel panel = new ThermostatPanel(
          (target, current, mode) -> sent.add(target + "/" + current + "/" + mode));
      assertEquals("Reported: UNKNOWN", panel.reportedText());
      assertFalse(panel.applyButton().isEnabled());

      panel.setControlsEnabled(true);
      panel.setStatus(new ThermostatStatus(66.0, ThermostatMode.ENERGY_SAVING));
      assertTrue(panel.reportedText().contains("66.0"));
      assertTrue(panel.reportedText().contains("ENERGY_SAVING"));

      panel.targetSpinner().setValue(75.0);
      panel.modeCombo().setSelectedItem(ThermostatMode.NORMAL);
      panel.applyButton().doClick();
    });
    assertEquals(List.of("75.0/68.0/NORMAL"), sent);
  }

  @Test
  void closeReleasesBothSubscriberAndPublisher() {
    controller.close();
    assertTrue(subscriber.closed);
    assertTrue(publisherClosed.get());
  }
}
