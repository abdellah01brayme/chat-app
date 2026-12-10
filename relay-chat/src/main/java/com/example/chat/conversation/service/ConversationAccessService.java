package com.example.chat.conversation.service;

import com.example.chat.common.exception.ConversationNotFoundException;
import com.example.chat.common.exception.NotConversationMemberException;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.model.ConversationMember;
import com.example.chat.conversation.repository.ConversationMemberRepository;
import com.example.chat.conversation.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConversationAccessService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;

    public record ConversationMembershipContext(
        Conversation conversation,
        ConversationMember membership
    ) {
    }

    public ConversationMembershipContext requireMember(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new ConversationNotFoundException(conversationId));

        ConversationMember membership = memberRepository
            .findByConversationIdAndUserId(conversationId, userId)
            .orElseThrow(() -> new NotConversationMemberException(conversationId));

        return new ConversationMembershipContext(conversation, membership);
    }
}
