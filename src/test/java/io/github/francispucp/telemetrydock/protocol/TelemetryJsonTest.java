package io.github.francispucp.telemetrydock.protocol;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TelemetryJsonTest {

    @Test
    void serializesPacketKeepingFieldOrder() {
        Map<String, Double> fields = new LinkedHashMap<>();
        fields.put("alt", 152.3);
        fields.put("az", 9.81);
        TelemetryPacket packet = new TelemetryPacket(7, Instant.parse("2026-12-13T12:00:00Z"), fields);

        assertThat(TelemetryJson.toJson(packet)).isEqualTo(
                "{\"sequence\":7,\"receivedAt\":\"2026-12-13T12:00:00Z\",\"fields\":{\"alt\":152.3,\"az\":9.81}}");
    }
}
