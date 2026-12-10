package com.example.chat.conversation.repository;

import com.example.chat.conversation.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByDirectPairKey(String directPairKey);

    @Query("""
        SELECT c
        FROM Conversation c
        JOIN ConversationMember cm ON cm.conversation.id = c.id
        WHERE cm.userId = :userId
        ORDER BY c.updatedAt DESC, c.id DESC
        """)
    List<Conversation> findAllByUserId(@Param("userId") Long userId);
}
