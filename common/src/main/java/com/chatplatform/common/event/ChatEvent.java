package com.chatplatform.common.event;

import com.chatplatform.common.dto.MessageDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatEvent {

    public enum Type {
        MESSAGE_SENT,
        MESSAGE_READ,
        CONVERSATION_CREATED
    }

    private Type eventType;
    private MessageDto message;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
