package com.example.chat.conversation.controller;

import com.example.chat.conversation.dto.MessageResponse;
import com.example.chat.conversation.dto.SendMessageRequest;
import com.example.chat.conversation.service.MessageService;
import com.example.chat.integration.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
                                    @AuthenticationPrincipal User currentUser,
                                    @PathVariable @Positive(message = "conversationId must be positive.") Long conversationId,
                                    @Valid @RequestBody SendMessageRequest request
                                ) {
        MessageResponse created = messageService.sendMessage(
            currentUser.getId(),
            conversationId,
            request.content()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<Page<MessageResponse>> getConversationMessages(
                @AuthenticationPrincipal User currentUser,
                @PathVariable @Positive(message = "conversationId must be positive.") Long conversationId,
                Pageable pageable
            ) {
        return ResponseEntity.ok(
            messageService.getConversationMessages(currentUser.getId(), conversationId, pageable)
        );
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "messageId must be positive.") Long messageId
    ) {
        messageService.deleteMessage(currentUser.getId(), messageId);
        return ResponseEntity.noContent().build();
    }
}
