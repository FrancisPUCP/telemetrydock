package io.github.francispucp.telemetrydock.api;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import io.github.francispucp.telemetrydock.ingest.TelemetryStore;
import io.github.francispucp.telemetrydock.protocol.CsvExporter;
import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;
import io.github.francispucp.telemetrydock.storage.TelemetryRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private static final int MAX_LIMIT = 1000;
    private static final int MAX_EXPORT_ROWS = 100_000;
    private static final DateTimeFormatter FILE_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

    private final TelemetryStore store;
    private final TelemetryRepository repository;

    public TelemetryController(TelemetryStore store, TelemetryRepository repository) {
        this.store = store;
        this.repository = repository;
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

    /**
     * Downloads saved packets as CSV. Optional ISO-8601 range, e.g.
     * {@code ?from=2026-12-13T20:00:00Z&to=2026-12-13T21:00:00Z}. Max 100 000 rows.
     */
    @GetMapping("/export.csv")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        Instant start = from != null ? from : Instant.EPOCH;
        Instant end = to != null ? to : Instant.now().plusSeconds(1);
        List<TelemetryPacket> packets = repository.findBetween(start, end, MAX_EXPORT_ROWS);

        String filename = "telemetrydock-" + FILE_TIME.format(Instant.now()) + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(CsvExporter.toCsv(packets));
    }
}
