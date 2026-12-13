package io.github.francispucp.telemetrydock.ingest;

import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;

/** Anything that wants to be told about every accepted packet (WebSocket, database...). */
public interface TelemetryListener {

    void onPacket(TelemetryPacket packet);
}
