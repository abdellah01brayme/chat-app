package com.example.chat.common.exception;

import org.springframework.http.HttpStatus;

public class NotConversationMemberException extends ApiException {

    public NotConversationMemberException(Long conversationId) {
        super(
            HttpStatus.FORBIDDEN,
            "NOT_CONVERSATION_MEMBER",
            "You are not a member of conversation " + conversationId + "."
        );
    }
}
