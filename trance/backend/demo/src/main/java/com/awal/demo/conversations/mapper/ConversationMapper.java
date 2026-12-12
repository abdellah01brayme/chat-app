package com.awal.demo.conversations.mapper;

import org.springframework.stereotype.Component;

import com.awal.demo.conversations.dto.ConversationResponse;
import com.awal.demo.conversations.dto.ConversationResponseResult;
import com.awal.demo.conversations.entity.Conversation;
import com.awal.demo.conversations.entity.Message;
import com.awal.demo.userPart.users.dto.mapper.UserMapper;
import com.awal.demo.userPart.users.model.User;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class ConversationMapper {
    private final UserMapper userMapper;

    public ConversationResponse toResponse(Conversation conversation, User currentUser, Message lastMessage){
        User otherUser = currentUser.getId().equals(conversation.getUserA().getId())
                        ? conversation.getUserB()
                        : conversation.getUserA();
    
        return  new ConversationResponse(
            conversation.getId(),
            userMapper.entityToDto(otherUser),
            MessageMapper.toResponse(lastMessage)
        );
    }

    public ConversationResponseResult  toResult(Conversation conversation, User currentUser, Message lastMessage, boolean created){
        return new ConversationResponseResult(
                toResponse(conversation, currentUser, lastMessage),
                created
        );
    }
}
