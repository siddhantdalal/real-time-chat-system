package com.chatplatform.presenceservice.controller;

import com.chatplatform.common.dto.ApiResponse;
import com.chatplatform.presenceservice.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/presence")
@RequiredArgsConstructor
public class PresenceController {

    private final PresenceService presenceService;

    @GetMapping("/online")
    public ResponseEntity<ApiResponse<Set<String>>> getOnlineUsers() {
        Set<String> onlineUsers = presenceService.getOnlineUsers();
        return ResponseEntity.ok(ApiResponse.success(onlineUsers));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<Boolean>> isUserOnline(@PathVariable UUID userId) {
        boolean online = presenceService.isOnline(userId);
        return ResponseEntity.ok(ApiResponse.success(online));
    }
}
