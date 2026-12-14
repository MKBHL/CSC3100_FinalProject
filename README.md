# Mini Smart Home Simulator

CSC 3100 Final Project — Connected Systems. Users control and monitor simulated lights and a
thermostat from a Java Swing dashboard and from an AI assistant. Independent Java applications
communicate through MQTT; the device simulator runs in Docker; a local Java MCP server lets the
AI act on the real system.

## Team

| Member | GitHub | Subsystem |
|---|---|---|
| Tobin | sipactivism | Java Swing dashboard |
| Srinitya | srinityad | Smart device simulator (Docker) |
| Marcus | MKBHL | MCP server (AI interaction) |
| Anthony | anthony-Soto | Temperature automation & MQTT integration |

## Architecture

![System architecture](docs/architecture.png)

Three independently running Java applications communicate only through MQTT; none of them calls
another directly. A person interacts through the **Swing dashboard**, and an AI assistant interacts
through the **MCP server**. Both publish commands to `<root>/<room>/light/set`. The **device
simulator** runs in Docker, owns the actual device state, applies each command, and publishes the
confirmed state (retained) to `<root>/<room>/light/status`. The dashboard and the MCP server both
subscribe to those status topics, so they only ever show what the simulator has confirmed.
Thermostat commands follow the same pattern on `<root>/thermostat/set` and
`<root>/thermostat/status`. The simulator delegates them to the `temperature` library.

Diagram source: [docs/architecture.dot](docs/architecture.dot) (render with
`dot -Tpng -Gdpi=170 docs/architecture.dot -o docs/architecture.png`).

## Design patterns

We use three patterns from the course. Each one solves a real problem in our design.

| Pattern | Where | Participating classes | Why we used it |
|---|---|---|---|
| **Observer** | `dashboard`, `mcp-server` | Dashboard: `StatusSubscriber` (subject interface, implemented by `MqttStatusSubscriber`) notifies a `StatusMessageObserver`, which `DashboardController` registers as `this::handleIncomingStatus`. MCP server: `MqttStatusSubscriber` pushes each status message to `LightStatusListener`, which updates `LightStatusStore`. | Status messages arrive at unpredictable times on the MQTT thread. Pushing them to registered observers means the GUI and the AI tools update the moment the simulator reports, without polling, and the subscriber does not depend on who is listening. |
| **Strategy** | `temperature`, `simulator` | `TemperatureStrategy` (interface) · `NormalMode`, `EnergySavingMode` (concrete strategies) · `ThermostatController`, `DeviceThermostatController` (context) | The thermostat must switch between control modes at runtime based on the `mode` field of a command. Each mode is its own class, so adding a new mode does not change the controller and every mode can be unit-tested in isolation. |
| **Factory** | `simulator` | `DeviceFactory.createDevice(type, room)` → `Light`, `Thermostat` (both implement `SmartDevice`) | The simulator creates devices from a type string. The factory keeps the `new Light(...)` / `new Thermostat(...)` decisions in one place and rejects unknown types with a clear error, so `SimulatorMain` only depends on `SmartDevice`. |

## Run the whole system

All three applications must use the **same broker and the same `TOPIC_ROOT`**. On the public
HiveMQ broker, pick a team-unique root so other teams' messages do not mix with ours. Both light
and thermostat topics use this root.

1. **Build every module** (from the repository root):
   ```sh
   mvn -B clean package
   ```
2. **Start the simulator in Docker:**
   ```sh
   docker build -t smarthome-simulator simulator
   docker run --rm --name smarthome-simulator -e TOPIC_ROOT=smarthome smarthome-simulator
   ```
   It logs `Smart home simulator is running.` once it has subscribed to every room.
