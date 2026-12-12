package com.awal.demo.conversations.repository;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.awal.demo.conversations.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    
    Optional<Message> findFirstByConversationIdOrderByCreatedAtDescIdDesc(Long conversationId);
    @Query("""
        SELECT m FROM Message m
        WHERE m.conversation.id IN :conversationIds
            AND m.id = (
                SELECT MAX(m2.id) FROM Message m2
                WHERE m2.conversation.id = m.conversation.id
            )
        """)
    List<Message> findLastMessagesByConversationIds(
            @Param("conversationIds") Collection<Long> conversationIds);

    @Query("""
        SELECT m FROM Message m
        WHERE m.conversation.id = :conversationId
            AND (
                m.createdAt < :cursorTime
                OR (m.createdAt = :cursorTime AND m.id < :cursorId)
            )
        """)
    Slice<Message> findOlderMessages(@Param("conversationId") Long conversationId,
                                     @Param("cursorTime") Instant cursorTime,
                                     @Param("cursorId") Long cursorId,
                                     Pageable pageable);
    @Query("""
        SELECT m FROM Message m
        WHERE m.conversation.id = :conversationId
        """)
    Slice<Message> findNewMessages(@Param("conversationId") Long conversationId,
                                   Pageable pageable);
}
