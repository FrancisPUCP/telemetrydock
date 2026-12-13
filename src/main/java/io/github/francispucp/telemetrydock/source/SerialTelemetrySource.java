package io.github.francispucp.telemetrydock.source;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.fazecast.jSerialComm.SerialPort;
import io.github.francispucp.telemetrydock.config.TelemetryDockProperties;
import io.github.francispucp.telemetrydock.ingest.TelemetryIngestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

/**
 * Reads lines from a real serial port (ESP32, Arduino, radio module...).
 * Reconnects automatically if the board is unplugged.
 * Enable with {@code telemetrydock.source=serial}.
 */
@Component
@ConditionalOnProperty(name = "telemetrydock.source", havingValue = "serial")
public class SerialTelemetrySource implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(SerialTelemetrySource.class);
    private static final long RECONNECT_DELAY_MS = 2000;

    private final TelemetryIngestService ingest;
    private final String portName;
    private final int baudRate;

    private Thread reader;
    private volatile boolean running;
    private volatile SerialPort port;

    public SerialTelemetrySource(TelemetryIngestService ingest, TelemetryDockProperties properties) {
        this.ingest = ingest;
        this.portName = properties.serial().port();
        this.baudRate = properties.serial().baudRate();
    }

    @Override
    public synchronized void start() {
        running = true;
        reader = new Thread(this::readLoop, "telemetrydock-serial");
        reader.setDaemon(true);
        reader.start();
    }

    @Override
    public synchronized void stop() {
        running = false;
        SerialPort current = port;
        if (current != null) {
            current.closePort();
        }
        if (reader != null) {
            reader.interrupt();
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    private void readLoop() {
        while (running) {
            SerialPort serial = SerialPort.getCommPort(portName);
            serial.setBaudRate(baudRate);
            serial.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0);

            if (!serial.openPort()) {
                log.warn("Cannot open serial port {} (is the board plugged in? are you in the 'dialout' group?). Retrying in {} s",
                        portName, RECONNECT_DELAY_MS / 1000);
                sleepBeforeRetry();
                continue;
            }

            port = serial;
            log.info("Listening on {} at {} baud", portName, baudRate);
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(serial.getInputStream(), StandardCharsets.US_ASCII))) {
                String line;
                while (running && (line = in.readLine()) != null) {
                    ingest.ingest(line);
                }
            } catch (IOException | RuntimeException e) {
                if (running) {
                    log.warn("Lost connection to {}: {}", portName, e.getMessage());
                }
            } finally {
                serial.closePort();
                port = null;
            }
            sleepBeforeRetry();
        }
    }

    private void sleepBeforeRetry() {
        if (!running) {
            return;
        }
        try {
            Thread.sleep(RECONNECT_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
