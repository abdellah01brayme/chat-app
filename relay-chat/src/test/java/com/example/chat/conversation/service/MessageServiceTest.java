package com.example.chat.conversation.service;

import com.example.chat.common.exception.NotConversationMemberException;
import com.example.chat.common.exception.UnauthorizedMessageDeletionException;
import com.example.chat.conversation.dto.MessageResponse;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.model.ConversationMember;
import com.example.chat.conversation.model.Message;
import com.example.chat.conversation.repository.ConversationRepository;
import com.example.chat.conversation.repository.MessageRepository;
import com.example.chat.integration.user.UserIntegrationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ConversationAccessService accessService;

    @Mock
    private UserIntegrationPort userIntegrationPort;

    @InjectMocks
    private MessageService messageService;

    @Test
    void sendMessagePersistsMessageForConversationMember() {
        Conversation conv = Conversation.createPrivate("1:2");
        conv.setId(5L);
        ConversationMember member = new ConversationMember(conv, 1L);
        Message saved = new Message(conv, 1L, "Hello world");
        saved.setId(100L);

        when(accessService.requireMember(5L, 1L))
            .thenReturn(new ConversationAccessService.ConversationMembershipContext(conv, member));
        when(messageRepository.save(any(Message.class))).thenReturn(saved);
        when(userIntegrationPort.findUserSummary(1L)).thenReturn(Optional.empty());

        MessageResponse response = messageService.sendMessage(1L, 5L, "  Hello world  ");

        assertEquals(100L, response.id());
        assertEquals(1L, response.senderId());
        assertEquals("Hello world", response.content());
        verify(conversationRepository).save(conv);
    }

    @Test
    void sendMessageRejectsNonMember() {
        when(accessService.requireMember(5L, 99L))
            .thenThrow(new NotConversationMemberException(5L));

        assertThrows(
            NotConversationMemberException.class,
            () -> messageService.sendMessage(99L, 5L, "Unauthorized")
        );
    }

    @Test
    void deleteMessageRejectsNonSender() {
        Conversation conv = Conversation.createPrivate("1:2");
        conv.setId(5L);
        ConversationMember member2 = new ConversationMember(conv, 2L);
        Message msg = new Message(conv, 1L, "Sender 1 message");
        msg.setId(50L);

        when(messageRepository.findById(50L)).thenReturn(Optional.of(msg));
        when(accessService.requireMember(5L, 2L))
            .thenReturn(new ConversationAccessService.ConversationMembershipContext(conv, member2));

        assertThrows(
            UnauthorizedMessageDeletionException.class,
            () -> messageService.deleteMessage(2L, 50L)
        );
    }

    @Test
    void deleteMessageDeletesOwnMessage() {
        Conversation conv = Conversation.createPrivate("1:2");
        conv.setId(5L);
        ConversationMember member1 = new ConversationMember(conv, 1L);
        Message msg = new Message(conv, 1L, "My message");
        msg.setId(50L);

        when(messageRepository.findById(50L)).thenReturn(Optional.of(msg));
        when(accessService.requireMember(5L, 1L))
            .thenReturn(new ConversationAccessService.ConversationMembershipContext(conv, member1));

        messageService.deleteMessage(1L, 50L);

        verify(messageRepository).delete(msg);
    }
}
