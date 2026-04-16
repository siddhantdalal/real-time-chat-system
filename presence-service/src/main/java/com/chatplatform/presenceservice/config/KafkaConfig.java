package com.chatplatform.presenceservice.config;

import com.chatplatform.common.constants.KafkaConstants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic presenceEventsTopic() {
        return TopicBuilder.name(KafkaConstants.PRESENCE_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
