package edu.calpoly.csc3100.smarthome.dashboard;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Main resizable Java Swing window for the Smart Home Dashboard. Displays live light controls and
 * reported states for {@code livingroom}, {@code bedroom}, and {@code kitchen}, plus a reserved
 * thermostat section awaiting the {@code temperature} module's MQTT schema.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class DashboardFrame extends JFrame implements DashboardView {
  private static final Map<String, String> ROOM_TITLES = Map.of(
      "livingroom", "Living Room",
      "bedroom", "Bedroom",
      "kitchen", "Kitchen");

  private final Map<String, RoomLightPanel> roomPanels = new LinkedHashMap<>();
  private final JLabel connectionLabel;
  private final JLabel activityLabel;
  private volatile Consumer<String> toggleHandler = room -> { };
  private volatile BiConsumer<String, LightState> setHandler = (room, state) -> { };

  public DashboardFrame(String brokerUrl, DashboardTopics topics, Runnable onWindowClose) {
    super("Mini Smart Home Dashboard");
    Objects.requireNonNull(topics, "topics must not be null");
    Objects.requireNonNull(onWindowClose, "onWindowClose must not be null");

    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setMinimumSize(new Dimension(720, 440));
    setPreferredSize(new Dimension(860, 500));
    setResizable(true);

    JPanel rootPanel = new JPanel(new BorderLayout(16, 16));
    rootPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    rootPanel.setBackground(new Color(241, 245, 249));

    connectionLabel = new JLabel("Connecting to " + brokerUrl + " (root: " + topics.root() + ")...");
    connectionLabel.setFont(connectionLabel.getFont().deriveFont(Font.PLAIN, 12f));
    connectionLabel.setForeground(new Color(71, 85, 105));
    rootPanel.add(buildHeader(connectionLabel), BorderLayout.NORTH);

    JPanel centerContainer = new JPanel(new BorderLayout(0, 16));
    centerContainer.setOpaque(false);

    JPanel roomsGrid = new JPanel(new GridLayout(1, DashboardTopics.ROOMS.size(), 16, 16));
    roomsGrid.setOpaque(false);
    for (String room : DashboardTopics.ROOMS) {
      String title = ROOM_TITLES.getOrDefault(room, room);
      RoomLightPanel card = new RoomLightPanel(
          room,
          title,
          topics.root(),
          () -> toggleHandler.accept(room),
          targetState -> setHandler.accept(room, targetState));
      roomPanels.put(room, card);
      roomsGrid.add(card);
    }
    centerContainer.add(roomsGrid, BorderLayout.CENTER);
    centerContainer.add(buildThermostatPlaceholderPanel(), BorderLayout.SOUTH);
    rootPanel.add(centerContainer, BorderLayout.CENTER);

    activityLabel = new JLabel("Waiting for MQTT connection and retained device statuses...");
    activityLabel.setFont(activityLabel.getFont().deriveFont(Font.PLAIN, 12f));
    activityLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
    rootPanel.add(activityLabel, BorderLayout.SOUTH);

    setContentPane(rootPanel);
    pack();
    setLocationRelativeTo(null);

    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        onWindowClose.run();
      }
    });
  }

  /** Wires room panel button actions to an active {@link DashboardController}. */
  public void bindController(DashboardController controller) {
    Objects.requireNonNull(controller, "controller must not be null");
    this.toggleHandler = controller::toggleLight;
    this.setHandler = controller::setLight;
    for (RoomLightPanel panel : roomPanels.values()) {
      panel.setControlsEnabled(true);
    }
  }

  @Override
  public void updateRoomState(String room, LightState state) {
    RoomLightPanel panel = roomPanels.get(room);
    if (panel != null) {
      panel.setLightState(state);
    }
  }

  @Override
  public void updateConnectionStatus(boolean connected, String detail) {
    connectionLabel.setText(detail);
    connectionLabel.setForeground(
        connected ? new Color(22, 101, 52) : new Color(185, 28, 28));
    for (RoomLightPanel panel : roomPanels.values()) {
      panel.setControlsEnabled(connected);
    }
  }

  @Override
  public void showActivity(String message, boolean error) {
    activityLabel.setText(message);
    activityLabel.setForeground(
        error ? new Color(185, 28, 28) : new Color(51, 65, 85));
  }

  private static JPanel buildHeader(JLabel connectionLabel) {
    JPanel header = new JPanel(new BorderLayout(8, 4));
    header.setOpaque(false);
    JLabel heading = new JLabel("Mini Smart Home Dashboard");
    heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
    header.add(heading, BorderLayout.NORTH);
    header.add(connectionLabel, BorderLayout.SOUTH);
    return header;
  }

  private static JPanel buildThermostatPlaceholderPanel() {
    // TODO (Issue #36 / #17): Replace placeholder with live thermostat controls once the
    // temperature module finalizes its MQTT topics and JSON payload format.
    JPanel panel = new JPanel(new BorderLayout(8, 4));
    panel.setBackground(new Color(250, 251, 252));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(216, 222, 228), 1, true),
        BorderFactory.createEmptyBorder(12, 16, 12, 16)));

    JLabel title = new JLabel("Thermostat");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

    JLabel note = new JLabel(
        "Pending temperature module MQTT topic & JSON payload contract (Issues #17, #36).");
    note.setForeground(new Color(100, 116, 139));
    note.setFont(note.getFont().deriveFont(Font.PLAIN, 12f));

    panel.add(title, BorderLayout.NORTH);
    panel.add(note, BorderLayout.CENTER);
    return panel;
  }
}
