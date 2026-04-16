package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.SendMessageRequest;
import com.chatplatform.chatservice.entity.Conversation;
import com.chatplatform.chatservice.entity.ConversationParticipant;
import com.chatplatform.chatservice.entity.ConversationType;
import com.chatplatform.chatservice.entity.Message;
import com.chatplatform.chatservice.mapper.MessageMapper;
import com.chatplatform.chatservice.repository.ConversationParticipantRepository;
import com.chatplatform.chatservice.repository.ConversationRepository;
import com.chatplatform.chatservice.repository.MessageRepository;
import com.chatplatform.common.dto.MessageDto;
import com.chatplatform.common.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ConversationParticipantRepository participantRepository;

    @Mock
    private MessageMapper messageMapper;

    @Mock
    private KafkaProducerService kafkaProducerService;

    @InjectMocks
    private MessageServiceImpl messageService;

    private UUID conversationId;
    private UUID senderId;
    private Conversation conversation;

    @BeforeEach
    void setUp() {
        conversationId = UUID.randomUUID();
        senderId = UUID.randomUUID();
        conversation = Conversation.builder()
                .id(conversationId)
                .type(ConversationType.DIRECT)
                .build();
    }

    @Test
    void sendMessage_Success() {
        SendMessageRequest request = new SendMessageRequest(conversationId, "Hello!", "TEXT");

        Message savedMessage = Message.builder()
                .id(UUID.randomUUID())
                .conversationId(conversationId)
                .senderId(senderId)
                .senderName("Test User")
                .content("Hello!")
                .build();

        MessageDto expectedDto = MessageDto.builder()
                .id(savedMessage.getId())
                .conversationId(conversationId)
                .content("Hello!")
                .build();

        when(participantRepository.existsByConversationIdAndUserId(conversationId, senderId)).thenReturn(true);
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
        when(conversationRepository.save(any(Conversation.class))).thenReturn(conversation);
        when(messageMapper.toDto(savedMessage)).thenReturn(expectedDto);

        MessageDto result = messageService.sendMessage(request, senderId, "Test User");

        assertNotNull(result);
        assertEquals("Hello!", result.getContent());
        verify(kafkaProducerService).sendChatEvent(any());
    }

    @Test
    void sendMessage_NotParticipant_ThrowsException() {
        SendMessageRequest request = new SendMessageRequest(conversationId, "Hello!", "TEXT");
        when(participantRepository.existsByConversationIdAndUserId(conversationId, senderId)).thenReturn(false);

        assertThrows(BadRequestException.class, () ->
                messageService.sendMessage(request, senderId, "Test User"));
    }

    @Test
    void getMessages_WithoutCursor() {
        Message message = Message.builder()
                .id(UUID.randomUUID())
                .conversationId(conversationId)
                .content("Test message")
                .build();

        MessageDto dto = MessageDto.builder()
                .id(message.getId())
                .content("Test message")
                .build();

        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(conversationId), any(PageRequest.class)))
                .thenReturn(List.of(message));
        when(messageMapper.toDto(message)).thenReturn(dto);

        List<MessageDto> result = messageService.getMessages(conversationId, null, 50);

        assertEquals(1, result.size());
        assertEquals("Test message", result.get(0).getContent());
    }

    @Test
    void getMessages_WithCursor() {
        Instant cursor = Instant.now();
        Message message = Message.builder()
                .id(UUID.randomUUID())
                .conversationId(conversationId)
                .content("Older message")
                .build();

        MessageDto dto = MessageDto.builder()
                .id(message.getId())
                .content("Older message")
                .build();

        when(messageRepository.findByConversationIdBeforeCursor(eq(conversationId), eq(cursor), any(PageRequest.class)))
                .thenReturn(List.of(message));
        when(messageMapper.toDto(message)).thenReturn(dto);

        List<MessageDto> result = messageService.getMessages(conversationId, cursor, 50);

        assertEquals(1, result.size());
    }

    @Test
    void markAsRead_Success() {
        ConversationParticipant participant = ConversationParticipant.builder()
                .id(UUID.randomUUID())
                .conversationId(conversationId)
                .userId(senderId)
                .build();

        when(participantRepository.findByConversationIdAndUserId(conversationId, senderId))
                .thenReturn(Optional.of(participant));

        messageService.markAsRead(conversationId, senderId);

        assertNotNull(participant.getLastReadAt());
        verify(participantRepository).save(participant);
    }
}
