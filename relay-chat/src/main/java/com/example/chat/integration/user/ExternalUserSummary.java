package com.example.chat.integration.user;

public record ExternalUserSummary(
    Long id,
    String username,
    String displayName,
    String email
) {
}
