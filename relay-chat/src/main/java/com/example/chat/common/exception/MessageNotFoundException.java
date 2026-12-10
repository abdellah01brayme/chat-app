package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class MessageNotFoundException extends ApiException {

    public MessageNotFoundException(Long messageId) {
        super(
            HttpStatus.NOT_FOUND,
            "MESSAGE_NOT_FOUND",
            "Message " + messageId + " was not found."
        );
    }
}
