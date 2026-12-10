package com.example.chat.conversation.service;

import com.example.chat.common.exception.BadRequestException;
import com.example.chat.common.exception.MessageNotFoundException;
import com.example.chat.common.exception.UnauthorizedMessageDeletionException;
import com.example.chat.conversation.dto.MessageResponse;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.model.Message;
import com.example.chat.conversation.repository.ConversationRepository;
import com.example.chat.conversation.repository.MessageRepository;
import com.example.chat.integration.user.ExternalUserSummary;
import com.example.chat.integration.user.UserIntegrationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final int MAX_CONTENT_LENGTH = 2000;
    private static final int MAX_PAGE_SIZE = 100;

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationAccessService accessService;
    private final UserIntegrationPort userIntegrationPort;

    @Transactional
    public MessageResponse sendMessage(Long currentUserId, Long conversationId, String content) {
        String trimmed = content.trim();

        ConversationAccessService.ConversationMembershipContext ctx =
            accessService.requireMember(conversationId, currentUserId);

        Conversation conversation = ctx.conversation();
        Message saved = messageRepository.save(new Message(conversation, currentUserId, trimmed));
        conversation.touch();
        conversationRepository.save(conversation);

        String senderName = userIntegrationPort.findUserSummary(currentUserId)
            .map(ExternalUserSummary::displayName)
            .orElse(null);

        return new MessageResponse(
            saved.getId(),
            conversationId,
            saved.getSenderId(),
            senderName,
            saved.getContent(),
            saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getConversationMessages(
                                                Long currentUserId,
                                                Long conversationId,
                                                Pageable pageable
                                            ) {
        accessService.requireMember(conversationId, currentUserId);

        int pageNumber = Math.max(0, pageable.getPageNumber());
        int pageSize = Math.min(MAX_PAGE_SIZE, Math.max(1, pageable.getPageSize()));
        Pageable chronologicalPageable = PageRequest.of(
            pageNumber,
            pageSize,
            Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"))
        );

        Page<Message> messagePage = messageRepository
            .findByConversationIdOrderByCreatedAtAscIdAsc(conversationId, chronologicalPageable);

        Set<Long> senderIds = messagePage.getContent().stream()
            .map(Message::getSenderId)
            .collect(Collectors.toSet());

        Map<Long, ExternalUserSummary> senderSummaries = senderIds.isEmpty()
            ? Map.of()
            : userIntegrationPort.findUserSummaries(senderIds);

        return messagePage.map(msg -> {
            ExternalUserSummary sender = senderSummaries.get(msg.getSenderId());
            return new MessageResponse(
                msg.getId(),
                msg.getConversation().getId(),
                msg.getSenderId(),
                sender != null ? sender.displayName() : null,
                msg.getContent(),
                msg.getCreatedAt()
            );
        });
    }

    @Transactional
    public void deleteMessage(Long currentUserId, Long messageId) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new MessageNotFoundException(messageId));

        accessService.requireMember(message.getConversation().getId(), currentUserId);

        if (!message.getSenderId().equals(currentUserId)) {
            throw new UnauthorizedMessageDeletionException();
        }

        messageRepository.delete(message);
    }
}
