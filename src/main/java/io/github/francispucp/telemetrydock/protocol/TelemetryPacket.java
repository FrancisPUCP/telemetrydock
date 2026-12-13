package io.github.francispucp.telemetrydock.protocol;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One telemetry packet received from the board.
 *
 * @param sequence   packet counter sent by the board
 * @param receivedAt when the ground station received it
 * @param fields     measurements by name, e.g. {@code alt -> 152.3}
 */
public record TelemetryPacket(long sequence, Instant receivedAt, Map<String, Double> fields) {

    public TelemetryPacket {
        // keep the order the board sent them in
        fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }
}
