package com.awal.demo.conversations.dto;

import java.time.Instant;
import java.util.List;

public record MessageCollectionResponse(
    List<MessageResponse> messages,
    boolean hasNext,
    Instant nextCursorTime, 
    Long nextCursorId      
) {
    
}
