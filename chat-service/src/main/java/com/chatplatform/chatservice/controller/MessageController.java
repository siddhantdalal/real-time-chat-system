package com.chatplatform.chatservice.controller;

import com.chatplatform.chatservice.service.MessageService;
import com.chatplatform.common.dto.ApiResponse;
import com.chatplatform.common.dto.MessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<List<MessageDto>>> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(required = false) Instant cursor,
            @RequestParam(defaultValue = "50") int limit) {
        List<MessageDto> messages = messageService.getMessages(conversationId, cursor, limit);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @PutMapping("/{conversationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable UUID conversationId,
            @RequestHeader("X-User-Id") String userId) {
        messageService.markAsRead(conversationId, UUID.fromString(userId));
        return ResponseEntity.ok(ApiResponse.success("Messages marked as read", null));
    }
}
