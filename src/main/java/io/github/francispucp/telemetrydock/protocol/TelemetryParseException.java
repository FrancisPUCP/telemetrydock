package io.github.francispucp.telemetrydock.protocol;

/** Thrown when a line looks like a TelemetryDock packet but is malformed. */
public class TelemetryParseException extends Exception {

    public TelemetryParseException(String message) {
        super(message);
    }
}
