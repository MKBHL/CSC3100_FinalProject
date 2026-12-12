package edu.calpoly.csc3100.smarthome.temperature;

/**
 * Provides normal temperature control with a 70-degree Fahrenheit target by default.
 * The target remains in effect until it is changed.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public class NormalMode implements TemperatureStrategy {
    private static final double DEFAULT_TARGET_TEMPERATURE = 70.0;

    private double targetTemperature = DEFAULT_TARGET_TEMPERATURE;
    private Double currentTemperature;

    @Override
    public String getModeName() {
        return "Normal";
    }

    @Override
    public double getTargetTemperature() {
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
     * Changes the target temperature.
     *
     * @param temperature the target temperature in degrees Fahrenheit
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
