package com.chatplatform.chatservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypingNotification {
    private UUID conversationId;
    private UUID userId;
    private String userName;
    private boolean typing;
}
