package com.example.chat.conversation.controller;

import com.example.chat.conversation.dto.ConversationResponse;
import com.example.chat.conversation.dto.CreatePrivateConversationRequest;
import com.example.chat.conversation.dto.PrivateConversationCreationResult;
import com.example.chat.conversation.service.PrivateConversationService;
import com.example.chat.integration.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/conversations")
public class PrivateConversationController {

    private final PrivateConversationService privateConversationService;

    @PostMapping("/private")
    public ResponseEntity<ConversationResponse> createOrRetrievePrivateConversation(
        @AuthenticationPrincipal User currentUser,
        @Valid @RequestBody CreatePrivateConversationRequest request
    ) {
        PrivateConversationCreationResult result = privateConversationService
            .createOrGetPrivateConversation(currentUser.getId(), request.participantId());

        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.conversation());
    }

    @GetMapping("/private")
    public ResponseEntity<List<ConversationResponse>> getPrivateConversations(
        @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(
            privateConversationService.getUserPrivateConversations(currentUser.getId())
        );
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationResponse> getConversationDetails(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "conversationId must be positive.") Long conversationId
    ) {
        return ResponseEntity.ok(
            privateConversationService.getConversationDetails(currentUser.getId(), conversationId)
        );
    }
}
