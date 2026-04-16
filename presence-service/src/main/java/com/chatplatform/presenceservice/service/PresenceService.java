package com.chatplatform.presenceservice.service;

import java.util.Set;
import java.util.UUID;

public interface PresenceService {

    void setOnline(UUID userId);

    void setOffline(UUID userId);

    Set<String> getOnlineUsers();

    boolean isOnline(UUID userId);
}
