# Temperature Automation — Metrics

Scope: module `temperature`, package `edu.calpoly.csc3100.smarthome.temperature`, production code
only (test sources excluded). Profiles: Martin packaging metrics (`A`, `Ca`, `Ce`, `I`, `D`) and
method cyclomatic complexity (`v(G)`). Owner: Anthony Soto.

## Package metrics (Martin)

| Package | A | Ca | Ce | I | D |
|---|---:|---:|---:|---:|---:|
| `edu.calpoly.csc3100.smarthome.temperature` | 0.14 | 2 | 0 | 0.00 | 0.86 |

- **A = 0.14:** 1 of 7 top-level types is abstract: `TemperatureStrategy`. The nested
  `TemperaturePayload.Mode` enum is not included in the top-level type count.
- **Ca = 2:** The `simulator` and `simulator.device` packages depend on this package through
  `SimulatorMain` and `DeviceThermostatController`.
- **Ce = 0:** Temperature production code does not depend on other project packages. Its Paho and
  Jackson dependencies are external libraries and are excluded from intra-project coupling.
- **I and D:** `I = Ce / (Ca + Ce) = 0 / 2 = 0.00`. The distance from the main sequence is
  `D = |A + I - 1| = |0.14 + 0 - 1| = 0.86`. This package is stable and predominantly concrete,
  consistent with a concrete library used by the simulator.

## Method complexity metrics

The source-based `v(G)` estimates count `if`/loop decisions, short-circuit boolean operators,
`switch` arms, and `catch` clauses. Generated record and enum methods are excluded.

| Method | v(G) | Notes |
|---|---:|---|
| `TemperaturePayload.parseCommand(String)` | **9** | Blank-input check, JSON parsing, object/field validation, and mode validation |
| `TemperatureMQTTHandler.handleCommand(String, MqttMessage)` | **6** | Topic check, command parsing, two mode branches, and publish error handling |
| `MQTTTopics.rootFromEnv(Map)` | 4 | Missing/blank root check and fallback after slash trimming |
| `TemperatureMQTTHandler.start()` | 4 | Already-subscribed and connected checks plus subscription error handling |
| `TemperatureMQTTHandler.close()` | 4 | Subscription and connection checks plus unsubscribe error handling |
| `EnergySavingMode.getTargetTemperature()` | 4 | Missing-reading guard and below/above/equal target branches |
| `MQTTTopics.stripTrailingSlashes(String)` | 3 | Bounded loop with a compound condition |
| `TemperaturePayload.readTemperature(JsonNode, String)` | 3 | Missing/nonnumeric field check with a compound condition |
| 7 methods and constructors | 2 | Single guard, short-circuit condition, or error-handling branch |
| 23 methods and constructors | 1 | Straight-line methods, constructors, and strategy declarations |
| **Total (38 methods/constructors)** | **74** | |
| **Average** | **1.95** | |

- **Highest CC:** `TemperaturePayload.parseCommand` (`v(G) = 9`) validates the JSON object,
  both numeric temperature fields, and the mode before a command reaches the controller.
- **Average CC = 1.95**; all 38 declared methods and constructors are below 10, the usual
  threshold for refactoring.

