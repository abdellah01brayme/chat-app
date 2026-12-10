package com.example.chat.conversation.repository;

import com.example.chat.conversation.model.ConversationMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {

    boolean existsByConversationIdAndUserId(Long conversationId, Long userId);

    Optional<ConversationMember> findByConversationIdAndUserId(Long conversationId, Long userId);

    List<ConversationMember> findByConversationIdOrderByJoinedAtAsc(Long conversationId);

    List<ConversationMember> findByConversationIdIn(Collection<Long> conversationIds);
}
