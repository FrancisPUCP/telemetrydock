package io.github.francispucp.telemetrydock.protocol;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CsvExporterTest {

    @Test
    void writesUnionOfColumnsAndLeavesMissingCellsEmpty() {
        Map<String, Double> first = new LinkedHashMap<>();
        first.put("alt", 10.0);
        first.put("az", 9.81);
        Map<String, Double> second = new LinkedHashMap<>();
        second.put("alt", 12.5);
        second.put("temp", 23.1);

        String csv = CsvExporter.toCsv(List.of(
                new TelemetryPacket(1, Instant.parse("2026-12-13T12:00:00Z"), first),
                new TelemetryPacket(2, Instant.parse("2026-12-13T12:00:01Z"), second)));

        assertThat(csv).isEqualTo("""
                received_at,sequence,alt,az,temp
                2026-12-13T12:00:00Z,1,10.0,9.81,
                2026-12-13T12:00:01Z,2,12.5,,23.1
                """);
    }

    @Test
    void fieldCodecRoundTrips() {
        Map<String, Double> fields = new LinkedHashMap<>();
        fields.put("alt", 152.3);
        fields.put("batt_v", 3.7);

        assertThat(FieldCodec.decode(FieldCodec.encode(fields))).containsExactlyEntriesOf(fields);
    }
}
