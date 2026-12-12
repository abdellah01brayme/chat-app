package com.awal.demo.userPart.auth.dto.response;

public record AuthResponseDTO(
        String accessToken,
        String refreshToken) {
}
