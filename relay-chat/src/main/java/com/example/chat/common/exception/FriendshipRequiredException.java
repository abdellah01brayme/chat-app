package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class FriendshipRequiredException extends ApiException {

    public FriendshipRequiredException(String message) {
        super(HttpStatus.FORBIDDEN, "FRIENDSHIP_REQUIRED", message);
    }
}
