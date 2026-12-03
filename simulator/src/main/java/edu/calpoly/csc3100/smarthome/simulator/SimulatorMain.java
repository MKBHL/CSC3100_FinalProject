package edu.calpoly.csc3100.smarthome.simulator;

/**
 * Entry point for the device simulator that runs in Docker.
 *
 * <p>Owner: Srinitya Doppalapudi. Story 3 (SmartDevice, Light, Thermostat, DeviceFactory;
 * issues #1, #5, #6) and Story 4 (Dockerized simulator with MQTT). Subscribes to
 * {@code <root>/<room>/light/set} and publishes {@code <root>/<room>/light/status} (retained).
 *
 * @author Marcus Hauen-Limkilde (module skeleton); implementation by Srinitya Doppalapudi
 * @version 0.1
 */
public final class SimulatorMain {
  private SimulatorMain() { }

  public static void main(String[] args) {
    // TODO (Srinitya): create devices with the DeviceFactory, subscribe to commands,
    //  publish status. Read MQTT_BROKER and TOPIC_ROOT from the environment.
    System.out.println("Smart home simulator: not implemented yet.");
  }
}
