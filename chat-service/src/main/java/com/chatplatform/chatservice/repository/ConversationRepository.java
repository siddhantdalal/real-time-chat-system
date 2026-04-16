package com.chatplatform.chatservice.repository;

import com.chatplatform.chatservice.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @Query("SELECT c FROM Conversation c JOIN ConversationParticipant cp ON c.id = cp.conversationId " +
            "WHERE cp.userId = :userId ORDER BY c.updatedAt DESC")
    List<Conversation> findConversationsByUserId(@Param("userId") UUID userId);

    @Query("SELECT c FROM Conversation c WHERE c.type = 'DIRECT' AND c.id IN " +
            "(SELECT cp1.conversationId FROM ConversationParticipant cp1 WHERE cp1.userId = :userId1) " +
            "AND c.id IN (SELECT cp2.conversationId FROM ConversationParticipant cp2 WHERE cp2.userId = :userId2)")
    List<Conversation> findDirectConversation(@Param("userId1") UUID userId1, @Param("userId2") UUID userId2);
}
