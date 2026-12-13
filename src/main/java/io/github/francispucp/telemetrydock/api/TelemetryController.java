package io.github.francispucp.telemetrydock.api;

import java.util.List;

import io.github.francispucp.telemetrydock.ingest.TelemetryStore;
import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private static final int MAX_LIMIT = 1000;

    private final TelemetryStore store;

    public TelemetryController(TelemetryStore store) {
        this.store = store;
    }

    /** The most recent packet, or 204 No Content if nothing has arrived yet. */
    @GetMapping("/latest")
    public ResponseEntity<TelemetryPacket> latest() {
        return store.latest()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** The last {@code limit} packets, oldest first. */
    @GetMapping
    public List<TelemetryPacket> recent(@RequestParam(defaultValue = "50") int limit) {
        return store.recent(Math.min(Math.max(limit, 1), MAX_LIMIT));
    }
}
