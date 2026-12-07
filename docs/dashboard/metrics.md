# Swing Dashboard — Metrics

Scope: module `dashboard`, package `edu.calpoly.csc3100.smarthome.dashboard`, production code only
(test sources excluded). Profiles: Martin packaging metrics (`A`, `Ca`, `Ce`, `I`, `D`) and method
cyclomatic complexity (`v(G)`). Owner: Tobin Discoe.

## Package metrics (Martin)

| Package | A | Ca | Ce | I | D |
|---|---|---|---|---|---|
| `edu.calpoly.csc3100.smarthome.dashboard` | 0.31 | 0 | 0 | 1.00 | 0.69 |

- **A = 0.31:** 4 of 13 top-level types are abstract interfaces (`CommandPublisher`,
  `StatusSubscriber`, `StatusMessageObserver`, and `DashboardView`), decoupling both the Eclipse
  Paho MQTT transport and the Swing `JFrame` view from `DashboardController`.
- **Ca = 0, Ce = 0 (intra-project):** Within the multi-module repository, `dashboard` is a
  standalone desktop application package: no other project package depends on it (`Ca = 0`), and it
  does not import classes from `mcp-server`, `simulator`, or `temperature` (`Ce = 0`). Its runtime
  dependencies are external libraries (`javax.swing`, `org.eclipse.paho.client.mqttv3`, and Jackson).
- **I and D:** When only intra-project couplings are counted (`Ca = Ce = 0`), `I = Ce / (Ca + Ce)`
  is `0 / 0` (undefined); tools such as MetricsReloaded display `I = 1.00` while computing
  `D = |A + 0 − 1| = 0.69`. Counting external library dependencies as efferent coupling (`Ce > 0`,
  `Ca = 0` → `I = 1.00`), the normalized distance from the main sequence is
  `D = |0.31 + 1.00 − 1|` = **0.31**, placing the package near the main sequence as expected for a
  leaf UI application with clean transport/view abstractions.

## Method complexity metrics

| Method | v(G) | Notes |
|---|---|---|
| `LightPayloads.parseStatusJson(String)` | **7** | Null/blank guard, JSON parse `try/catch`, null root check, textual `state` field check |
| `DashboardMain.connectInBackground(...)` | 4 | Background connect `try/catch`, early-close guard, null error-message fallback |
| `DashboardTopics.roomFromLightStatusTopic(String)` | 4 | Null check, loop over `ROOMS`, exact status-topic match |
| `DashboardTopics.rootFromEnv(Map)` | 4 | Null/blank guard and empty-after-slash-trim fallback |
| `LightState.fromWireValue(String)` | 4 | Null guard plus `"ON"` and `"OFF"` matches |
| `MqttCommandPublisher.close()` | 4 | Connected check plus separate `disconnect` and `close` `try/catch` blocks |
| `MqttStatusSubscriber.close()` | 4 | Connected check plus separate `disconnect` and `close` `try/catch` blocks |
| `DashboardController.handleIncomingStatus(String, String)` | 3 | Topic room validation and JSON payload validation |
| `DashboardController.normalizeRoom(String)` | 3 | Null check and known-room membership check |
| `DashboardFrame.updateConnectionStatus(boolean, String)` | 3 | Connected color ternary and loop enabling/disabling room panels |
| `DashboardMain.closeQuietly(AutoCloseable)` | 3 | Null guard and `try/catch` |
| `DashboardTopics.brokerFromEnv(Map)` | 3 | Null and blank checks |
| `DashboardTopics.stripTrailingSlashes(String)` | 3 | `while` loop with bounds and `'/'` condition |
| `LightPayloads.commandJson(LightState)` | 3 | Rejects states other than `ON` and `OFF` |
| `MqttStatusSubscriber$1.connectComplete(boolean, String)` | 3 | Reconnect flag and non-null observer check |
| `RoomLightPanel.setLightState(LightState)` | 3 | `ON`, `OFF`, and `UNKNOWN` badge styling branches |
| 14 methods and constructors | 2 | Single guard, ternary, loop, or `try/catch` |
| 29 methods and constructors | 1 | Straight-line delegation, getters, and initializers |
| **Total (59 methods/constructors)** | **115** | |
| **Average** | **1.95** | |

- **Highest CC:** `LightPayloads.parseStatusJson` (`v(G) = 7`), which defends the MQTT callback path
  against null strings, malformed JSON, missing fields, and non-string state values without ever
  throwing. Every branch is exercised by `LightPayloadsTest`.
- **Average CC = 1.95**; all 59 methods and constructors are well below 10, the standard threshold
  for refactoring.
