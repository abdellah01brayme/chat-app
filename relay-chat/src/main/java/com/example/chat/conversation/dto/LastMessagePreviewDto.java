package com.example.chat.conversation.dto;

import java.time.Instant;

public record LastMessagePreviewDto(
    Long id,
    Long senderId,
    String senderName,
    String content,
    Instant createdAt
) {
}
