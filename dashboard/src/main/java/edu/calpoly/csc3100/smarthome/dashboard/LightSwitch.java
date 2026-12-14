package edu.calpoly.csc3100.smarthome.dashboard;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

/**
 * Slider-style ON/OFF switch. Clicking it does not move the knob; it only asks for the opposite
 * state. The knob moves when {@link #setState(LightState)} is called with the simulator-confirmed
 * state, so the switch never shows a state the device has not reported.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public final class LightSwitch extends JComponent {
  private static final Color TRACK_ON = new Color(34, 197, 94);
  private static final Color TRACK_OFF = new Color(148, 163, 184);
  private static final Color TRACK_UNKNOWN = new Color(251, 191, 36);
  private static final Color TRACK_DISABLED = new Color(203, 213, 225);
  private static final int WIDTH = 64;
  private static final int HEIGHT = 32;

  private final Runnable onClick;
  private LightState state = LightState.UNKNOWN;

  public LightSwitch(Runnable onClick) {
    this.onClick = Objects.requireNonNull(onClick, "onClick must not be null");
    setPreferredSize(new Dimension(WIDTH, HEIGHT));
    setMinimumSize(new Dimension(WIDTH, HEIGHT));
    setMaximumSize(new Dimension(WIDTH, HEIGHT));
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        doClick();
      }
    });
  }

  /** Fires the click callback if the switch is enabled. */
  public void doClick() {
    if (isEnabled()) {
      onClick.run();
    }
  }

  /** Moves the knob to the confirmed state. Must be called on the Swing EDT. */
  public void setState(LightState newState) {
    this.state = Objects.requireNonNull(newState, "state must not be null");
    repaint();
  }

  public LightState state() {
    return state;
  }

  @Override
  public void setEnabled(boolean enabled) {
    super.setEnabled(enabled);
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = WIDTH;
      int h = HEIGHT;
      int x0 = (getWidth() - w) / 2;
      int y0 = (getHeight() - h) / 2;
      Color track;
      if (!isEnabled()) {
        track = TRACK_DISABLED;
      } else if (state == LightState.ON) {
        track = TRACK_ON;
      } else if (state == LightState.OFF) {
        track = TRACK_OFF;
      } else {
        track = TRACK_UNKNOWN;
      }
      g2.setColor(track);
      g2.fillRoundRect(x0, y0, w, h, h, h);

      int pad = 3;
      int knob = h - 2 * pad;
      int knobX;
      if (state == LightState.ON) {
        knobX = x0 + w - pad - knob;
      } else if (state == LightState.OFF) {
        knobX = x0 + pad;
      } else {
        knobX = x0 + (w - knob) / 2;
      }
      g2.setColor(Color.WHITE);
      g2.fillOval(knobX, y0 + pad, knob, knob);
    } finally {
      g2.dispose();
    }
  }
}
