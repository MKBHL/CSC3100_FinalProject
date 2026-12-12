package edu.calpoly.csc3100.smarthome.temperature;

import java.util.Objects;

/**
 * Applies the currently selected temperature-control strategy to requested setpoints.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public class ThermostatController {
    private TemperatureStrategy strategy;
    private Double currentTemperature;

    /**
     * Creates a controller with the selected temperature-control strategy.
     *
     * @param strategy the strategy to select
     * @throws NullPointerException if strategy is {@code null}
     */
    public ThermostatController(TemperatureStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    /**
     * Selects a new temperature-control strategy. The most recent current temperature reading,
     * if present, is supplied to the new strategy.
     *
     * @param strategy the strategy to select
     * @throws NullPointerException if strategy is {@code null}
     */
    public void setStrategy(TemperatureStrategy strategy) {
        TemperatureStrategy newStrategy =
                Objects.requireNonNull(strategy, "strategy must not be null");
        if (currentTemperature != null) {
            newStrategy.setCurrentTemperature(currentTemperature);
        }
        this.strategy = newStrategy;
    }

    /**
     * Updates the current temperature reading for the selected strategy.
     *
     * @param temperature the current temperature in degrees Fahrenheit
     */
    public void setCurrentTemperature(double temperature) {
        strategy.setCurrentTemperature(temperature);
        currentTemperature = temperature;
    }

    /**
     * Applies the selected strategy to a requested setpoint.
     *
     * @param requestedTemperature the requested setpoint in degrees Fahrenheit
     * @return the resulting target temperature in degrees Fahrenheit
     * @throws IllegalStateException if the strategy requires a current reading and none is available
     * @throws IllegalArgumentException if the requested temperature is invalid
     */
    public double applyStrategy(double requestedTemperature) {
        strategy.setTargetTemperature(requestedTemperature);
        return strategy.getTargetTemperature();
    }
}
