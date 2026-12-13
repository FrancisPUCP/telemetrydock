package io.github.francispucp.telemetrydock.protocol;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Parses lines in the TelemetryDock Line Protocol v1 (see docs/PROTOCOL.md):
 *
 * <pre>TD,&lt;seq&gt;,&lt;key&gt;=&lt;value&gt;[,&lt;key&gt;=&lt;value&gt;...][*&lt;checksum&gt;]</pre>
 *
 * Lines that do not start with {@code TD,} are not packets (debug prints, boot
 * messages) and are ignored by returning an empty Optional.
 */
public class TelemetryParser {

    public static final String PREFIX = "TD,";
    public static final int MAX_FIELDS = 32;

    private static final Pattern KEY = Pattern.compile("[a-z][a-z0-9_]{0,31}");

    private final Clock clock;

    public TelemetryParser() {
        this(Clock.systemUTC());
    }

    public TelemetryParser(Clock clock) {
        this.clock = clock;
    }

    public Optional<TelemetryPacket> parse(String rawLine) throws TelemetryParseException {
        if (rawLine == null) {
            return Optional.empty();
        }
        String line = rawLine.strip();
        if (!line.startsWith(PREFIX)) {
            return Optional.empty();
        }

        String body = line;
        int star = line.lastIndexOf('*');
        if (star >= 0) {
            body = line.substring(0, star);
            verifyChecksum(body, line.substring(star + 1));
        }

        String[] parts = body.split(",", -1);
        if (parts.length < 3) {
            throw new TelemetryParseException("packet has no fields: " + line);
        }
        if (parts.length - 2 > MAX_FIELDS) {
            throw new TelemetryParseException("too many fields (max " + MAX_FIELDS + ")");
        }

        long sequence = parseSequence(parts[1]);

        Map<String, Double> fields = new LinkedHashMap<>();
        for (int i = 2; i < parts.length; i++) {
            String pair = parts[i];
            int eq = pair.indexOf('=');
            if (eq <= 0 || eq == pair.length() - 1) {
                throw new TelemetryParseException("expected key=value, got '" + pair + "'");
            }
            String key = pair.substring(0, eq);
            if (!KEY.matcher(key).matches()) {
                throw new TelemetryParseException("invalid key '" + key + "'");
            }
            if (fields.containsKey(key)) {
                throw new TelemetryParseException("duplicate key '" + key + "'");
            }
            fields.put(key, parseValue(key, pair.substring(eq + 1)));
        }

        return Optional.of(new TelemetryPacket(sequence, clock.instant(), fields));
    }

    /** XOR of every character before the '*', as two hex digits. */
    public static String checksum(String body) {
        int sum = 0;
        for (int i = 0; i < body.length(); i++) {
            sum ^= body.charAt(i);
        }
        return String.format("%02X", sum & 0xFF);
    }

    private static void verifyChecksum(String body, String given) throws TelemetryParseException {
        if (!given.matches("[0-9A-Fa-f]{2}")) {
            throw new TelemetryParseException("checksum must be two hex digits, got '" + given + "'");
        }
        String expected = checksum(body);
        if (!expected.equalsIgnoreCase(given)) {
            throw new TelemetryParseException("checksum mismatch: expected " + expected + ", got " + given);
        }
    }

    private static long parseSequence(String text) throws TelemetryParseException {
        try {
            long seq = Long.parseLong(text);
            if (seq < 0) {
                throw new TelemetryParseException("sequence must be >= 0, got " + seq);
            }
            return seq;
        } catch (NumberFormatException e) {
            throw new TelemetryParseException("sequence is not a number: '" + text + "'");
        }
    }

    private static double parseValue(String key, String text) throws TelemetryParseException {
        try {
            double value = Double.parseDouble(text);
            if (!Double.isFinite(value)) {
                throw new TelemetryParseException("value of '" + key + "' is not finite");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new TelemetryParseException("value of '" + key + "' is not a number: '" + text + "'");
        }
    }
}
