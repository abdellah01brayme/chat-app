package com.awal.demo.conversations.service;


import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.awal.demo.conversations.repository.ConversationRepository;
import com.awal.demo.conversations.repository.MessageRepository;
import com.awal.demo.userPart.users.model.User;
import com.awal.demo.userPart.users.service.UserService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import com.awal.demo.conversations.dto.ConversationCollectionResponse;
import com.awal.demo.conversations.dto.ConversationResponse;
import com.awal.demo.conversations.dto.ConversationResponseResult;
import com.awal.demo.conversations.entity.Conversation;
import com.awal.demo.conversations.entity.Message;
import com.awal.demo.conversations.exceptions.*;
import com.awal.demo.conversations.mapper.ConversationMapper;

@RequiredArgsConstructor
@Service
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final UserService userService; 
    private final MessageRepository messageRepository;
    private final ConversationMapper conversationMapper;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    public ConversationResponseResult createOrGetConversation(User currentUser, Long otherUserId) {
        if (currentUser.getId().equals(otherUserId)) {
            throw new EntityNotFoundException("Cannot create a private conversation with yourself.");
        }
        User otherUser = userService.retriveUserById(otherUserId);
        String directPairKey = Conversation.createDirectPairKey(currentUser.getId(), otherUserId);
        Optional<Conversation> existing = conversationRepository.findByDirectPairKey(directPairKey);
        if (existing.isPresent())
            return toResult(existing.get(), currentUser, findLastMessage(existing.get().getId()), false);
        try {
            Conversation saved = conversationRepository.save(new Conversation(currentUser, otherUser));
            return toResult(saved, currentUser, null, true);
        } catch (DataIntegrityViolationException e) {   
            Conversation raced = conversationRepository.findByDirectPairKey(directPairKey)
                    .orElseThrow(() -> e);
            return toResult(raced, currentUser, findLastMessage(raced.getId()), false);
        }
    }

        @Transactional(readOnly = true)
        public ConversationCollectionResponse getUserConversations(User currentUser,
                                                               Instant cursorTime,
                                                               Long cursorId,
                                                               Integer size) {
        validateCursor(cursorTime, cursorId);
        int pageSize = resolvePageSize(size);
        Pageable pageable = PageRequest.of(
                0,
                pageSize,
                Sort.by(Sort.Order.desc("updatedAt"),
                        Sort.Order.desc("id")));

        Slice<Conversation> slice = (cursorTime == null)
                ? conversationRepository.findNewConversationsUserId(currentUser.getId(), pageable)
                : conversationRepository.findOldConversationsUserId(currentUser.getId(), cursorTime, cursorId, pageable);

        List<Conversation> conversations = slice.getContent();
        Map<Long, Message> lastMessages = findLastMessages(conversations);

        List<ConversationResponse> responses = conversations.stream()
                .map(conversation -> conversationMapper.toResponse(
                        conversation, currentUser, lastMessages.get(conversation.getId())))
                .toList();

        boolean hasNext = slice.hasNext();
        Conversation lastConversation = conversations.isEmpty() 
                                        ? null 
                                        : conversations.get(conversations.size() - 1);
        return new ConversationCollectionResponse(
                responses,
                hasNext,
                hasNext ? lastConversation.getUpdatedAt() : null,
                hasNext ? lastConversation.getId() : null);
    }

    @Transactional(readOnly = true)
    public ConversationResponse getConversationDetails(Long id, User currentUser){
        Conversation conversation = conversationRepository.findById(id)
                            .orElseThrow(()-> new EntityNotFoundException("Conversation not found"));
        if (!conversation.userInConversation(currentUser.getId()))
            throw new ForbiddenException("You are not allowed to see this conversation's details");
        return conversationMapper.toResponse(conversation, currentUser, findLastMessage(conversation.getId()));
    }

    private Message findLastMessage(Long conversationId) {
        return messageRepository
                .findFirstByConversationIdOrderByCreatedAtDescIdDesc(conversationId)
                .orElse(null);
    }

    private Map<Long, Message> findLastMessages(List<Conversation> conversations) {
        if (conversations.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = conversations.stream().map(Conversation::getId).toList();
        List<Message> messages = messageRepository.findLastMessagesByConversationIds(ids);
        Map<Long, Message> lastMessages = new HashMap<>();
        for (Message message : messages) {
            lastMessages.put(message.getConversation().getId(), message);
        }
        return  lastMessages;
    }
    private ConversationResponseResult toResult(Conversation conversation, User currentUser, Message lastMessage, boolean created) {
        return new ConversationResponseResult(
                conversationMapper.toResponse(conversation, currentUser, lastMessage), created);
    }
    private void validateCursor(Instant cursorTime, Long cursorId) {
        if ((cursorTime == null) != (cursorId == null)) {
            throw new BadRequestException("cursorTime and cursorId must be sent together.");
        }
    }
    private int resolvePageSize(Integer size) {
        if (size == null) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.max(1, Math.min(size, MAX_PAGE_SIZE));
    }
}
