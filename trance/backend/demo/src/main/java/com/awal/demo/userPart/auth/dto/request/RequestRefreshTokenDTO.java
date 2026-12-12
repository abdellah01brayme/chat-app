package com.awal.demo.userPart.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RequestRefreshTokenDTO(
    @NotBlank(message = "refresh token is required")
    String refreshToken
)
{
}
