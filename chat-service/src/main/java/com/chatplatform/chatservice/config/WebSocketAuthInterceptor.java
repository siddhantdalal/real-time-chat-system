package com.chatplatform.chatservice.config;

import com.chatplatform.common.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> tokenHeaders = accessor.getNativeHeader("Authorization");
            String token = null;

            if (tokenHeaders != null && !tokenHeaders.isEmpty()) {
                String authHeader = tokenHeaders.get(0);
                if (authHeader.startsWith("Bearer ")) {
                    token = authHeader.substring(7);
                }
            }

            if (token == null) {
                String query = accessor.getFirstNativeHeader("token");
                if (query != null) {
                    token = query;
                }
            }

            if (token != null && jwtUtil.validateToken(token)) {
                String email = jwtUtil.getEmailFromToken(token);
                UUID userId = jwtUtil.getIdFromToken(token);
                accessor.setUser(new StompPrincipal(userId, email));
                log.info("WebSocket user authenticated: {}", email);
            } else {
                log.warn("WebSocket authentication failed");
            }
        }

        return message;
    }

    public record StompPrincipal(UUID userId, String email) implements Principal {
        @Override
        public String getName() {
            return userId.toString();
        }
    }
}
