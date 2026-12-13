package edu.calpoly.csc3100.smarthome.simulator.device;

/**
 * Represents a simulated smart home thermostat.
 *
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public class Thermostat implements SmartDevice {

    private final String room;
    private double temperature;

    /**
     * Creates a thermostat with a default temperature.
     *
     * @param room the room where the thermostat is located
     */
    public Thermostat(String room) {
        this.room = room;
        this.temperature = 70.0;
    }

    @Override
    public String getRoom() {
        return room;
    }

    @Override
    public String getType() {
        return "thermostat";
    }

    @Override
    public String getState() {
        return String.valueOf(temperature);
    }

    /**
     * Returns the current temperature.
     *
     * @return temperature in Fahrenheit
     */
    public double getTemperature() {
        return temperature;
    }

    /**
     * Updates the thermostat temperature.
     *
     * @param temperature the requested temperature
     * @throws IllegalArgumentException if temperature is not finite
     */
    public void setTemperature(double temperature) {
        if (!Double.isFinite(temperature)) {
            throw new IllegalArgumentException(
                    "Temperature must be a finite value");
        }

        this.temperature = temperature;
    }
}