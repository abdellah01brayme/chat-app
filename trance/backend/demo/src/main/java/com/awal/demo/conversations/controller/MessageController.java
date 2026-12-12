package com.awal.demo.conversations.controller;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.awal.demo.conversations.dto.MessageCollectionResponse;
import com.awal.demo.conversations.dto.MessageRequest;
import com.awal.demo.conversations.dto.MessageResponse;
import com.awal.demo.conversations.service.MessageService;
import com.awal.demo.userPart.users.model.User;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/conversations/{conversationId}/messages")
public class MessageController {
    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponse> newMessage(
                    @AuthenticationPrincipal User currentUser,
                    @PathVariable Long conversationId,
                    @Valid @RequestBody MessageRequest req
            ){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.newMessage(conversationId, currentUser,  req.content()));
    }

    @GetMapping
    public ResponseEntity<MessageCollectionResponse> getConversationMessages(
                    @AuthenticationPrincipal User currentUser,
                    @PathVariable Long conversationId,
                    @RequestParam(name = "cursorTime", required = false) Instant cursorTime,
                    @RequestParam(name = "cursorId", required = false) @Positive Long cursorId,
                    @RequestParam(name = "size", required = false) @Positive Integer size
            ){
        return ResponseEntity.status(HttpStatus.OK)
                .body(messageService.getConversationMessages(
                                conversationId, 
                                currentUser, 
                                cursorTime,
                                cursorId,
                                size
                            ));
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(
                    @AuthenticationPrincipal User currentUser,
                    @PathVariable Long conversationId,
                    @PathVariable Long messageId
                ){
        messageService.deleteMessage(conversationId, messageId, currentUser);
        return ResponseEntity.noContent().build();   
    }
}
