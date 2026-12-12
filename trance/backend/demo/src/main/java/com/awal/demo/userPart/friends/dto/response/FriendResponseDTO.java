package com.awal.demo.userPart.friends.dto.response;

import java.time.Instant;

import com.awal.demo.userPart.enums.FriendshipStatus;

public record FriendResponseDTO(
        Long id,
        Long senderId,
        Long receiverId,
        FriendshipStatus status,
        Instant createdAt) {
}
