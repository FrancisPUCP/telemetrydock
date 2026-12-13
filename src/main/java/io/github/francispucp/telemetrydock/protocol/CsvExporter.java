package io.github.francispucp.telemetrydock.protocol;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Writes packets as CSV: received_at, sequence, then one column per field.
 * Columns are the union of all field names, in the order they first appear;
 * a packet without a field leaves that cell empty.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static String toCsv(List<TelemetryPacket> packets) {
        Set<String> columns = new LinkedHashSet<>();
        for (TelemetryPacket packet : packets) {
            columns.addAll(packet.fields().keySet());
        }

        StringBuilder csv = new StringBuilder("received_at,sequence");
        for (String column : columns) {
            csv.append(',').append(column);
        }
        csv.append('\n');

        for (TelemetryPacket packet : packets) {
            csv.append(packet.receivedAt()).append(',').append(packet.sequence());
            for (String column : columns) {
                csv.append(',');
                Double value = packet.fields().get(column);
                if (value != null) {
                    csv.append(value);
                }
            }
            csv.append('\n');
        }
        return csv.toString();
    }
}
