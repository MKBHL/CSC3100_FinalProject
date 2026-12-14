package edu.calpoly.csc3100.smarthome.dashboard;

import java.util.Objects;

/**
 * Confirmed thermostat state reported by the simulator on {@code smarthome/thermostat/status}.
 *
 * @param temperature resulting set point in degrees Fahrenheit
 * @param mode        control mode the simulator applied
 * @author Tobin Discoe
 * @version 1.0
 */
public record ThermostatStatus(double temperature, ThermostatMode mode) {
  public ThermostatStatus {
    if (!Double.isFinite(temperature)) {
      throw new IllegalArgumentException("temperature must be finite");
    }
    Objects.requireNonNull(mode, "mode must not be null");
  }
}
