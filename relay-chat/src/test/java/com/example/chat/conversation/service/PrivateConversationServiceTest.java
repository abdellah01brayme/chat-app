package com.example.chat.conversation.service;

import com.example.chat.common.exception.BadRequestException;
import com.example.chat.common.exception.FriendshipRequiredException;
import com.example.chat.conversation.dto.ConversationResponse;
import com.example.chat.conversation.dto.PrivateConversationCreationResult;
import com.example.chat.conversation.model.Conversation;
import com.example.chat.conversation.repository.ConversationMemberRepository;
import com.example.chat.conversation.repository.ConversationRepository;
import com.example.chat.integration.user.UserIntegrationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrivateConversationServiceTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ConversationMemberRepository memberRepository;

    @Mock
    private ConversationAccessService accessService;

    @Mock
    private ConversationMapper mapper;

    @Mock
    private UserIntegrationPort userIntegrationPort;

    @InjectMocks
    private PrivateConversationService service;

    @Test
    void createPrivateConversationRejectsSelfChat() {
        assertThrows(
            BadRequestException.class,
            () -> service.createOrGetPrivateConversation(1L, 1L)
        );
    }

    @Test
    void createPrivateConversationRequiresAcceptedFriendship() {
        when(userIntegrationPort.userExists(2L)).thenReturn(true);
        when(userIntegrationPort.areAcceptedFriends(1L, 2L)).thenReturn(false);

        assertThrows(
            FriendshipRequiredException.class,
            () -> service.createOrGetPrivateConversation(1L, 2L)
        );
    }

    @Test
    void createPrivateConversationReturnsExistingConversationWithoutCreatingDuplicate() {
        Conversation existing = Conversation.createPrivate("1:2");
        existing.setId(42L);
        ConversationResponse expected = new ConversationResponse(
            42L,
            null,
            null,
            Instant.now(),
            Instant.now()
        );

        when(userIntegrationPort.userExists(2L)).thenReturn(true);
        when(userIntegrationPort.areAcceptedFriends(1L, 2L)).thenReturn(true);
        when(conversationRepository.findByDirectPairKey("1:2")).thenReturn(Optional.of(existing));
        when(mapper.toResponse(existing, 1L)).thenReturn(expected);

        PrivateConversationCreationResult result = service.createOrGetPrivateConversation(1L, 2L);

        assertFalse(result.created());
        assertEquals(42L, result.conversation().id());
        verify(conversationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createPrivateConversationCreatesNewConversationAndTwoMembers() {
        Conversation saved = Conversation.createPrivate("1:2");
        saved.setId(99L);
        ConversationResponse expected = new ConversationResponse(
            99L,
            null,
            null,
            Instant.now(),
            Instant.now()
        );

        when(userIntegrationPort.userExists(2L)).thenReturn(true);
        when(userIntegrationPort.areAcceptedFriends(1L, 2L)).thenReturn(true);
        when(conversationRepository.findByDirectPairKey("1:2")).thenReturn(Optional.empty());
        when(conversationRepository.saveAndFlush(any(Conversation.class))).thenReturn(saved);
        when(mapper.toResponse(saved, 1L)).thenReturn(expected);

        PrivateConversationCreationResult result = service.createOrGetPrivateConversation(1L, 2L);

        assertTrue(result.created());
        assertEquals(99L, result.conversation().id());
        verify(memberRepository).saveAll(any());
    }
}
