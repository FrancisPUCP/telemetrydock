CREATE TABLE IF NOT EXISTS telemetry_packets (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    received_at BIGINT NOT NULL,
    seq         BIGINT NOT NULL,
    fields      TEXT   NOT NULL,
    INDEX idx_telemetry_received_at (received_at)
);
