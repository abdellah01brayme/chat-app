package com.example.chat.conversation.dto;

import java.time.Instant;

public record MessageResponse(
    Long id,
    Long conversationId,
    Long senderId,
    String senderName,
    String content,
    Instant createdAt
) {
}
