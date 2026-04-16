package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.CreateConversationRequest;
import com.chatplatform.chatservice.entity.Conversation;
import com.chatplatform.chatservice.entity.ConversationParticipant;
import com.chatplatform.chatservice.entity.ConversationType;
import com.chatplatform.chatservice.entity.Message;
import com.chatplatform.chatservice.mapper.ConversationMapper;
import com.chatplatform.chatservice.mapper.MessageMapper;
import com.chatplatform.chatservice.repository.ConversationParticipantRepository;
import com.chatplatform.chatservice.repository.ConversationRepository;
import com.chatplatform.chatservice.repository.MessageRepository;
import com.chatplatform.common.dto.ConversationDto;
import com.chatplatform.common.dto.MessageDto;
import com.chatplatform.common.dto.UserDto;
import com.chatplatform.common.exception.BadRequestException;
import com.chatplatform.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;

    @Override
    @Transactional
    public ConversationDto createConversation(CreateConversationRequest request, UUID currentUserId) {
        List<UUID> participantIds = new ArrayList<>(request.getParticipantIds());
        if (!participantIds.contains(currentUserId)) {
            participantIds.add(currentUserId);
        }

        boolean isDirect = participantIds.size() == 2 && request.getName() == null;

        if (isDirect) {
            UUID otherId = participantIds.stream()
                    .filter(id -> !id.equals(currentUserId))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Cannot create conversation with yourself"));

            List<Conversation> existing = conversationRepository.findDirectConversation(currentUserId, otherId);
            if (!existing.isEmpty()) {
                return enrichConversation(existing.get(0), currentUserId);
            }
        }

        ConversationType type = isDirect ? ConversationType.DIRECT : ConversationType.GROUP;

        Conversation conversation = Conversation.builder()
                .name(request.getName())
                .type(type)
                .build();
        conversation = conversationRepository.save(conversation);

        for (UUID participantId : participantIds) {
            ConversationParticipant participant = ConversationParticipant.builder()
                    .conversationId(conversation.getId())
                    .userId(participantId)
                    .lastReadAt(Instant.now())
                    .build();
            participantRepository.save(participant);
        }

        return enrichConversation(conversation, currentUserId);
    }

    @Override
    public List<ConversationDto> getConversationsByUserId(UUID userId) {
        List<Conversation> conversations = conversationRepository.findConversationsByUserId(userId);
        return conversations.stream()
                .map(c -> enrichConversation(c, userId))
                .toList();
    }

    @Override
    public ConversationDto getConversationById(UUID conversationId, UUID userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, userId)) {
            throw new BadRequestException("You are not a participant in this conversation");
        }

        return enrichConversation(conversation, userId);
    }

    @Override
    @Transactional
    public ConversationDto getOrCreateDirectConversation(UUID userId1, UUID userId2) {
        List<Conversation> existing = conversationRepository.findDirectConversation(userId1, userId2);
        if (!existing.isEmpty()) {
            return enrichConversation(existing.get(0), userId1);
        }

        CreateConversationRequest request = new CreateConversationRequest();
        request.setParticipantIds(List.of(userId1, userId2));
        return createConversation(request, userId1);
    }

    private ConversationDto enrichConversation(Conversation conversation, UUID currentUserId) {
        List<ConversationParticipant> participants = participantRepository
                .findByConversationId(conversation.getId());

        List<UserDto> participantDtos = participants.stream()
                .map(p -> UserDto.builder()
                        .id(p.getUserId())
                        .build())
                .toList();

        MessageDto lastMessage = messageRepository
                .findLastMessageByConversationId(conversation.getId())
                .map(messageMapper::toDto)
                .orElse(null);

        int unreadCount = participants.stream()
                .filter(p -> p.getUserId().equals(currentUserId))
                .findFirst()
                .map(p -> {
                    Instant lastRead = p.getLastReadAt();
                    if (lastRead == null) {
                        lastRead = p.getJoinedAt();
                    }
                    return messageRepository.countUnreadMessages(conversation.getId(), lastRead);
                })
                .orElse(0);

        return conversationMapper.toDto(conversation, participantDtos, lastMessage, unreadCount);
    }
}
