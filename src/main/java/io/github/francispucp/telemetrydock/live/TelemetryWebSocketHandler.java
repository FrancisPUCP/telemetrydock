package io.github.francispucp.telemetrydock.live;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.francispucp.telemetrydock.ingest.TelemetryListener;
import io.github.francispucp.telemetrydock.protocol.TelemetryJson;
import io.github.francispucp.telemetrydock.protocol.TelemetryPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Pushes every accepted packet, as JSON, to all clients connected to /ws/telemetry.
 */
@Component
public class TelemetryWebSocketHandler extends TextWebSocketHandler implements TelemetryListener {

    private static final Logger log = LoggerFactory.getLogger(TelemetryWebSocketHandler.class);
    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT = 256 * 1024;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // the decorator makes sending from the source thread safe and drops slow clients
        sessions.put(session.getId(),
                new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT));
        log.info("WebSocket client connected ({} total)", sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        log.info("WebSocket client disconnected ({} total)", sessions.size());
    }

    @Override
    public void onPacket(TelemetryPacket packet) {
        if (sessions.isEmpty()) {
            return;
        }
        TextMessage message = new TextMessage(TelemetryJson.toJson(packet));
        sessions.forEach((id, session) -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            } catch (IOException | RuntimeException e) {
                log.debug("dropping WebSocket client {}: {}", id, e.getMessage());
                sessions.remove(id);
            }
        });
    }

    public int clientCount() {
        return sessions.size();
    }
}
