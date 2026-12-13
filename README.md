# TelemetryDock 🚢🛰️

**Open-source ground station backend for CubeSats, rockets and ESP32/Arduino projects.**

TelemetryDock reads telemetry packets from a serial port, validates and stores them,
and serves them over a REST API and a WebSocket so any dashboard can show them live.

> ⚠️ Early development (v0.1). Not ready for production yet.

## Planned for v0.1

- [ ] Read packets from a serial port (ESP32 / Arduino)
- [ ] Validate and store telemetry
- [ ] REST API: latest packet, time range, CSV export
- [ ] WebSocket stream with every new packet

## Requirements

- Java 25+
- Maven 3.9+

## Run it

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080/api/status>.

## License

MIT — see [LICENSE](LICENSE).
