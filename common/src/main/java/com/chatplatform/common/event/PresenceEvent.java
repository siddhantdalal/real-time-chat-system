package com.chatplatform.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresenceEvent {

    public enum Type {
        USER_ONLINE,
        USER_OFFLINE,
        USER_TYPING
    }

    private Type eventType;
    private UUID userId;
    private UUID conversationId;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
