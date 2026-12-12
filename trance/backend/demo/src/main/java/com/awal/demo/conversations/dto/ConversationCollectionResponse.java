package com.awal.demo.conversations.dto;

import java.util.List;
import java.time.Instant;

public record ConversationCollectionResponse(
    List<ConversationResponse> conversations,
    boolean hasNext,
    Instant nextCursorTime, 
    Long nextCursorId 
) {
}
