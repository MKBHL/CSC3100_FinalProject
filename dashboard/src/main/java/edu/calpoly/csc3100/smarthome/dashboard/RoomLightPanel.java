package edu.calpoly.csc3100.smarthome.dashboard;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Swing card displaying one room's live light status badge and ON / OFF / Toggle controls.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class RoomLightPanel extends JPanel {
  private static final Color CARD_BG = new Color(250, 251, 252);
  private static final Color CARD_BORDER = new Color(216, 222, 228);
  private static final Color BADGE_ON_BG = new Color(220, 252, 231);
  private static final Color BADGE_ON_FG = new Color(22, 101, 52);
  private static final Color BADGE_OFF_BG = new Color(226, 232, 240);
  private static final Color BADGE_OFF_FG = new Color(51, 65, 85);
  private static final Color BADGE_UNKNOWN_BG = new Color(254, 243, 199);
  private static final Color BADGE_UNKNOWN_FG = new Color(146, 64, 14);

  private final String roomKey;
  private final JLabel statusBadge;
  private final JButton toggleButton;
  private final JButton onButton;
  private final JButton offButton;
  private LightState currentState = LightState.UNKNOWN;

  public RoomLightPanel(
      String roomKey,
      String displayName,
      String topicRoot,
      Runnable onToggle,
      Consumer<LightState> onSetState) {
    this.roomKey = Objects.requireNonNull(roomKey);
    Objects.requireNonNull(onToggle);
    Objects.requireNonNull(onSetState);

    setLayout(new BorderLayout(0, 12));
    setBackground(CARD_BG);
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(CARD_BORDER, 1, true),
        BorderFactory.createEmptyBorder(16, 16, 16, 16)));

    JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

    JLabel titleLabel = new JLabel(displayName);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel topicLabel = new JLabel(topicRoot + "/" + roomKey + "/light/*");
    topicLabel.setFont(topicLabel.getFont().deriveFont(Font.PLAIN, 11f));
    topicLabel.setForeground(new Color(100, 116, 139));
    topicLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    header.add(titleLabel);
    header.add(Box.createVerticalStrut(4));
    header.add(topicLabel);
    add(header, BorderLayout.NORTH);

    statusBadge = new JLabel("", SwingConstants.CENTER);
    statusBadge.setOpaque(true);
    statusBadge.setFont(statusBadge.getFont().deriveFont(Font.BOLD, 18f));
    statusBadge.setPreferredSize(new Dimension(140, 56));
    statusBadge.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    add(statusBadge, BorderLayout.CENTER);

    JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
    controls.setOpaque(false);

    toggleButton = new JButton("Toggle");
    onButton = new JButton("ON");
    offButton = new JButton("OFF");

    toggleButton.addActionListener(e -> onToggle.run());
    onButton.addActionListener(e -> onSetState.accept(LightState.ON));
    offButton.addActionListener(e -> onSetState.accept(LightState.OFF));

    controls.add(toggleButton);
    controls.add(onButton);
    controls.add(offButton);
    add(controls, BorderLayout.SOUTH);

    setControlsEnabled(false);
    setLightState(LightState.UNKNOWN);
  }

  public String roomKey() {
    return roomKey;
  }

  public LightState currentState() {
    return currentState;
  }

  public String badgeText() {
    return statusBadge.getText();
  }

  /** Updates the visual status indicator for this room. Must be called on the Swing EDT. */
  public void setLightState(LightState state) {
    this.currentState = Objects.requireNonNull(state);
    if (state == LightState.ON) {
      statusBadge.setText("ON");
      statusBadge.setBackground(BADGE_ON_BG);
      statusBadge.setForeground(BADGE_ON_FG);
    } else if (state == LightState.OFF) {
      statusBadge.setText("OFF");
      statusBadge.setBackground(BADGE_OFF_BG);
      statusBadge.setForeground(BADGE_OFF_FG);
    } else {
      statusBadge.setText("UNKNOWN");
      statusBadge.setBackground(BADGE_UNKNOWN_BG);
      statusBadge.setForeground(BADGE_UNKNOWN_FG);
    }
  }

  /** Enables or disables command buttons depending on whether a command publisher is ready. */
  public void setControlsEnabled(boolean enabled) {
    toggleButton.setEnabled(enabled);
    onButton.setEnabled(enabled);
    offButton.setEnabled(enabled);
  }

  JButton toggleButton() {
    return toggleButton;
  }

  JButton onButton() {
    return onButton;
  }

  JButton offButton() {
    return offButton;
  }
}
