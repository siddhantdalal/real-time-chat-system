package com.chatplatform.presenceservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PresenceServiceImpl implements PresenceService {

    private static final String ONLINE_USERS_KEY = "online-users";
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void setOnline(UUID userId) {
        redisTemplate.opsForSet().add(ONLINE_USERS_KEY, userId.toString());
        log.info("User {} is now online", userId);
    }

    @Override
    public void setOffline(UUID userId) {
        redisTemplate.opsForSet().remove(ONLINE_USERS_KEY, userId.toString());
        log.info("User {} is now offline", userId);
    }

    @Override
    public Set<String> getOnlineUsers() {
        Set<String> users = redisTemplate.opsForSet().members(ONLINE_USERS_KEY);
        return users != null ? users : Collections.emptySet();
    }

    @Override
    public boolean isOnline(UUID userId) {
        Boolean isMember = redisTemplate.opsForSet().isMember(ONLINE_USERS_KEY, userId.toString());
        return Boolean.TRUE.equals(isMember);
    }
}
