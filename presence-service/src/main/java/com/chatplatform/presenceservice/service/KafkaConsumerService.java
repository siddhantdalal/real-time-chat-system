package com.chatplatform.presenceservice.service;

import com.chatplatform.common.constants.KafkaConstants;
import com.chatplatform.common.event.PresenceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final PresenceService presenceService;

    @KafkaListener(topics = KafkaConstants.PRESENCE_EVENTS_TOPIC, groupId = KafkaConstants.PRESENCE_GROUP)
    public void consumePresenceEvent(PresenceEvent event) {
        switch (event.getEventType()) {
            case USER_ONLINE -> presenceService.setOnline(event.getUserId());
            case USER_OFFLINE -> presenceService.setOffline(event.getUserId());
            default -> log.debug("Ignoring presence event type: {}", event.getEventType());
        }
    }
}
