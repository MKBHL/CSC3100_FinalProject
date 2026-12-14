package edu.calpoly.csc3100.smarthome.temperature;

/**
 * Allows a four-degree Fahrenheit range around the 70-degree Fahrenheit setpoint by default.
 * The adjusted target shifts away from the setpoint based on the current temperature.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public class EnergySavingMode implements TemperatureStrategy {
    private static final double DEFAULT_TARGET_TEMPERATURE = 70.0;
    private static final double TEMPERATURE_OFFSET = 4.0;

    private double targetTemperature = DEFAULT_TARGET_TEMPERATURE;
    private Double currentTemperature;

    @Override
    public String getModeName() {
        return "Energy Saving";
    }

    /**
     * Gets the adjusted target temperature. The target shifts below the setpoint when the
     * current temperature is below it, and above the setpoint when the current temperature is
     * above it.
     *
     * @return the adjusted target temperature in degrees Fahrenheit
     * @throws IllegalStateException if no current temperature reading has been supplied
     */
    @Override
    public double getTargetTemperature() {
        if (currentTemperature == null) {
            throw new IllegalStateException("Current temperature has not been reported.");
        }
        if (currentTemperature < targetTemperature) {
            return targetTemperature - TEMPERATURE_OFFSET;
        }
        if (currentTemperature > targetTemperature) {
            return targetTemperature + TEMPERATURE_OFFSET;
        }
        return targetTemperature;
    }

    /**
     * Gets the latest current temperature reading.
     *
     * @return the current temperature in degrees Fahrenheit
     * @throws IllegalStateException if no current temperature reading has been supplied
     */
    @Override
    public double getCurrentTemperature() {
        if (currentTemperature == null) {
            throw new IllegalStateException("Current temperature has not been reported.");
        }
        return currentTemperature;
    }

    /**
     * Changes the setpoint from which the energy-saving target is calculated.
     *
     * @param temperature the setpoint in degrees Fahrenheit
     * @throws IllegalArgumentException if the temperature is not finite
     */
    @Override
    public void setTargetTemperature(double temperature) {
        validateTemperature(temperature);
        targetTemperature = temperature;
    }

    /**
     * Updates the latest current temperature reading.
     *
     * @param temperature the current temperature in degrees Fahrenheit
     * @throws IllegalArgumentException if the temperature is not finite
     */
    @Override
    public void setCurrentTemperature(double temperature) {
        validateTemperature(temperature);
        currentTemperature = temperature;
    }

    private static void validateTemperature(double temperature) {
        if (!Double.isFinite(temperature)) {
            throw new IllegalArgumentException("Temperature must be a finite value in degrees Fahrenheit.");
        }
    }
}
