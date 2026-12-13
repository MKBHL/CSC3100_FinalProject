package edu.calpoly.csc3100.smarthome.simulator.device;

/**
 * Factory for creating simulated smart home devices.
 *
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public class DeviceFactory {

    /**
     * Creates a smart device based on the requested type.
     *
     * @param type the type of device
     * @param room the room where the device is located
     * @return the created smart device
     * @throws IllegalArgumentException if the device type is invalid
     */
    public static SmartDevice createDevice(String type, String room) {
        if ("light".equalsIgnoreCase(type)) {
            return new Light(room);
        } else if ("thermostat".equalsIgnoreCase(type)) {
            return new Thermostat(room);
        } else {
            throw new IllegalArgumentException(
                    "Invalid device type: " + type);
        }
    }
}