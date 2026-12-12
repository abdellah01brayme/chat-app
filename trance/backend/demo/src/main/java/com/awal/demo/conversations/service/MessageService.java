package com.awal.demo.conversations.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.awal.demo.conversations.dto.MessageCollectionResponse;
import com.awal.demo.conversations.dto.MessageResponse;
import com.awal.demo.conversations.entity.Conversation;
import com.awal.demo.conversations.entity.Message;
import com.awal.demo.conversations.exceptions.BadRequestException;
import com.awal.demo.conversations.exceptions.ForbiddenException;
import com.awal.demo.conversations.mapper.MessageMapper;
import com.awal.demo.conversations.repository.ConversationRepository;
import com.awal.demo.conversations.repository.MessageRepository;
import com.awal.demo.userPart.users.model.User;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.val;

@RequiredArgsConstructor
@Service
public class MessageService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    @Transactional
    public MessageResponse newMessage(Long conversationId, User currentUser, String content){
        Conversation conversation = findConversationForUser(conversationId, currentUser, 
                            "You are not allowed to send messages in this conversation.");
        Message saved = messageRepository.save(new Message(conversation, currentUser, content));
        conversation.touch();
        return MessageMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MessageCollectionResponse getConversationMessages(Long conversationId, 
                                                          User currentUser, 
                                                          Instant cursorTime,
                                                          Long cursorId,
                                                          Integer size
                                                        ){
        validateCursor(cursorTime, cursorId);
        findConversationForUser(conversationId, currentUser, 
                                    "You are not allowed to see this conversation messages.");
        Pageable pageable = PageRequest.of(
                            0,
                            resolvePageSize(size), 
                            Sort.by(Sort.Order.desc("updatedAt"),
                                    Sort.Order.desc("id"))
                            );
        Slice<Message> slice = (cursorTime == null)
                ? messageRepository.findNewMessages(conversationId, pageable)
                : messageRepository.findOlderMessages(conversationId, cursorTime, cursorId, pageable);
        List<Message> messages = slice.getContent();
        boolean hasNext = slice.hasNext();
        Message lastMessage = messages.isEmpty()? null: messages.get(messages.size() - 1);
        return MessageMapper.toCollectionResponse(
                        messages, 
                        hasNext, 
                        hasNext ? lastMessage.getCreatedAt() : null,
                        hasNext ? lastMessage.getId() : null 
                        );
    }

    @Transactional
    public void deleteMessage(Long conversationId, Long messageId, User currentUser){
        Message msg = messageRepository.findById(messageId)
                        .orElseThrow(() -> new EntityNotFoundException("Message not found."));
        if (!msg.getConversation().getId().equals(conversationId)) {
            throw new EntityNotFoundException("Message not found");
        }
        if (!msg.getSender().getId().equals(currentUser.getId()))
            throw new ForbiddenException("You are not allowed to delete this message.");
        messageRepository.delete(msg);
    }

    private Conversation findConversationForUser(Long conversationId, User currentUser, String forbiddenMessage) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new EntityNotFoundException("Conversation not found."));
        if (!conversation.userInConversation(currentUser.getId())) {
            throw new ForbiddenException(forbiddenMessage);
        }
        return conversation;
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
