package com.awal.demo.conversations.repository;

import com.awal.demo.conversations.entity.Conversation;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    @Query("""
        SELECT c FROM Conversation c
        JOIN FETCH c.userA
        JOIN FETCH c.userB
        WHERE c.directPairKey = :directPairKey
        """)
    Optional<Conversation> findByDirectPairKey(@Param("directPairKey") String directPairKey);

    @Query("""
        SELECT c FROM Conversation c
        JOIN FETCH c.userA
        JOIN FETCH c.userB
        WHERE (c.userA.id = :userId OR c.userB.id = :userId)
        """)
    Slice<Conversation> findNewConversationsUserId( @Param("userId") Long userId,
                                                    Pageable pageable
                                                );

    @Query("""
        SELECT c FROM Conversation c
        JOIN FETCH c.userA
        JOIN FETCH c.userB
        WHERE (c.userA.id = :userId OR c.userB.id = :userId)
            AND (
                (c.updatedAt < :cursorTime)
                OR (c.updatedAt = :cursorTime AND c.id < :cursorId)
                )
        """)
    Slice<Conversation> findOldConversationsUserId( @Param("userId") Long userId,
                                                    @Param("cursorTime") Instant cursorTime,
                                                    @Param("cursorId") Long cursorId,
                                                    Pageable pageable
                                                );                                                
}
