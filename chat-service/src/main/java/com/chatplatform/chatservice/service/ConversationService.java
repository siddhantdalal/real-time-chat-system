package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.CreateConversationRequest;
import com.chatplatform.common.dto.ConversationDto;

import java.util.List;
import java.util.UUID;

public interface ConversationService {

    ConversationDto createConversation(CreateConversationRequest request, UUID currentUserId);

    List<ConversationDto> getConversationsByUserId(UUID userId);

    ConversationDto getConversationById(UUID conversationId, UUID userId);

    ConversationDto getOrCreateDirectConversation(UUID userId1, UUID userId2);
}
