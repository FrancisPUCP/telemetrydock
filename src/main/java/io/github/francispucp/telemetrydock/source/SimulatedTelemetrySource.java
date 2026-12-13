package io.github.francispucp.telemetrydock.source;

import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

import io.github.francispucp.telemetrydock.config.TelemetryDockProperties;
import io.github.francispucp.telemetrydock.ingest.TelemetryIngestService;
import io.github.francispucp.telemetrydock.protocol.TelemetryParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

/**
 * Generates fake packets of a small rocket/CubeSat flight, so TelemetryDock can be
 * tried without any hardware. Active by default ({@code telemetrydock.source=simulator}).
 */
@Component
@ConditionalOnProperty(name = "telemetrydock.source", havingValue = "simulator", matchIfMissing = true)
public class SimulatedTelemetrySource implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(SimulatedTelemetrySource.class);

    private final TelemetryIngestService ingest;
    private final long intervalMs;

    private ScheduledExecutorService executor;
    private long sequence;
    private volatile boolean running;

    public SimulatedTelemetrySource(TelemetryIngestService ingest, TelemetryDockProperties properties) {
        this.ingest = ingest;
        this.intervalMs = Math.max(10, properties.simulator().intervalMs());
    }

    @Override
    public synchronized void start() {
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "telemetrydock-simulator");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(this::emit, 0, intervalMs, TimeUnit.MILLISECONDS);
        running = true;
        log.info("Simulator started: one packet every {} ms", intervalMs);
    }

    @Override
    public synchronized void stop() {
        if (executor != null) {
            executor.shutdownNow();
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    String nextLine() {
        long seq = sequence++;
        double t = seq * intervalMs / 1000.0;
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        // climb for 60 s, then descend under parachute
        double alt = t < 60 ? 0.5 * 2.0 * t * t : Math.max(0, 3600 - (t - 60) * 8);
        String body = String.format(Locale.ROOT,
                "TD,%d,ax=%.3f,ay=%.3f,az=%.3f,alt=%.1f,temp=%.1f",
                seq,
                rnd.nextGaussian() * 0.05,
                rnd.nextGaussian() * 0.05,
                9.81 + rnd.nextGaussian() * 0.1,
                alt,
                24.0 - alt * 0.0065 + rnd.nextGaussian() * 0.2);
        return body + "*" + TelemetryParser.checksum(body);
    }

    private void emit() {
        try {
            ingest.ingest(nextLine());
        } catch (RuntimeException e) {
            log.error("simulator failed to emit a packet", e);
        }
    }
}
