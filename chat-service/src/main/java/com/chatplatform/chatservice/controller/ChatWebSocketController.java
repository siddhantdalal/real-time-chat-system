package com.chatplatform.chatservice.controller;

import com.chatplatform.chatservice.config.WebSocketAuthInterceptor.StompPrincipal;
import com.chatplatform.chatservice.dto.SendMessageRequest;
import com.chatplatform.chatservice.dto.TypingNotification;
import com.chatplatform.chatservice.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request, Principal principal) {
        StompPrincipal user = (StompPrincipal) principal;
        messageService.sendMessage(request, user.userId(), user.email());
    }

    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingNotification notification, Principal principal) {
        StompPrincipal user = (StompPrincipal) principal;
        notification.setUserId(user.userId());
        String destination = "/topic/conversation." + notification.getConversationId() + ".typing";
        messagingTemplate.convertAndSend(destination, notification);
    }

    @MessageMapping("/chat.read")
    public void handleRead(@Payload SendMessageRequest request, Principal principal) {
        StompPrincipal user = (StompPrincipal) principal;
        messageService.markAsRead(request.getConversationId(), user.userId());
    }
}
