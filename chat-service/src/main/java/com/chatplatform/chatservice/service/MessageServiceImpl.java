package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.SendMessageRequest;
import com.chatplatform.chatservice.entity.Conversation;
import com.chatplatform.chatservice.entity.ConversationParticipant;
import com.chatplatform.chatservice.entity.Message;
import com.chatplatform.chatservice.entity.MessageType;
import com.chatplatform.chatservice.mapper.MessageMapper;
import com.chatplatform.chatservice.repository.ConversationParticipantRepository;
import com.chatplatform.chatservice.repository.ConversationRepository;
import com.chatplatform.chatservice.repository.MessageRepository;
import com.chatplatform.common.dto.MessageDto;
import com.chatplatform.common.event.ChatEvent;
import com.chatplatform.common.exception.BadRequestException;
import com.chatplatform.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageMapper messageMapper;
    private final KafkaProducerService kafkaProducerService;

    @Override
    @Transactional
    public MessageDto sendMessage(SendMessageRequest request, UUID senderId, String senderName) {
        UUID conversationId = request.getConversationId();

        if (!participantRepository.existsByConversationIdAndUserId(conversationId, senderId)) {
            throw new BadRequestException("You are not a participant in this conversation");
        }

        MessageType type = MessageType.TEXT;
        if (request.getType() != null) {
            try {
                type = MessageType.valueOf(request.getType());
            } catch (IllegalArgumentException e) {
                type = MessageType.TEXT;
            }
        }

        Message message = Message.builder()
                .conversationId(conversationId)
                .senderId(senderId)
                .senderName(senderName)
                .content(request.getContent())
                .type(type)
                .build();

        message = messageRepository.save(message);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation", "id", conversationId));
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);

        MessageDto messageDto = messageMapper.toDto(message);

        ChatEvent event = ChatEvent.builder()
                .eventType(ChatEvent.Type.MESSAGE_SENT)
                .message(messageDto)
                .build();
        kafkaProducerService.sendChatEvent(event);

        log.info("Message sent in conversation {} by user {}", conversationId, senderId);
        return messageDto;
    }

    @Override
    public List<MessageDto> getMessages(UUID conversationId, Instant cursor, int limit) {
        List<Message> messages;
        if (cursor != null) {
            messages = messageRepository.findByConversationIdBeforeCursor(
                    conversationId, cursor, PageRequest.of(0, limit));
        } else {
            messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(
                    conversationId, PageRequest.of(0, limit));
        }
        return messages.stream()
                .map(messageMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void markAsRead(UUID conversationId, UUID userId) {
        ConversationParticipant participant = participantRepository
                .findByConversationIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new BadRequestException("You are not a participant in this conversation"));

        participant.setLastReadAt(Instant.now());
        participantRepository.save(participant);

        log.info("Messages marked as read in conversation {} by user {}", conversationId, userId);
    }
}
