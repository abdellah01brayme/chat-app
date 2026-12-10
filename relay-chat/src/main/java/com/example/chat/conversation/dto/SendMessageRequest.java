package com.example.chat.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
    @NotBlank(message = "Message content cannot be empty.")
    @Size(max = 2000, message = "Message content cannot exceed 2000 characters.")
    String content
) {
}
