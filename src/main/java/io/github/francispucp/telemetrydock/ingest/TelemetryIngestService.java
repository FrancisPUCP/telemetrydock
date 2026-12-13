package io.github.francispucp.telemetrydock.ingest;

import java.util.concurrent.atomic.AtomicLong;

import io.github.francispucp.telemetrydock.protocol.TelemetryParseException;
import io.github.francispucp.telemetrydock.protocol.TelemetryParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Entry point for every raw line coming from a source (serial port or simulator).
 */
@Service
public class TelemetryIngestService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryIngestService.class);

    private final TelemetryParser parser = new TelemetryParser();
    private final TelemetryStore store;

    private final AtomicLong accepted = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();
    private final AtomicLong ignored = new AtomicLong();

    public TelemetryIngestService(TelemetryStore store) {
        this.store = store;
    }

    public void ingest(String line) {
        try {
            parser.parse(line).ifPresentOrElse(packet -> {
                store.add(packet);
                accepted.incrementAndGet();
                log.debug("packet {} accepted: {}", packet.sequence(), packet.fields());
            }, () -> {
                ignored.incrementAndGet();
                log.trace("ignored non-packet line: {}", line);
            });
        } catch (TelemetryParseException e) {
            rejected.incrementAndGet();
            log.warn("rejected line '{}': {}", line, e.getMessage());
        }
    }

    public long acceptedCount() {
        return accepted.get();
    }

    public long rejectedCount() {
        return rejected.get();
    }

    public long ignoredCount() {
        return ignored.get();
    }
}
