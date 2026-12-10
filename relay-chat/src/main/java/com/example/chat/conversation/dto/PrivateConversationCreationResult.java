package com.example.chat.conversation.dto;

public record PrivateConversationCreationResult(
    ConversationResponse conversation,
    boolean created
) {
}
