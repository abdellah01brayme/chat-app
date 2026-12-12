package com.awal.demo.conversations.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ConversationRequest(
    @NotNull (message = "otherUserId is required.")
    @Positive(message = "otherUserId must be a positive integer.")
    Long otherUserId
) { 
}
