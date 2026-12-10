package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedMessageDeletionException extends ApiException {

    public UnauthorizedMessageDeletionException() {
        super(
            HttpStatus.FORBIDDEN,
            "UNAUTHORIZED_MESSAGE_DELETION",
            "You can only delete your own messages."
        );
    }
}
