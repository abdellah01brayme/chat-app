package com.awal.demo.conversations.dto;

public record ConversationResponseResult(
    ConversationResponse conversation,
    boolean created
) {
    
}
