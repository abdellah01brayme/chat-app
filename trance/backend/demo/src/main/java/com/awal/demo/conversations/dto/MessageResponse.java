package com.awal.demo.conversations.dto;

import java.time.Instant;

public record MessageResponse(
    Long id,
    Long conversationId,
    Long senderId,
    String content,
    Instant createdAt
) {
    
}
