package com.chatplatform.chatservice.mapper;

import com.chatplatform.chatservice.entity.Message;
import com.chatplatform.common.dto.MessageDto;
import org.springframework.stereotype.Component;

@Component
public class MessageMapper {

    public MessageDto toDto(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .content(message.getContent())
                .type(message.getType().name())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
