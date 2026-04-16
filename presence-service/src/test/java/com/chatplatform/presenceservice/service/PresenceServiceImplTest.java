package com.chatplatform.presenceservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresenceServiceImplTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private SetOperations<String, String> setOperations;

    private PresenceServiceImpl presenceService;

    private static final String ONLINE_USERS_KEY = "online-users";

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        presenceService = new PresenceServiceImpl(redisTemplate);
    }

    @Test
    void setOnline_AddsUserToRedisSet() {
        UUID userId = UUID.randomUUID();
        presenceService.setOnline(userId);
        verify(setOperations).add(ONLINE_USERS_KEY, userId.toString());
    }

    @Test
    void setOffline_RemovesUserFromRedisSet() {
        UUID userId = UUID.randomUUID();
        presenceService.setOffline(userId);
        verify(setOperations).remove(ONLINE_USERS_KEY, userId.toString());
    }

    @Test
    void getOnlineUsers_ReturnsSet() {
        Set<String> expected = Set.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        when(setOperations.members(ONLINE_USERS_KEY)).thenReturn(expected);

        Set<String> result = presenceService.getOnlineUsers();

        assertEquals(expected, result);
    }

    @Test
    void getOnlineUsers_ReturnsEmptySetWhenNull() {
        when(setOperations.members(ONLINE_USERS_KEY)).thenReturn(null);

        Set<String> result = presenceService.getOnlineUsers();

        assertTrue(result.isEmpty());
    }

    @Test
    void isOnline_ReturnsTrue() {
        UUID userId = UUID.randomUUID();
        when(setOperations.isMember(ONLINE_USERS_KEY, userId.toString())).thenReturn(true);

        assertTrue(presenceService.isOnline(userId));
    }

    @Test
    void isOnline_ReturnsFalse() {
        UUID userId = UUID.randomUUID();
        when(setOperations.isMember(ONLINE_USERS_KEY, userId.toString())).thenReturn(false);

        assertFalse(presenceService.isOnline(userId));
    }
}
