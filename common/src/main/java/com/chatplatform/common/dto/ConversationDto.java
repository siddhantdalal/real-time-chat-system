package com.chatplatform.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDto {
    private UUID id;
    private String name;
    private String type;
    private List<UserDto> participants;
    private MessageDto lastMessage;
    private int unreadCount;
    private Instant updatedAt;
}
