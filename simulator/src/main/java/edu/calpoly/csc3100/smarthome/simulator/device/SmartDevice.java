package edu.calpoly.csc3100.smarthome.simulator.device;

/**
 * Defines common operations for simulated smart home devices.
 *
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public interface SmartDevice {

    /**
     * Returns the room where the device is located.
     *
     * @return the room name
     */
    String getRoom();

    /**
     * Returns the type of smart device.
     *
     * @return the device type
     */
    String getType();

    /**
     * Returns the current state of the device.
     *
     * @return the device state
     */
    String getState();
}