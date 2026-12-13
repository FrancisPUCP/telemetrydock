package io.github.francispucp.telemetrydock.protocol;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Stores a packet's fields in one text column as {@code alt=152.3,az=9.81}.
 * Same syntax as the wire protocol, so every database (SQLite, MySQL, PostgreSQL)
 * can hold any set of sensors without schema changes.
 */
public final class FieldCodec {

    private FieldCodec() {
    }

    public static String encode(Map<String, Double> fields) {
        StringJoiner joiner = new StringJoiner(",");
        fields.forEach((key, value) -> joiner.add(key + "=" + value));
        return joiner.toString();
    }

    public static Map<String, Double> decode(String text) {
        Map<String, Double> fields = new LinkedHashMap<>();
        if (text == null || text.isBlank()) {
            return fields;
        }
        for (String pair : text.split(",")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                fields.put(pair.substring(0, eq), Double.parseDouble(pair.substring(eq + 1)));
            }
        }
        return Collections.unmodifiableMap(fields);
    }
}
