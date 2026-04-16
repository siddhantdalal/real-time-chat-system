package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.SendMessageRequest;
import com.chatplatform.common.dto.MessageDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MessageService {

    MessageDto sendMessage(SendMessageRequest request, UUID senderId, String senderName);

    List<MessageDto> getMessages(UUID conversationId, Instant cursor, int limit);

    void markAsRead(UUID conversationId, UUID userId);
}
