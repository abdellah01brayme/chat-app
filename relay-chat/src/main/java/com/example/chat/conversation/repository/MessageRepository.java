package com.example.chat.conversation.repository;

import com.example.chat.conversation.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    Page<Message> findByConversationIdOrderByCreatedAtAscIdAsc(
        Long conversationId,
        Pageable pageable
    );

    Optional<Message> findTopByConversationIdOrderByCreatedAtDescIdDesc(Long conversationId);
}
