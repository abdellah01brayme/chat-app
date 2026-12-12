package com.awal.demo.conversations.dto;

import com.awal.demo.userPart.users.dto.response.UserResponseDTO;

public record ConversationResponse (
    Long id,
    UserResponseDTO otherUser,
    MessageResponse lastMessage
){
}
