package com.example.chat.conversation.service;

import com.example.chat.common.exception.BadRequestException;
import com.example.chat.common.exception.FriendshipRequiredException;
import com.example.chat.common.exception.UserNotFoundException;
import com.example.chat.conversation.dto.ConversationResponse;
import com.example.chat.conversation.dto.PrivateConversationCreationResult;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.model.ConversationMember;
import com.example.chat.conversation.repository.ConversationMemberRepository;
import com.example.chat.conversation.repository.ConversationRepository;
import com.example.chat.integration.user.UserIntegrationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PrivateConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final ConversationAccessService accessService;
    private final ConversationMapper mapper;
    private final UserIntegrationPort userIntegrationPort;

    @Transactional
    public PrivateConversationCreationResult createOrGetPrivateConversation(
        Long currentUserId,
        Long participantId
    ) {
        if (currentUserId.equals(participantId)) {
            throw new BadRequestException("Cannot create a private conversation with yourself.");
        }

        if (!userIntegrationPort.userExists(participantId)) {
            throw new UserNotFoundException(participantId);
        }

        if (!userIntegrationPort.areAcceptedFriends(currentUserId, participantId)) {
            throw new FriendshipRequiredException(
                "Only accepted friends can initiate a private conversation."
            );
        }

        String pairKey = buildPairKey(currentUserId, participantId);
        Optional<Conversation> existing = conversationRepository.findByDirectPairKey(pairKey);

        if (existing.isPresent()) {
            ConversationResponse dto = mapper.toResponse(existing.get(), currentUserId);
            return new PrivateConversationCreationResult(dto, false);
        }

        long lowId = Math.min(currentUserId, participantId);
        long highId = Math.max(currentUserId, participantId);

        try {
            Conversation saved = conversationRepository.saveAndFlush(
                Conversation.createPrivate(pairKey)
            );
            memberRepository.saveAll(List.of(
                new ConversationMember(saved, lowId),
                new ConversationMember(saved, highId)
            ));
            ConversationResponse dto = mapper.toResponse(saved, currentUserId);
            return new PrivateConversationCreationResult(dto, true);
        } catch (DataIntegrityViolationException ex) {
            Conversation raced = conversationRepository
                .findByDirectPairKey(pairKey)
                .orElseThrow(() -> ex);
            ConversationResponse dto = mapper.toResponse(raced, currentUserId);
            return new PrivateConversationCreationResult(dto, false);
        }
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getUserPrivateConversations(Long currentUserId) {
        List<Conversation> conversations = conversationRepository.findAllByUserId(currentUserId);
        return mapper.toResponseList(conversations, currentUserId);
    }

    @Transactional(readOnly = true)
    public ConversationResponse getConversationDetails(Long currentUserId, Long conversationId) {
        ConversationAccessService.ConversationMembershipContext ctx =
            accessService.requireMember(conversationId, currentUserId);

        return mapper.toResponse(ctx.conversation(), currentUserId);
    }

    private static String buildPairKey(Long userIdA, Long userIdB) {
        long low = Math.min(userIdA, userIdB);
        long high = Math.max(userIdA, userIdB);
        return low + ":" + high;
    }
}
