package io.github.francispucp.telemetrydock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole application against an in-memory database,
 * so running the tests never touches your real telemetrydock.db.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite:file:telemetrydock-test?mode=memory&cache=shared",
        "telemetrydock.source=simulator"
})
class TelemetryDockApplicationTests {

    @Test
    void contextLoads() {
    }
}
