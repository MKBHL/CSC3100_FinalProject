package edu.calpoly.csc3100.smarthome.dashboard;

/**
 * View contract implemented by the Swing dashboard frame so controller logic can be unit-tested
 * headlessly without creating top-level OS windows.
 *
 * @author Tobin Discoe
 * @version 1.0
 */
public interface DashboardView {

  /** Updates the displayed status badge for one room's light. */
  void updateRoomState(String room, LightState state);

  /** Updates the displayed confirmed thermostat set point and mode. */
  void updateThermostat(ThermostatStatus status);

  /** Updates the broker connection status banner. */
  void updateConnectionStatus(boolean connected, String detail);

  /** Displays the latest user command, received update, or error message in the status bar. */
  void showActivity(String message, boolean error);
}
