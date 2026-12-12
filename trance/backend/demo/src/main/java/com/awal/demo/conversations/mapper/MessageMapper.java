package com.awal.demo.conversations.mapper;

import java.time.Instant;
import java.util.List;

import com.awal.demo.conversations.dto.MessageCollectionResponse;
import com.awal.demo.conversations.dto.MessageResponse;
import com.awal.demo.conversations.entity.Message;

public class MessageMapper {
    public static MessageResponse toResponse(Message message) {
        if (message == null)
                return null;
        return new MessageResponse(
            message.getId(),
            message.getConversation().getId(),
            message.getSender().getId(),
            message.getContent(),
            message.getCreatedAt()
        );
    }
    public static MessageCollectionResponse toCollectionResponse(
                        List<Message> messages, 
                        boolean hasNext, 
                        Instant nextCursorTime, 
                        Long nextCursorId
                    ) {
        return new MessageCollectionResponse(
            messages.stream().map(MessageMapper::toResponse).toList(),
            hasNext,
            nextCursorTime,
            nextCursorId
        );
    }
}
