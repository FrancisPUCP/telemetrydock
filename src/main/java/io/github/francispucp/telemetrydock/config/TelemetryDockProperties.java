package io.github.francispucp.telemetrydock.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Settings under the {@code telemetrydock.*} prefix in application.properties.
 *
 * @param source     where telemetry comes from: {@code simulator} (default) or {@code serial}
 * @param serial     serial port settings, used when source is {@code serial}
 * @param simulator  simulator settings, used when source is {@code simulator}
 * @param bufferSize how many packets are kept in memory
 */
@ConfigurationProperties("telemetrydock")
public record TelemetryDockProperties(
        @DefaultValue("simulator") SourceType source,
        @DefaultValue Serial serial,
        @DefaultValue Simulator simulator,
        @DefaultValue("1000") int bufferSize) {

    public enum SourceType { SERIAL, SIMULATOR }

    /**
     * @param port     device path, e.g. /dev/ttyUSB0, /dev/ttyACM0 or COM3
     * @param baudRate must match Serial.begin(...) on the board
     */
    public record Serial(
            @DefaultValue("/dev/ttyUSB0") String port,
            @DefaultValue("115200") int baudRate) {
    }

    /**
     * @param intervalMs time between simulated packets
     */
    public record Simulator(@DefaultValue("1000") long intervalMs) {
    }
}
