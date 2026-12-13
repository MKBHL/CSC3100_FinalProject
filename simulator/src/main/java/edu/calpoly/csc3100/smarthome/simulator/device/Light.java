package edu.calpoly.csc3100.smarthome.simulator.device;

/**
 * Represents a simulated smart home light.
 *
 * @author Srinitya Doppalapudi
 * @version 1.0
 */
public class Light implements SmartDevice {

    private final String room;
    private boolean on;

    /**
     * Creates a light that is initially turned off.
     *
     * @param room the room where the light is located
     */
    public Light(String room) {
        this.room = room;
        this.on = false;
    }

    @Override
    public String getRoom() {
        return room;
    }

    @Override
    public String getType() {
        return "light";
    }

    @Override
    public String getState() {
        return on ? "ON" : "OFF";
    }

    /**
     * Updates the light state.
     *
     * @param state the requested ON or OFF state
     * @throws IllegalArgumentException if the state is invalid
     */
    public void setState(String state) {
        if ("ON".equals(state)) {
            on = true;
        } else if ("OFF".equals(state)) {
            on = false;
        } else {
            throw new IllegalArgumentException("Invalid light state");
        }
    }
}