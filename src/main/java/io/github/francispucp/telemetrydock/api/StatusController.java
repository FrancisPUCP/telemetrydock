package io.github.francispucp.telemetrydock.api;

import java.time.Instant;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple health endpoint to check that the ground station is running.
 */
@RestController
@RequestMapping("/api")
public class StatusController {

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "name", "TelemetryDock",
                "version", "0.1.0-SNAPSHOT",
                "status", "UP",
                "time", Instant.now().toString());
    }
}
