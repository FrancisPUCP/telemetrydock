package io.github.francispucp.telemetrydock.ingest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import io.github.francispucp.telemetrydock.config.TelemetryDockProperties;
import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;
import org.springframework.stereotype.Component;

/**
 * Keeps the most recent packets in memory. A database comes in a later version.
 */
@Component
public class TelemetryStore {

    private final int capacity;
    private final Deque<TelemetryPacket> packets = new ArrayDeque<>();

    public TelemetryStore(TelemetryDockProperties properties) {
        this.capacity = Math.max(1, properties.bufferSize());
    }

    public synchronized void add(TelemetryPacket packet) {
        if (packets.size() == capacity) {
            packets.removeFirst();
        }
        packets.addLast(packet);
    }

    public synchronized Optional<TelemetryPacket> latest() {
        return Optional.ofNullable(packets.peekLast());
    }

    /** Most recent packets, oldest first. */
    public synchronized List<TelemetryPacket> recent(int limit) {
        List<TelemetryPacket> all = new ArrayList<>(packets);
        int from = Math.max(0, all.size() - Math.max(0, limit));
        return List.copyOf(all.subList(from, all.size()));
    }
}
