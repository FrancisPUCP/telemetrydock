# TelemetryDock 🚢🛰️

**Open-source ground station backend for CubeSats, rockets and ESP32/Arduino projects.**

TelemetryDock reads telemetry packets from a serial port, validates them,
and serves them over a REST API and a WebSocket so any dashboard can show them live.

> ⚠️ Early development (v0.1). Not ready for production yet.

## Features

- ✅ Simple, documented [line protocol](docs/PROTOCOL.md) with optional checksum
- ✅ Serial port reader with auto-reconnect (Linux, Windows, macOS)
- ✅ Built-in simulator: try it without any hardware
- ✅ REST API: status, latest packet, recent packets
- ✅ WebSocket live stream at `/ws/telemetry`
- ✅ Built-in live page at <http://localhost:8080/>
- ✅ Storage in SQLite (default, zero setup), MySQL or PostgreSQL
- ✅ CSV export of a whole flight

## Requirements

- Java 25+
- Maven 3.9+

## Quick start (no hardware)

```bash
mvn spring-boot:run
```

The simulator starts by default. Open:

- <http://localhost:8080/> — live page with values and a chart
- <http://localhost:8080/api/status> — is it running, packet counters
- <http://localhost:8080/api/telemetry/latest> — the last packet
- <http://localhost:8080/api/telemetry?limit=10> — the last 10 packets
- <http://localhost:8080/api/telemetry/export.csv> — download everything saved as CSV

## Storage and CSV export

Packets are saved to `telemetrydock.db` (SQLite) in the folder where you run TelemetryDock.
Export them, optionally for a time range:

```
/api/telemetry/export.csv
/api/telemetry/export.csv?from=2026-12-13T20:00:00Z&to=2026-12-13T21:00:00Z
```

To use MySQL or PostgreSQL instead, change these lines in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/telemetrydock
spring.datasource.username=telemetrydock
spring.datasource.password=secret
spring.datasource.driver-class-name=org.postgresql.Driver
spring.sql.init.platform=postgresql
# and delete spring.datasource.hikari.maximum-pool-size=1
```

For MySQL use `jdbc:mysql://...`, `com.mysql.cj.jdbc.Driver` and `spring.sql.init.platform=mysql`.

## WebSocket

Connect to `ws://localhost:8080/ws/telemetry`. Every packet arrives as JSON:

```json
{"sequence":42,"receivedAt":"2026-12-13T22:39:03Z","fields":{"alt":152.3,"az":9.81}}
```

```js
const ws = new WebSocket("ws://localhost:8080/ws/telemetry");
ws.onmessage = (e) => console.log(JSON.parse(e.data));
```

## Using a real board

1. Flash [`examples/esp32/telemetrydock_example.ino`](examples/esp32/telemetrydock_example.ino)
   (or make your firmware follow the [protocol](docs/PROTOCOL.md)).
2. Run:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--telemetrydock.source=serial --telemetrydock.serial.port=/dev/ttyUSB0"
```

On Linux, if the port can't be opened, add yourself to the `dialout` group and log in again:

```bash
sudo usermod -aG dialout $USER
```

## Configuration

All settings live in `src/main/resources/application.properties`:

| Property | Default | Meaning |
|----------|---------|---------|
| `telemetrydock.source` | `simulator` | `simulator` or `serial` |
| `telemetrydock.serial.port` | `/dev/ttyUSB0` | Serial device (`COM3` on Windows) |
| `telemetrydock.serial.baud-rate` | `115200` | Must match `Serial.begin(...)` |
| `telemetrydock.simulator.interval-ms` | `1000` | Time between simulated packets |
| `telemetrydock.buffer-size` | `1000` | Packets kept in memory |

## License

MIT — see [LICENSE](LICENSE).
