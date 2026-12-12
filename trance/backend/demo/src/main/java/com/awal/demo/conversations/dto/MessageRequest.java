package com.awal.demo.conversations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageRequest(
    @NotBlank (message = "Content must not be blank.")
    @Size (max = 2000, message = "maximum contenent 2000 characters.")
    String content
) {
    
}
