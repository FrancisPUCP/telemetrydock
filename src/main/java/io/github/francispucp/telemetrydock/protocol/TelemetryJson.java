package io.github.francispucp.telemetrydock.protocol;

import java.util.Map;

/**
 * Turns a packet into the same JSON the REST API returns.
 * Hand-written on purpose: keys are already validated by the parser
 * ([a-z0-9_]) and values are finite numbers, so no escaping is needed.
 */
public final class TelemetryJson {

    private TelemetryJson() {
    }

    public static String toJson(TelemetryPacket packet) {
        StringBuilder json = new StringBuilder(64 + packet.fields().size() * 16)
                .append("{\"sequence\":").append(packet.sequence())
                .append(",\"receivedAt\":\"").append(packet.receivedAt()).append('"')
                .append(",\"fields\":{");
        boolean first = true;
        for (Map.Entry<String, Double> field : packet.fields().entrySet()) {
            if (!first) {
                json.append(',');
            }
            json.append('"').append(field.getKey()).append("\":").append(field.getValue());
            first = false;
        }
        return json.append("}}").toString();
    }
}
