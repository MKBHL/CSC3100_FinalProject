# Swing Dashboard — Metrics

Scope: module `dashboard`, package `edu.calpoly.csc3100.smarthome.dashboard`, production code only
(test sources excluded). Profiles: Martin packaging metrics (`A`, `Ca`, `Ce`, `I`, `D`) and method
cyclomatic complexity (`v(G)`). Owner: Tobin Discoe.

## Package metrics (Martin)

| Package | A | Ca | Ce | I | D |
|---|---|---|---|---|---|
| `edu.calpoly.csc3100.smarthome.dashboard` | 0.22 | 0 | 0 | 1.00 | 0.78 |

- **A = 0.22:** 4 of 18 top-level types are abstract interfaces (`CommandPublisher`,
  `StatusSubscriber`, `StatusMessageObserver`, and `DashboardView`), decoupling both the Eclipse
  Paho MQTT transport and the Swing `JFrame` view from `DashboardController`. The other 14 are
  concrete classes, enums, and records, including the thermostat types (`ThermostatMode`,
  `ThermostatStatus`, `ThermostatPayloads`, `ThermostatPanel`) and the `LightSwitch` component. The
  nested callback interface `ThermostatPanel.CommandHandler` is not a top-level type and is not
  counted.
- **Ca = 0, Ce = 0 (intra-project):** Within the multi-module repository, `dashboard` is a
  standalone desktop application package: no other project package depends on it (`Ca = 0`), and it
  does not import classes from `mcp-server`, `simulator`, or `temperature` (`Ce = 0`). Its runtime
  dependencies are external libraries (`javax.swing`, `org.eclipse.paho.client.mqttv3`, and Jackson).
- **I and D:** When only intra-project couplings are counted (`Ca = Ce = 0`), `I = Ce / (Ca + Ce)`
  is `0 / 0` (undefined); tools such as MetricsReloaded display `I = 1.00` while computing
  `D = |A + 0 − 1| = 0.78`. Counting external library dependencies as efferent coupling (`Ce > 0`,
  `Ca = 0` → `I = 1.00`), the normalized distance from the main sequence is
  `D = |0.22 + 1.00 − 1|` = **0.22**, placing the package near the main sequence as expected for a
  leaf UI application with clean transport/view abstractions.

## Method complexity metrics

| Method | v(G) | Notes |
|---|---|---|
| `LightPayloads.parseStatusJson(String)` | **7** | Null/blank guard, JSON parse `try/catch`, null root check, textual `state` field check |
| `LightSwitch.paintComponent(Graphics)` | 6 | Track color by enabled/`ON`/`OFF`/`UNKNOWN`, knob position by `ON`/`OFF`/`UNKNOWN` |
| `ThermostatPayloads.fromJson(JsonNode)` | 6 | Null/non-object root and `status` check, then missing temperature or mode |
| `DashboardMain.connectInBackground(...)` | 4 | Background connect `try/catch`, early-close guard, null error-message fallback |
| `DashboardController.handleIncomingStatus(String, String)` | 4 | Thermostat topic routing, room topic validation, and JSON payload validation |
| `DashboardTopics.roomFromLightStatusTopic(String)` | 4 | Null check, loop over `ROOMS`, exact status-topic match |
| `DashboardTopics.rootFromEnv(Map)` | 4 | Null/blank guard and empty-after-slash-trim fallback |
| `LightState.fromWireValue(String)` | 4 | Null guard plus `"ON"` and `"OFF"` matches |
| `MqttCommandPublisher.close()` | 4 | Connected check plus separate `disconnect` and `close` `try/catch` blocks |
| `MqttStatusSubscriber.close()` | 4 | Connected check plus separate `disconnect` and `close` `try/catch` blocks |
| `ThermostatPayloads.parseStatusJson(String)` | 4 | Null/blank guard and JSON parse `try/catch` |
| `ThermostatPayloads.readTemperature(JsonNode)` | 4 | Missing, non-numeric, or non-finite temperature |
| `ThermostatPayloads.readMode(JsonNode)` | 4 | Missing or non-text mode, unknown enum value `catch` |
| `DashboardController.normalizeRoom(String)` | 3 | Null check and known-room membership check |
| `DashboardFrame.updateConnectionStatus(boolean, String)` | 3 | Connected color ternary and loop enabling/disabling room panels |
| `DashboardMain.closeQuietly(AutoCloseable)` | 3 | Null guard and `try/catch` |
| `DashboardTopics.brokerFromEnv(Map)` | 3 | Null and blank checks |
| `DashboardTopics.stripTrailingSlashes(String)` | 3 | `while` loop with bounds and `'/'` condition |
| `LightPayloads.commandJson(LightState)` | 3 | Rejects states other than `ON` and `OFF` |
| `MqttStatusSubscriber$1.connectComplete(boolean, String)` | 3 | Reconnect flag and non-null observer check |
| `RoomLightPanel.setLightState(LightState)` | 3 | `ON`, `OFF`, and `UNKNOWN` badge styling branches |
| 22 methods and constructors | 2 | Single guard, ternary, loop, or `try/catch` |
| 40 methods and constructors | 1 | Straight-line delegation, getters, and initializers |
| **Total (83 methods/constructors)** | **167** | |
| **Average** | **2.01** | |

- **Highest CC:** `LightPayloads.parseStatusJson` (`v(G) = 7`), which defends the MQTT callback path
  against null strings, malformed JSON, missing fields, and non-string state values without ever
  throwing. Every branch is exercised by `LightPayloadsTest`. Thermostat status parsing is split
  into `parseStatusJson`, `fromJson`, `isSuccess`, `readTemperature`, and `readMode` so that no
  single method exceeds `v(G) = 6`; its branches are exercised by `ThermostatPayloadsTest`.
- **Average CC = 2.01**; all 83 methods and constructors are well below 10, the standard threshold
  for refactoring.
