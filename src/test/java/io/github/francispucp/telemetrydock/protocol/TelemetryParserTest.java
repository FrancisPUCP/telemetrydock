package io.github.francispucp.telemetrydock.protocol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class TelemetryParserTest {

    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");
    private final TelemetryParser parser = new TelemetryParser(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void parsesValidPacket() throws Exception {
        Optional<TelemetryPacket> packet = parser.parse("TD,42,ax=0.02,az=9.81,alt=152.3\r\n");

        assertThat(packet).isPresent();
        assertThat(packet.get().sequence()).isEqualTo(42);
        assertThat(packet.get().receivedAt()).isEqualTo(NOW);
        assertThat(packet.get().fields())
                .containsEntry("ax", 0.02)
                .containsEntry("az", 9.81)
                .containsEntry("alt", 152.3);
    }

    @Test
    void acceptsCorrectChecksum() throws Exception {
        String body = "TD,7,alt=10.5";
        String line = body + "*" + TelemetryParser.checksum(body);

        assertThat(parser.parse(line)).isPresent();
    }

    @Test
    void rejectsWrongChecksum() {
        assertThatThrownBy(() -> parser.parse("TD,7,alt=10.5*00"))
                .isInstanceOf(TelemetryParseException.class)
                .hasMessageContaining("checksum");
    }

    @Test
    void ignoresLinesThatAreNotPackets() throws Exception {
        assertThat(parser.parse("Booting ESP32...")).isEmpty();
        assertThat(parser.parse("")).isEmpty();
        assertThat(parser.parse(null)).isEmpty();
    }

    @Test
    void rejectsMalformedPackets() {
        assertThatThrownBy(() -> parser.parse("TD,abc,alt=1")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1,alt")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1,alt=high")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1,Alt=1")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1,alt=1,alt=2")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,1,alt=NaN")).isInstanceOf(TelemetryParseException.class);
        assertThatThrownBy(() -> parser.parse("TD,-1,alt=1")).isInstanceOf(TelemetryParseException.class);
    }
}
