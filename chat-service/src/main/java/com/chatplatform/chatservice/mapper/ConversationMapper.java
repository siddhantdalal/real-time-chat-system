package com.chatplatform.chatservice.mapper;

import com.chatplatform.chatservice.entity.Conversation;
import com.chatplatform.common.dto.ConversationDto;
import com.chatplatform.common.dto.MessageDto;
import com.chatplatform.common.dto.UserDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConversationMapper {

    public ConversationDto toDto(Conversation conversation, List<UserDto> participants,
                                  MessageDto lastMessage, int unreadCount) {
        return ConversationDto.builder()
                .id(conversation.getId())
                .name(conversation.getName())
                .type(conversation.getType().name())
                .participants(participants)
                .lastMessage(lastMessage)
                .unreadCount(unreadCount)
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }
}
