package com.awal.demo.conversations.controller;

import org.springframework.web.bind.annotation.RestController;

import com.awal.demo.conversations.dto.ConversationCollectionResponse;
import com.awal.demo.conversations.dto.ConversationRequest;
import com.awal.demo.conversations.dto.ConversationResponse;
import com.awal.demo.conversations.dto.ConversationResponseResult;
import com.awal.demo.conversations.service.ConversationService;
import com.awal.demo.userPart.users.model.User;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/conversations")
public class ConversationController {
    private final ConversationService conversationService;

    @GetMapping("/{id}")
    public ResponseEntity<ConversationResponse> getConversationDetails(
                        @PathVariable Long id, 
                        @AuthenticationPrincipal User currentUser
                    ) {
        return ResponseEntity.ok()
                    .body(conversationService.getConversationDetails(id, currentUser));
    }
    
    @GetMapping
    public ResponseEntity<ConversationCollectionResponse> getUserConversations(
                            @AuthenticationPrincipal User currentUser,
                            @RequestParam(name = "cursorTime", required = false) Instant cursorTime,
                            @RequestParam(name = "cursorId", required = false) @Positive Long cursorId,
                            @RequestParam(name = "size", required = false) @Positive Integer size
                        ) {
        return ResponseEntity.ok().body(
                            conversationService.getUserConversations(
                                    currentUser,
                                    cursorTime,
                                    cursorId,
                                    size
                                ));
    }

    @PostMapping
    public ResponseEntity<ConversationResponseResult> createOrGetConversation(
                            @Valid @RequestBody
                            ConversationRequest req,
                            @AuthenticationPrincipal User currentUser) {
        ConversationResponseResult result = conversationService
                                .createOrGetConversation(currentUser, req.otherUserId());
        if (result.created())
            return  ResponseEntity.status(HttpStatus.CREATED).body(result);
        else
            return ResponseEntity.ok().body(result);
    }
}
