package com.awal.demo.userPart.users.dto.response;

public record UserResponseDTO(
    Long Id,
    String name,
    String username,
    String email,
    String role,
    String profilePicture,
    String bio
) {
}
