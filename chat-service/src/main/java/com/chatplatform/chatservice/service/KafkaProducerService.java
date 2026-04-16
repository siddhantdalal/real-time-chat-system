package com.chatplatform.chatservice.service;

import com.chatplatform.common.constants.KafkaConstants;
import com.chatplatform.common.event.ChatEvent;
import com.chatplatform.common.event.PresenceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendChatEvent(ChatEvent event) {
        kafkaTemplate.send(KafkaConstants.CHAT_EVENTS_TOPIC, event);
        log.debug("Published chat event: {}", event.getEventType());
    }

    public void sendPresenceEvent(PresenceEvent event) {
        kafkaTemplate.send(KafkaConstants.PRESENCE_EVENTS_TOPIC, event);
        log.debug("Published presence event: {} for user {}", event.getEventType(), event.getUserId());
    }
}
