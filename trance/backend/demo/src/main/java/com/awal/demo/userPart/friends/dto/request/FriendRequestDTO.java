package com.awal.demo.userPart.friends.dto.request;

import jakarta.validation.constraints.NotNull;

public record FriendRequestDTO(
        @NotNull Long receiverId) {

}
