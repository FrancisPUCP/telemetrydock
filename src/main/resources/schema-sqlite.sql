CREATE TABLE IF NOT EXISTS telemetry_packets (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    received_at BIGINT  NOT NULL,
    seq         BIGINT  NOT NULL,
    fields      TEXT    NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_telemetry_received_at ON telemetry_packets (received_at);
