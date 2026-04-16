package com.chatplatform.chatservice.service;

import com.chatplatform.common.constants.KafkaConstants;
import com.chatplatform.common.dto.MessageDto;
import com.chatplatform.common.event.ChatEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = KafkaConstants.CHAT_EVENTS_TOPIC, groupId = KafkaConstants.CHAT_GROUP)
    public void consumeChatEvent(ChatEvent event) {
        if (event.getEventType() == ChatEvent.Type.MESSAGE_SENT) {
            MessageDto message = event.getMessage();
            String destination = "/topic/conversation." + message.getConversationId();
            messagingTemplate.convertAndSend(destination, message);
            log.debug("Broadcast message to {}", destination);
        }
    }
}
