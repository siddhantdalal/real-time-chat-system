package com.chatplatform.chatservice.controller;

import com.chatplatform.chatservice.dto.CreateConversationRequest;
import com.chatplatform.chatservice.service.ConversationService;
import com.chatplatform.common.dto.ApiResponse;
import com.chatplatform.common.dto.ConversationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConversationDto>> createConversation(
            @Valid @RequestBody CreateConversationRequest request,
            @RequestHeader("X-User-Id") String userId) {
        ConversationDto conversation = conversationService.createConversation(
                request, UUID.fromString(userId));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Conversation created", conversation));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationDto>>> getConversations(
            @RequestHeader("X-User-Id") String userId) {
        List<ConversationDto> conversations = conversationService.getConversationsByUserId(
                UUID.fromString(userId));
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationDto>> getConversation(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String userId) {
        ConversationDto conversation = conversationService.getConversationById(
                id, UUID.fromString(userId));
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }
}
