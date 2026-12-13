# Changelog

## v0.1.0 — first public release

- Line protocol (`TD,<seq>,key=value...*checksum`), documented in `docs/PROTOCOL.md`
- Serial port reader with auto-reconnect (Linux, Windows, macOS)
- Built-in flight simulator: try it without hardware
- REST API: `/api/status`, `/api/telemetry/latest`, `/api/telemetry?limit=N`
- WebSocket live stream at `/ws/telemetry`
- Live page with values and a chart at `/`
- Storage in SQLite (default), MySQL or PostgreSQL
- CSV export at `/api/telemetry/export.csv`
- ESP32 / Arduino example sketch

**Download `telemetrydock-0.1.0.jar` below and run:** `java -jar telemetrydock-0.1.0.jar` (Java 25+).
