package cn.cloudtuku.config;

import cn.cloudtuku.orchestrator.ItineraryGenerationOrchestrator;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final ItineraryGenerationOrchestrator orchestrator;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new GenerationProgressHandler(), "/ws/generation/{itineraryId}")
                .setAllowedOrigins("*");
    }

    class GenerationProgressHandler extends TextWebSocketHandler {

        private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

        @Override
        public void afterConnectionEstablished(WebSocketSession session) {
            String itineraryId = extractItineraryId(session);
            if (itineraryId != null) {
                sessions.put(itineraryId, session);
                // Start polling for status updates
                startPolling(Long.parseLong(itineraryId), session);
            }
        }

        private void startPolling(Long itineraryId, WebSocketSession session) {
            Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
                try {
                    if (!session.isOpen()) {
                        throw new RuntimeException("Session closed");
                    }
                    var status = orchestrator.getStatus(itineraryId);
                    if (status != null) {
                        session.sendMessage(new TextMessage(JSON.toJSONString(status)));
                        if ("COMPLETED".equals(status.getStatus())
                                || "FAILED".equals(status.getStatus())) {
                            session.close(CloseStatus.NORMAL);
                        }
                    }
                } catch (Exception e) {
                    try { session.close(); } catch (Exception ignored) {}
                }
            }, 0, 2, TimeUnit.SECONDS);
        }

        private String extractItineraryId(WebSocketSession session) {
            String path = session.getUri().getPath();
            String[] parts = path.split("/");
            return parts[parts.length - 1];
        }
    }
}
