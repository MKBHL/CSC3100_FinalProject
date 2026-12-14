package edu.calpoly.csc3100.smarthome.temperature;

/**
 * Defines an interchangeable temperature-control mode for the simulated thermostat.
 *
 * @author Anthony Soto
 * @version 1.0
 */
public interface TemperatureStrategy {
    String getModeName();
    double getTargetTemperature();
    double getCurrentTemperature();
    void setTargetTemperature(double temperature);
    void setCurrentTemperature(double temperature);
}
