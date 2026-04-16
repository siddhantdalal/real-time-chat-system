package com.chatplatform.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Value("${services.auth-service.url}")
    private String authServiceUrl;

    @Value("${services.chat-service.url}")
    private String chatServiceUrl;

    @Value("${services.presence-service.url}")
    private String presenceServiceUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r.path("/api/auth/**")
                        .uri(authServiceUrl))
                .route("user-service", r -> r.path("/api/users/**")
                        .uri(authServiceUrl))
                .route("conversation-service", r -> r.path("/api/conversations/**")
                        .uri(chatServiceUrl))
                .route("message-service", r -> r.path("/api/messages/**")
                        .uri(chatServiceUrl))
                .route("websocket-service", r -> r.path("/ws/**")
                        .uri(chatServiceUrl.replace("http", "ws")))
                .route("presence-service", r -> r.path("/api/presence/**")
                        .uri(presenceServiceUrl))
                .build();
    }
}