3. **Start the dashboard** (in a second terminal):
   ```sh
   TOPIC_ROOT=smarthome java -jar dashboard/target/dashboard.jar
   ```
   Every room badge should switch from `UNKNOWN` to `OFF` (the simulator's retained status).
4. **Connect Claude Desktop** to the MCP server (see [MCP server](#mcp-server-ai-interaction)),
   using the same `TOPIC_ROOT` in its `env`.
5. **End-to-end check:** click **ON** for the living room in the dashboard, then ask Claude
   *"Is the living room light on?"* — it should answer ON. Then ask Claude to turn it off and watch
   the dashboard badge change to `OFF`.

## Repository layout

| Folder | What it is | Owner |
|---|---|---|
| `pom.xml` | Parent Maven project: module list and shared library versions | team |
| `mcp-server/` | Local Java MCP server (AI interaction) | Marcus |
| `dashboard/` | Java Swing dashboard | Tobin |
| `simulator/` | Device simulator + `Dockerfile` (runs in Docker) | Srinitya |
| `temperature/` | Temperature automation library, used by the simulator | Anthony |
| `docs/` | UML diagrams and metrics, one folder per module | each owner |

Each module uses the standard Maven layout: code in `src/main/java/edu/calpoly/csc3100/smarthome/<module>/`,
tests in `src/test/java/...`, and a `pom.xml` whose `<parent>` is the root project.

## Build and test

Requires Java 21+ and Maven. From the repository root:

```sh
mvn -B verify          # builds and tests every module (same command CI runs)
```

## MQTT topics and payloads

Broker: `tcp://broker.hivemq.com:1883` (override with `MQTT_BROKER`).
Light and thermostat topics start with a shared team root (`TOPIC_ROOT`, default `smarthome`).
Rooms: `livingroom`, `bedroom`, `kitchen`.

| Topic | Payload | Publisher → Subscriber | QoS / retained |
|---|---|---|---|
| `<root>/<room>/light/set` | `{"state":"ON"}` or `{"state":"OFF"}` | Dashboard, MCP server → Simulator | 1 / no |
| `<root>/<room>/light/status` | `{"state":"ON"}` or `{"state":"OFF"}` | Simulator → Dashboard, MCP server | 1 / yes |
| `<root>/thermostat/set` | `{"temperature":72.0,"currentTemperature":68.0,"mode":"ENERGY_SAVING"}` | Dashboard → Simulator | 1 / no |
| `<root>/thermostat/status` | `{"temperature":66.0,"mode":"ENERGY_SAVING","status":"SUCCESS"}` | Simulator → Dashboard | 1 / yes |

Commands are not retained (a replayed "ON" would re-fire on reconnect). Status is retained so a
newly started app gets the current state immediately.

## MCP server (AI interaction)

*Owner: Marcus Hauen-Limkilde · module `mcp-server`*

A local Java MCP server that lets an AI assistant (Claude Desktop) control and check the smart
home. It runs over stdio, publishes real MQTT commands, and answers status questions from what the
simulator actually reported — not from hard-coded values.

### Tools

| Tool | Input | Effect / result |
|---|---|---|
| `set_light` | `room` (`livingroom` \| `bedroom` \| `kitchen`), `state` (`ON` \| `OFF`) | Publishes `{"state":...}` to `<root>/<room>/light/set`. Invalid input returns an error message listing valid values; nothing is published. |
| `get_light_status` | `room` | Returns the last state the simulator published on `<root>/<room>/light/status`, or says no status has been reported yet. |

### Run it from Claude Desktop

1. Build the jar:
   ```sh
   mvn -q package        # creates mcp-server/target/mcp-server.jar
   ```
2. Find the absolute paths Claude Desktop needs:
   ```sh
   echo "$(/usr/libexec/java_home)/bin/java"
   realpath mcp-server/target/mcp-server.jar
   ```
3. Add the server to `~/Library/Application Support/Claude/claude_desktop_config.json`
   (macOS; on Windows `%APPDATA%\Claude`). Add a top-level `mcpServers` entry, keeping anything
   already in the file:
   ```json
   "mcpServers": {
     "smart-home": {
       "command": "/absolute/path/to/bin/java",
       "args": ["-jar", "/absolute/path/to/mcp-server.jar"],
       "env": { "TOPIC_ROOT": "smarthome" }
     }
   }
   ```
4. Quit Claude Desktop completely (⌘Q) and reopen it. Ask: *"Turn on the living room light"*,
   then *"Is the living room light on?"*

### Verify without the simulator

Open the [HiveMQ web client](https://www.hivemq.com/demos/websocket-client/), connect, and
subscribe to `<root>/#`:

- After `set_light`, a message appears on `<root>/livingroom/light/set`.
- Publish `{"state":"ON"}` to `<root>/livingroom/light/status`; `get_light_status` now reports ON.

### Design

![MCP server class diagram](docs/mcp-server/class-diagram.png)

- **Observer:** `MqttStatusSubscriber` registers a callback with the broker; each status message is
  pushed to `LightStatusListener`, which updates `LightStatusStore`. The MCP server never polls.
- **Programming to an interface:** `LightTools` depends on `LightCommandPublisher`, not on Paho.
  Production uses `MqttLightCommandPublisher`; tests pass a lambda that records messages.
- **Thread safety:** the MQTT thread writes `LightStatusStore` while the MCP thread reads it, so it
  uses a `ConcurrentHashMap`.
- **stdout is reserved** for MCP JSON-RPC; the server logs only to stderr.
- **Reconnect-safe status:** the broker drops a clean-session subscription whenever the connection
  drops (for example when the laptop sleeps), and Paho's automatic reconnect does not restore it.
  `MqttStatusSubscriber` therefore subscribes again in `connectComplete` after every reconnect, on
  a separate thread so it never blocks Paho's callback thread.

### Tests and metrics

15 JUnit 5 tests, no broker required (`LightToolsTest`, `LightStatusListenerTest`,
`MqttStatusSubscriberTest`): valid commands publish exactly once, input is normalized, invalid
rooms/states publish nothing, status updates are stored, malformed or unrelated messages are
ignored, and the status subscription is restored after every reconnect.
Metrics (A, I, D, CC): see [docs/mcp-server/metrics.md](docs/mcp-server/metrics.md).

### Known limitations

- `get_light_status` reports the last *reported* state; if the simulator is offline, that state
  may be stale.

## Swing dashboard

*Owner: Tobin Discoe · module `dashboard`*

A resizable Java Swing desktop dashboard that displays live reported states and controls room lights
(`livingroom`, `bedroom`, and `kitchen`) over MQTT. Commands are published to
`<root>/<room>/light/set` (QoS 1, non-retained), and device state badges reflect only confirmed
messages arriving on `<root>/<room>/light/status` (QoS 1, retained). The *Thermostat* card sends a
target temperature, current temperature and mode (`NORMAL` / `ENERGY_SAVING`) to
`<root>/thermostat/set` and shows the confirmed set point from `<root>/thermostat/status`.

### Build and run

1. Package the runnable JAR from the repository root:
   ```sh
   mvn -B package        # creates dashboard/target/dashboard.jar
   ```
2. Launch the dashboard (uses `tcp://broker.hivemq.com:1883` and topic root `smarthome` by default):
   ```sh
   java -jar dashboard/target/dashboard.jar
   ```
3. Override the broker or topic root with environment variables (use a team-unique `TOPIC_ROOT` on
   the public HiveMQ broker):
   ```sh
   MQTT_BROKER="tcp://broker.hivemq.com:1883" TOPIC_ROOT="smarthome" java -jar dashboard/target/dashboard.jar
   ```

### Verify without the simulator

Open the [HiveMQ web client](https://www.hivemq.com/demos/websocket-client/), connect, and
subscribe to `<root>/#`:

- Before any retained status exists, each room card displays `UNKNOWN`.
- Clicking a room's ON/OFF switch publishes the opposite of its reported state (`{"state":"ON"}`
  or `{"state":"OFF"}`) to `<root>/<room>/light/set`. The knob only moves once the simulator
  confirms the new state on `<root>/<room>/light/status`.
- Publishing `{"state":"ON"}` (retained) to `<root>/livingroom/light/status` immediately updates the
  *Living Room* badge to `ON` in the Swing window (as well as on fresh dashboard startups).
- Clicking **Apply** on the *Thermostat* card publishes
  `{"temperature":72.0,"currentTemperature":68.0,"mode":"NORMAL"}` to `<root>/thermostat/set`;
  publishing `{"temperature":66.0,"mode":"ENERGY_SAVING","status":"SUCCESS"}` to
  `<root>/thermostat/status` updates the card's *Reported* line.

### Design

![Swing dashboard class diagram](docs/dashboard/class-diagram.png)

- **Observer:** `MqttStatusSubscriber` subscribes to `<root>/+/light/status` and `<root>/thermostat/status` (and re-subscribes on
  automatic reconnect via `MqttCallbackExtended`), pushing each incoming status payload to a
  `StatusMessageObserver` implemented by `DashboardController`.
- **Programming to interfaces (MVC separation):** `DashboardController` depends on
  `CommandPublisher`, `StatusSubscriber`, and `DashboardView` rather than Eclipse Paho or `JFrame`,
  keeping transport and top-level window dependencies isolated.
- **Swing EDT & startup responsiveness:** Broker connection runs on a background daemon thread so
  network latency never freezes window launch. Every UI mutation triggered by Paho's MQTT callback
  thread is marshaled onto the Event Dispatch Thread with `SwingUtilities.invokeLater(...)`. Closing
  the window disconnects and closes both Paho clients cleanly.

### Tests and metrics

25 broker-independent JUnit 5 tests (`DashboardTopicsTest`, `LightPayloadsTest`,
`ThermostatPayloadsTest`, `DashboardControllerTest`): environment overrides, light and thermostat
command serialization, tolerant JSON parsing, `UNKNOWN` → `ON` → `OFF` toggle transitions,
malformed/unknown topic rejection, EDT callback marshaling, and headless `RoomLightPanel` switch /
`ThermostatPanel` button dispatch.
Metrics (A, I, D, CC): see [docs/dashboard/metrics.md](docs/dashboard/metrics.md).

### Known limitations

- Like `mcp-server`, each room card shows the last *reported* status on `<root>/<room>/light/status`;
  if the simulator is offline, clicking the switch publishes the command, while the badge and switch wait
  for confirmation from the simulator.

## Device simulator and Docker

*Owner: Srinitya Doppalapudi · module `simulator`*

The device simulator manages three simulated room lights and a thermostat.
It runs independently inside Docker, receives commands through MQTT,
and publishes updated device statuses to the dashboard and MCP server
as applicable.

### Build and run

Requires Java 21+, Maven, and Docker Desktop.

1. Build the executable JAR from the repository root:

   ```sh
   mvn -pl simulator -am clean package
   ```

2. Build the Docker image:

   ```sh
   docker build -t smarthome-simulator simulator
   ```

3. Run the simulator inside Docker:

   ```sh
   docker run --rm --name smarthome-simulator smarthome-simulator
   ```

4. Stop the simulator:

   ```sh
   docker stop smarthome-simulator
   ```

### MQTT configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `MQTT_BROKER` | `tcp://broker.hivemq.com:1883` | MQTT broker connection |
| `TOPIC_ROOT` | `smarthome` | Root for light MQTT topics |

To explicitly configure the simulator:

```sh
docker run --rm --name smarthome-simulator \
  -e MQTT_BROKER=tcp://broker.hivemq.com:1883 \
  -e TOPIC_ROOT=smarthome \
  smarthome-simulator
```

The simulator supports the light and thermostat commands described
in the MQTT topics and payloads section above. Status messages are
published with QoS 1 and retained so that subscribers can receive
the last reported device state.

### Verify simulator functionality

- Start the simulator inside Docker.
- Launch the Swing dashboard.
- Turn the living room, bedroom, and kitchen lights ON and OFF.
- Verify that the dashboard displays the updated states and that
  the simulator logs the published MQTT status messages.
- Send thermostat commands using an MQTT client and verify the
  resulting temperatures in NORMAL and ENERGY_SAVING modes.

View simulator logs from another terminal:

```sh
docker logs -f smarthome-simulator
```
### Design

![Simulator class diagram](docs/simulator/class-diagram.png)

### Tests and Metrics 

17 JUnit 5 tests cover light state changes, thermostat validation,
device creation, and thermostat controller integration.

Run simulator tests from the repository root:

```sh
mvn -pl simulator -am test
```

Manual integration testing verified all three room lights and both
thermostat modes while the simulator was running inside Docker.

Metrics (A, I, D, CC): see 'docs/simulator/metrics.md'.

### Known limitations

- Thermostat MQTT topics currently require the default `smarthome`
  topic root.
- Device states are simulated rather than obtained from physical
  smart home devices.

## Temperature automation

*Owner: Anthony · module `temperature`*

The simulator delegates thermostat commands to this library, which applies the selected
temperature-control strategy.

### Design

![Temperature class diagram](docs/temperature/temperatureUML.png)

### Tests and metrics

Metrics (A, I, D, CC): see [docs/temperature/metrics.md](docs/temperature/metrics.md).

## Release

Pushing a version tag runs [`.github/workflows/release.yml`](.github/workflows/release.yml): it
builds and tests every module (no Release is created if any test fails) and publishes a GitHub
Release with the runnable jars attached:

| Jar | Run with |
|---|---|
| `dashboard.jar` | `java -jar dashboard.jar` |
| `mcp-server.jar` | started by Claude Desktop (see [MCP server](#mcp-server-ai-interaction)) |
| `simulator.jar` | `java -jar simulator.jar`, or in Docker (see [Run the whole system](#run-the-whole-system)) |

To cut the final release once every PR is merged into `main`:

```sh
git checkout main && git pull
git tag v1.0.0
git push origin v1.0.0
```
