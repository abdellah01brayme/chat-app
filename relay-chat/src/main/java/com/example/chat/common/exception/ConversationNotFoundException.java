package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class ConversationNotFoundException extends ApiException {

    public ConversationNotFoundException(Long conversationId) {
        super(
            HttpStatus.NOT_FOUND,
            "CONVERSATION_NOT_FOUND",
            "Conversation " + conversationId + " was not found."
        );
    }
}
