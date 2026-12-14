package edu.calpoly.csc3100.smarthome.dashboard;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import java.util.Objects;

/**
 * Swing card for the thermostat: shows the simulator-confirmed set point and mode, and lets the
 * user send a target temperature, current room temperature, and control mode.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class ThermostatPanel extends JPanel {
  /** Callback invoked when the user presses Apply. */
  @FunctionalInterface
  public interface CommandHandler {
    void send(double target, double current, ThermostatMode mode);
  }

  private final JSpinner targetSpinner;
  private final JSpinner currentSpinner;
  private final JComboBox<ThermostatMode> modeCombo;
  private final JButton applyButton;
  private final JLabel reportedLabel;

  public ThermostatPanel(CommandHandler onApply) {
    this(DashboardTopics.DEFAULT_ROOT, onApply);
  }

  public ThermostatPanel(String topicRoot, CommandHandler onApply) {
    Objects.requireNonNull(topicRoot, "topicRoot must not be null");
    Objects.requireNonNull(onApply, "onApply must not be null");
    setLayout(new BorderLayout(8, 8));
    setBackground(new Color(250, 251, 252));
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(216, 222, 228), 1, true),
        BorderFactory.createEmptyBorder(12, 16, 12, 16)));

    JLabel title = new JLabel("Thermostat");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
    JLabel topic = new JLabel(topicRoot + "/thermostat/*");
    topic.setFont(topic.getFont().deriveFont(Font.PLAIN, 11f));
    topic.setForeground(new Color(100, 116, 139));
    JPanel header = new JPanel(new BorderLayout(8, 0));
    header.setOpaque(false);
    header.add(title, BorderLayout.WEST);
    header.add(topic, BorderLayout.EAST);
    add(header, BorderLayout.NORTH);

    reportedLabel = new JLabel();
    reportedLabel.setFont(reportedLabel.getFont().deriveFont(Font.BOLD, 16f));
    add(reportedLabel, BorderLayout.CENTER);

    targetSpinner = new JSpinner(new SpinnerNumberModel(72.0, 40.0, 95.0, 0.5));
    currentSpinner = new JSpinner(new SpinnerNumberModel(68.0, 0.0, 120.0, 0.5));
    modeCombo = new JComboBox<>(ThermostatMode.values());
    applyButton = new JButton("Apply");
    applyButton.addActionListener(e -> onApply.send(
        ((Number) targetSpinner.getValue()).doubleValue(),
        ((Number) currentSpinner.getValue()).doubleValue(),
        (ThermostatMode) modeCombo.getSelectedItem()));

    JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    controls.setOpaque(false);
    controls.add(new JLabel("Target °F"));
    controls.add(targetSpinner);
    controls.add(new JLabel("Current °F"));
    controls.add(currentSpinner);
    controls.add(new JLabel("Mode"));
    controls.add(modeCombo);
    controls.add(applyButton);
    add(controls, BorderLayout.SOUTH);

    setStatus(null);
    setControlsEnabled(false);
  }

  /** Shows the confirmed thermostat state, or UNKNOWN when {@code status} is null. EDT only. */
  public void setStatus(ThermostatStatus status) {
    if (status == null) {
      reportedLabel.setText("Reported: UNKNOWN");
      reportedLabel.setForeground(new Color(146, 64, 14));
    } else {
      reportedLabel.setText(String.format(Locale.ROOT, "Reported: %.1f °F · %s",
          status.temperature(), status.mode()));
      reportedLabel.setForeground(new Color(22, 101, 52));
    }
  }

  public void setControlsEnabled(boolean enabled) {
    targetSpinner.setEnabled(enabled);
    currentSpinner.setEnabled(enabled);
    modeCombo.setEnabled(enabled);
    applyButton.setEnabled(enabled);
  }

  String reportedText() {
    return reportedLabel.getText();
  }

  JButton applyButton() {
    return applyButton;
  }

  JSpinner targetSpinner() {
    return targetSpinner;
  }

  JComboBox<ThermostatMode> modeCombo() {
    return modeCombo;
  }
}
