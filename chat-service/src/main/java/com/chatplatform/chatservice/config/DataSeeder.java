package com.chatplatform.chatservice.config;

import com.chatplatform.chatservice.entity.*;
import com.chatplatform.chatservice.repository.ConversationParticipantRepository;
import com.chatplatform.chatservice.repository.ConversationRepository;
import com.chatplatform.chatservice.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;

    @Override
    public void run(String... args) {
        if (conversationRepository.count() > 0) {
            log.info("Conversations already seeded, skipping...");
            return;
        }

        // NOTE: These UUIDs are placeholders. In a real deployment,
        // the seed data would reference actual user IDs from auth-service.
        // For demo purposes, these will be overwritten when users first create conversations.
        UUID aliceId = UUID.nameUUIDFromBytes("alice@chat.com".getBytes());
        UUID bobId = UUID.nameUUIDFromBytes("bob@chat.com".getBytes());
        UUID charlieId = UUID.nameUUIDFromBytes("charlie@chat.com".getBytes());

        // Direct conversation: Alice <-> Bob
        Conversation dm = Conversation.builder()
                .type(ConversationType.DIRECT)
                .build();
        dm = conversationRepository.save(dm);

        participantRepository.save(ConversationParticipant.builder()
                .conversationId(dm.getId()).userId(aliceId)
                .lastReadAt(Instant.now()).build());
        participantRepository.save(ConversationParticipant.builder()
                .conversationId(dm.getId()).userId(bobId)
                .lastReadAt(Instant.now()).build());

        Instant baseTime = Instant.now().minus(1, ChronoUnit.HOURS);
        String[] dmMessages = {
                "Hey Bob! How's it going?",
                "Hi Alice! Pretty good, just working on the new project.",
                "Nice! What stack are you using?",
                "Spring Boot with WebSockets for real-time features.",
                "That sounds awesome! Let me know if you need any help."
        };
        String[] dmSenders = {"Alice Johnson", "Bob Smith", "Alice Johnson", "Bob Smith", "Alice Johnson"};
        UUID[] dmSenderIds = {aliceId, bobId, aliceId, bobId, aliceId};

        for (int i = 0; i < dmMessages.length; i++) {
            messageRepository.save(Message.builder()
                    .conversationId(dm.getId())
                    .senderId(dmSenderIds[i])
                    .senderName(dmSenders[i])
                    .content(dmMessages[i])
                    .type(MessageType.TEXT)
                    .createdAt(baseTime.plus(i, ChronoUnit.MINUTES))
                    .build());
        }

        dm.setUpdatedAt(baseTime.plus(4, ChronoUnit.MINUTES));
        conversationRepository.save(dm);

        // Group conversation: Team Chat
        Conversation group = Conversation.builder()
                .name("Team Chat")
                .type(ConversationType.GROUP)
                .build();
        group = conversationRepository.save(group);

        participantRepository.save(ConversationParticipant.builder()
                .conversationId(group.getId()).userId(aliceId)
                .lastReadAt(Instant.now()).build());
        participantRepository.save(ConversationParticipant.builder()
                .conversationId(group.getId()).userId(bobId)
                .lastReadAt(Instant.now()).build());
        participantRepository.save(ConversationParticipant.builder()
                .conversationId(group.getId()).userId(charlieId)
                .lastReadAt(Instant.now()).build());

        String[] groupMessages = {
                "Welcome to the team chat!",
                "Thanks for setting this up!",
                "Hey everyone, excited to collaborate!",
                "Let's discuss the sprint planning for next week.",
                "Sure! I have some ideas for the new features.",
                "I'll prepare the backlog items.",
                "Great, let's sync up tomorrow morning.",
                "Works for me. 10 AM?",
                "Perfect, see everyone then!",
                "Looking forward to it!"
        };
        String[] groupSenders = {"Alice Johnson", "Bob Smith", "Charlie Brown", "Alice Johnson",
                "Charlie Brown", "Bob Smith", "Alice Johnson", "Bob Smith", "Charlie Brown", "Alice Johnson"};
        UUID[] groupSenderIds = {aliceId, bobId, charlieId, aliceId,
                charlieId, bobId, aliceId, bobId, charlieId, aliceId};

        Instant groupBase = Instant.now().minus(30, ChronoUnit.MINUTES);
        for (int i = 0; i < groupMessages.length; i++) {
            messageRepository.save(Message.builder()
                    .conversationId(group.getId())
                    .senderId(groupSenderIds[i])
                    .senderName(groupSenders[i])
                    .content(groupMessages[i])
                    .type(MessageType.TEXT)
                    .createdAt(groupBase.plus(i * 2L, ChronoUnit.MINUTES))
                    .build());
        }

        group.setUpdatedAt(groupBase.plus(18, ChronoUnit.MINUTES));
        conversationRepository.save(group);

        log.info("Seeded 2 conversations with messages");
    }
}
