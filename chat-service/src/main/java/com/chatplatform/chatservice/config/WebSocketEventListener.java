package com.chatplatform.chatservice.config;

import com.chatplatform.chatservice.service.KafkaProducerService;
import com.chatplatform.common.event.PresenceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final KafkaProducerService kafkaProducerService;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();

        if (user != null) {
            UUID userId = UUID.fromString(user.getName());
            PresenceEvent presenceEvent = PresenceEvent.builder()
                    .eventType(PresenceEvent.Type.USER_ONLINE)
                    .userId(userId)
                    .build();
            kafkaProducerService.sendPresenceEvent(presenceEvent);
            log.info("User connected: {}", userId);
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();

        if (user != null) {
            UUID userId = UUID.fromString(user.getName());
            PresenceEvent presenceEvent = PresenceEvent.builder()
                    .eventType(PresenceEvent.Type.USER_OFFLINE)
                    .userId(userId)
                    .build();
            kafkaProducerService.sendPresenceEvent(presenceEvent);
            log.info("User disconnected: {}", userId);
        }
    }
}
