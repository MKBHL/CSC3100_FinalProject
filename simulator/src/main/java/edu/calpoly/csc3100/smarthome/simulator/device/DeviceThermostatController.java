package edu.calpoly.csc3100.smarthome.simulator.device;

import edu.calpoly.csc3100.smarthome.temperature.NormalMode;
import edu.calpoly.csc3100.smarthome.temperature.ThermostatController;

/**
 * Connects temperature automation to the simulated thermostat.
 *
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public class DeviceThermostatController extends ThermostatController {

    private final Thermostat device;

    public DeviceThermostatController(Thermostat device) {
        super(new NormalMode());
        this.device = device;
    }

    @Override
    public double applyStrategy(double requestedTemperature) {
        double result = super.applyStrategy(requestedTemperature);
        device.setTemperature(result);
        return device.getTemperature();
    }
}