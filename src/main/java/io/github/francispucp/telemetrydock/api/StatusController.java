package io.github.francispucp.telemetrydock.api;

import java.time.Instant;
import java.util.Map;

import io.github.francispucp.telemetrydock.config.TelemetryDockProperties;
import io.github.francispucp.telemetrydock.ingest.TelemetryIngestService;
import io.github.francispucp.telemetrydock.storage.TelemetryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health endpoint: is the ground station running and how many packets has it seen.
 */
@RestController
@RequestMapping("/api")
public class StatusController {

    private final TelemetryIngestService ingest;
    private final TelemetryDockProperties properties;
    private final TelemetryRepository repository;

    public StatusController(TelemetryIngestService ingest, TelemetryDockProperties properties,
                            TelemetryRepository repository) {
        this.ingest = ingest;
        this.properties = properties;
        this.repository = repository;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "name", "TelemetryDock",
                "version", "0.1.0-SNAPSHOT",
                "status", "UP",
                "source", properties.source().name().toLowerCase(),
                "packets", Map.of(
                        "accepted", ingest.acceptedCount(),
                        "rejected", ingest.rejectedCount(),
                        "ignored", ingest.ignoredCount(),
                        "stored", repository.count()),
                "time", Instant.now().toString());
    }
}
