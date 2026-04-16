package com.chatplatform.chatservice.service;

import com.chatplatform.chatservice.dto.CreateConversationRequest;
import com.chatplatform.chatservice.entity.Conversation;
import com.chatplatform.chatservice.entity.ConversationType;
import com.chatplatform.chatservice.mapper.ConversationMapper;
import com.chatplatform.chatservice.mapper.MessageMapper;
import com.chatplatform.chatservice.repository.ConversationParticipantRepository;
import com.chatplatform.chatservice.repository.ConversationRepository;
import com.chatplatform.chatservice.repository.MessageRepository;
import com.chatplatform.common.dto.ConversationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationServiceImplTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ConversationParticipantRepository participantRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationMapper conversationMapper;

    @Mock
    private MessageMapper messageMapper;

    @InjectMocks
    private ConversationServiceImpl conversationService;

    private UUID userId1;
    private UUID userId2;

    @BeforeEach
    void setUp() {
        userId1 = UUID.randomUUID();
        userId2 = UUID.randomUUID();
    }

    @Test
    void createConversation_DirectMessage() {
        CreateConversationRequest request = new CreateConversationRequest(List.of(userId2), null);

        Conversation savedConversation = Conversation.builder()
                .id(UUID.randomUUID())
                .type(ConversationType.DIRECT)
                .build();

        ConversationDto expectedDto = ConversationDto.builder()
                .id(savedConversation.getId())
                .type("DIRECT")
                .build();

        when(conversationRepository.findDirectConversation(userId1, userId2))
                .thenReturn(Collections.emptyList());
        when(conversationRepository.save(any(Conversation.class))).thenReturn(savedConversation);
        when(participantRepository.save(any())).thenReturn(null);
        when(participantRepository.findByConversationId(savedConversation.getId()))
                .thenReturn(Collections.emptyList());
        when(messageRepository.findLastMessageByConversationId(savedConversation.getId()))
                .thenReturn(Optional.empty());
        when(conversationMapper.toDto(any(), any(), any(), anyInt())).thenReturn(expectedDto);

        ConversationDto result = conversationService.createConversation(request, userId1);

        assertNotNull(result);
        assertEquals("DIRECT", result.getType());
    }

    @Test
    void createConversation_PreventsDuplicateDM() {
        CreateConversationRequest request = new CreateConversationRequest(List.of(userId2), null);

        Conversation existingConversation = Conversation.builder()
                .id(UUID.randomUUID())
                .type(ConversationType.DIRECT)
                .build();

        ConversationDto expectedDto = ConversationDto.builder()
                .id(existingConversation.getId())
                .type("DIRECT")
                .build();

        when(conversationRepository.findDirectConversation(userId1, userId2))
                .thenReturn(List.of(existingConversation));
        when(participantRepository.findByConversationId(existingConversation.getId()))
                .thenReturn(Collections.emptyList());
        when(messageRepository.findLastMessageByConversationId(existingConversation.getId()))
                .thenReturn(Optional.empty());
        when(conversationMapper.toDto(any(), any(), any(), anyInt())).thenReturn(expectedDto);

        ConversationDto result = conversationService.createConversation(request, userId1);

        assertNotNull(result);
        verify(conversationRepository, never()).save(any());
    }

    @Test
    void createConversation_GroupChat() {
        UUID userId3 = UUID.randomUUID();
        CreateConversationRequest request = new CreateConversationRequest(
                List.of(userId2, userId3), "Team Chat");

        Conversation savedConversation = Conversation.builder()
                .id(UUID.randomUUID())
                .name("Team Chat")
                .type(ConversationType.GROUP)
                .build();

        ConversationDto expectedDto = ConversationDto.builder()
                .id(savedConversation.getId())
                .name("Team Chat")
                .type("GROUP")
                .build();

        when(conversationRepository.save(any(Conversation.class))).thenReturn(savedConversation);
        when(participantRepository.save(any())).thenReturn(null);
        when(participantRepository.findByConversationId(savedConversation.getId()))
                .thenReturn(Collections.emptyList());
        when(messageRepository.findLastMessageByConversationId(savedConversation.getId()))
                .thenReturn(Optional.empty());
        when(conversationMapper.toDto(any(), any(), any(), anyInt())).thenReturn(expectedDto);

        ConversationDto result = conversationService.createConversation(request, userId1);

        assertNotNull(result);
        assertEquals("GROUP", result.getType());
        assertEquals("Team Chat", result.getName());
    }

    @Test
    void getConversationsByUserId() {
        Conversation conversation = Conversation.builder()
                .id(UUID.randomUUID())
                .type(ConversationType.DIRECT)
                .build();

        ConversationDto dto = ConversationDto.builder()
                .id(conversation.getId())
                .type("DIRECT")
                .build();

        when(conversationRepository.findConversationsByUserId(userId1))
                .thenReturn(List.of(conversation));
        when(participantRepository.findByConversationId(conversation.getId()))
                .thenReturn(Collections.emptyList());
        when(messageRepository.findLastMessageByConversationId(conversation.getId()))
                .thenReturn(Optional.empty());
        when(conversationMapper.toDto(any(), any(), any(), anyInt())).thenReturn(dto);

        List<ConversationDto> result = conversationService.getConversationsByUserId(userId1);

        assertEquals(1, result.size());
    }
}
