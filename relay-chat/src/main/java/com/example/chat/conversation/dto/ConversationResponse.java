package com.example.chat.conversation.dto;

import com.example.chat.integration.user.ExternalUserSummary;

import java.time.Instant;

public record ConversationResponse(
    Long id,
    ExternalUserSummary otherParticipant,
    LastMessagePreviewDto lastMessage,
    Instant createdAt,
    Instant updatedAt
) {
}
