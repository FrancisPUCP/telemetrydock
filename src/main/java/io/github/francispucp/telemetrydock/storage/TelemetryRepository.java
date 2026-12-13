package io.github.francispucp.telemetrydock.storage;

import java.time.Instant;
import java.util.List;

import io.github.francispucp.telemetrydock.ingest.TelemetryListener;
import io.github.francispucp.telemetrydock.protocol.FieldCodec;
import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Saves every accepted packet to the database and reads them back for exports.
 * Plain SQL so the same code runs on SQLite, MySQL and PostgreSQL.
 */
@Repository
public class TelemetryRepository implements TelemetryListener {

    private final JdbcClient jdbc;

    public TelemetryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void onPacket(TelemetryPacket packet) {
        jdbc.sql("INSERT INTO telemetry_packets (received_at, seq, fields) VALUES (?, ?, ?)")
                .params(packet.receivedAt().toEpochMilli(), packet.sequence(), FieldCodec.encode(packet.fields()))
                .update();
    }

    /** Packets with {@code from <= receivedAt < to}, oldest first, at most {@code limit}. */
    public List<TelemetryPacket> findBetween(Instant from, Instant to, int limit) {
        return jdbc.sql("""
                        SELECT received_at, seq, fields
                        FROM telemetry_packets
                        WHERE received_at >= ? AND received_at < ?
                        ORDER BY received_at, seq
                        LIMIT ?""")
                .params(from.toEpochMilli(), to.toEpochMilli(), limit)
                .query((rs, rowNum) -> new TelemetryPacket(
                        rs.getLong("seq"),
                        Instant.ofEpochMilli(rs.getLong("received_at")),
                        FieldCodec.decode(rs.getString("fields"))))
                .list();
    }

    public long count() {
        return jdbc.sql("SELECT COUNT(*) FROM telemetry_packets").query(Long.class).single();
    }
}
