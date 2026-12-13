# Device Simulator — Metrics

Scope: module `simulator`, production code only
(test sources excluded).

Method: Manual analysis of Java source code.

Owner: Srinitya Doppalapudi.

## Package metrics (Martin)

| Package | A | Ca | Ce | I | D |
|---|---|---|---|---|---|
| `edu.calpoly.csc3100.smarthome.simulator` | 0.00 | 0 | 2 | 1.00 | 0.00 |
| `edu.calpoly.csc3100.smarthome.simulator.device` | 0.20 | 1 | 1 | 0.50 | 0.30 |

### Formulas

- A = Abstract types / Total types
- Ca = Number of incoming package dependencies
- Ce = Number of outgoing package dependencies
- I = Ce / (Ca + Ce)
- D = |A + I - 1|

Only distinct project package dependencies are counted.
External libraries are excluded.

### Simulator package

- A = 0/1 = 0.00
- Ca = 0
- Ce = 2 (device and temperature packages)
- I = 2/(0 + 2) = 1.00
- D = |0.00 + 1.00 - 1| = 0.00

### Simulator device package

- A = 1/5 = 0.20 (SmartDevice is an interface)
- Ca = 1 (simulator package)
- Ce = 1 (temperature package)
- I = 1/(1 + 1) = 0.50
- D = |0.20 + 0.50 - 1| = 0.30

## Cyclomatic Complexity (CC)

Cyclomatic complexity measures the number of independent
execution paths through a method.

Formula: CC = Number of decision points + 1.

Decision points include conditional statements, loops,
catch blocks, ternary expressions, and short-circuit
logical operators.

| Class | Method | CC |
|---|---|---:|
| SimulatorMain | SimulatorMain() | 1 |
| SimulatorMain | main(String[]) | 13 |
| SimulatorMain | publishLightStatus(...) | 1 |
| Light | Light(String) | 1 |
| Light | getRoom() | 1 |
| Light | getType() | 1 |
| Light | getState() | 2 |
| Light | setState(String) | 3 |
| Thermostat | Thermostat(String) | 1 |
| Thermostat | getRoom() | 1 |
| Thermostat | getType() | 1 |
| Thermostat | getState() | 1 |
| Thermostat | getTemperature() | 1 |
| Thermostat | setTemperature(double) | 2 |
| DeviceFactory | createDevice(String, String) | 3 |
| DeviceThermostatController | DeviceThermostatController(Thermostat) | 1 |
| DeviceThermostatController | applyStrategy(double) | 1 |
| **Total (17 methods and constructors)** | | **35** |
| **Average** | | **2.06** |

Abstract interface methods and implicit constructors are excluded.
Lambda callback decisions are included in the enclosing main method.

## Analysis

- The simulator package has a distance of 0.00, placing it
  on the main sequence under the selected coupling convention.
- The device package uses the SmartDevice interface to provide
  abstraction and support the Factory pattern.
- SimulatorMain.main() has the highest cyclomatic complexity
  because it handles configuration, MQTT subscriptions,
  command validation, and shutdown.
- Future improvements could separate MQTT command handling
  and configuration into smaller methods.
- The remaining methods have low cyclomatic complexity,
  making their behavior easier to understand and test.