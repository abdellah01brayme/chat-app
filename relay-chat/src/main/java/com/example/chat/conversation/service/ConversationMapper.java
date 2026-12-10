package com.example.chat.conversation.service;

import com.example.chat.conversation.dto.ConversationResponse;
import com.example.chat.conversation.dto.LastMessagePreviewDto;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.model.ConversationMember;
import com.example.chat.conversation.model.Message;
import com.example.chat.conversation.repository.ConversationMemberRepository;
import com.example.chat.conversation.repository.MessageRepository;
import com.example.chat.integration.user.ExternalUserSummary;
import com.example.chat.integration.user.UserIntegrationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ConversationMapper {

    private final ConversationMemberRepository memberRepository;
    private final MessageRepository messageRepository;
    private final UserIntegrationPort userIntegrationPort;

    public ConversationResponse toResponse(Conversation conversation, Long currentUserId) {
        return toResponseList(List.of(conversation), currentUserId).get(0);
    }

    public List<ConversationResponse> toResponseList(
        List<Conversation> conversations,
        Long currentUserId
    ) {
        if (conversations.isEmpty()) {
            return List.of();
        }

        List<Long> conversationIds = conversations.stream()
            .map(Conversation::getId)
            .toList();

        List<ConversationMember> allMembers = memberRepository.findByConversationIdIn(conversationIds);
        Map<Long, List<ConversationMember>> membersByConvId = new HashMap<>();
        for (ConversationMember cm : allMembers) {
            membersByConvId
                .computeIfAbsent(cm.getConversation().getId(), ignored -> new ArrayList<>())
                .add(cm);
        }

        Map<Long, Optional<Message>> lastMessageByConvId = new HashMap<>();
        Set<Long> userIdsToFetch = new HashSet<>();

        for (Conversation conv : conversations) {
            List<ConversationMember> convMembers = membersByConvId.getOrDefault(conv.getId(), List.of());
            for (ConversationMember m : convMembers) {
                if (!m.getUserId().equals(currentUserId)) {
                    userIdsToFetch.add(m.getUserId());
                }
            }

            Optional<Message> latestOpt = messageRepository
                .findTopByConversationIdOrderByCreatedAtDescIdDesc(conv.getId());
            lastMessageByConvId.put(conv.getId(), latestOpt);
            latestOpt.ifPresent(msg -> userIdsToFetch.add(msg.getSenderId()));
        }

        Map<Long, ExternalUserSummary> userSummaries = userIdsToFetch.isEmpty()
            ? Map.of()
            : userIntegrationPort.findUserSummaries(userIdsToFetch);

        List<ConversationResponse> result = new ArrayList<>(conversations.size());
        for (Conversation conv : conversations) {
            List<ConversationMember> convMembers = membersByConvId.getOrDefault(conv.getId(), List.of());

            ExternalUserSummary otherParticipant = convMembers.stream()
                .filter(m -> !m.getUserId().equals(currentUserId))
                .findFirst()
                .map(m -> userSummaries.getOrDefault(
                    m.getUserId(),
                    new ExternalUserSummary(m.getUserId(), null, null, null)
                ))
                .orElse(null);

            LastMessagePreviewDto lastMessage = lastMessageByConvId
                .getOrDefault(conv.getId(), Optional.empty())
                .map(msg -> {
                    ExternalUserSummary sender = userSummaries.get(msg.getSenderId());
                    String senderName = sender != null ? sender.displayName() : null;
                    return new LastMessagePreviewDto(
                        msg.getId(),
                        msg.getSenderId(),
                        senderName,
                        msg.getContent(),
                        msg.getCreatedAt()
                    );
                })
                .orElse(null);

            result.add(new ConversationResponse(
                conv.getId(),
                otherParticipant,
                lastMessage,
                conv.getCreatedAt(),
                conv.getUpdatedAt()
            ));
        }

        return result;
    }
}
