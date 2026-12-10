package com.example.chat.conversation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePrivateConversationRequest(
    @NotNull(message = "participantId is required.")
    @Positive(message = "participantId must be a positive integer.")
    Long participantId
) {
}
