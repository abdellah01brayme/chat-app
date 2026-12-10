package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class ConversationAlreadyExistsException extends ApiException {

    public ConversationAlreadyExistsException(String message) {
        super(HttpStatus.CONFLICT, "CONVERSATION_ALREADY_EXISTS", message);
    }
}
